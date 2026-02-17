package app.cookyourbooks.conversion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import app.cookyourbooks.exception.UnsupportedConversionException;
import app.cookyourbooks.model.Quantity;
import app.cookyourbooks.model.Unit;

/**
 * An implementation of {@link ConversionRegistry} using an immutable layered structure.
 *
 * <p>LayeredConversionRegistry organizes conversion rules by priority level ({@code HOUSE}, {@code
 * RECIPE}, {@code STANDARD}) and provides efficient rule lookup during conversions. Each call to
 * {@link #withRule} or {@link #withRules} creates a new layer on top of the existing registry.
 *
 * <p>Rule lookup behavior:
 *
 * <ol>
 *   <li>Search rules in priority order: {@code HOUSE} → {@code RECIPE} → {@code STANDARD}
 *   <li>At each priority level, check ingredient-specific rules before generic rules
 *   <li>Among rules of equal specificity at the same priority, prefer rules added earlier
 * </ol>
 *
 * <p>The "layered" name reflects the immutable layering pattern: each {@code withRule()} call
 * creates a new layer on top of the previous registry state.
 */
public class LayeredConversionRegistry implements ConversionRegistry {

  private final Map<ConversionRulePriority, List<ConversionRule>> rulesByPriority;

  /**
   * Creates an empty registry with no rules.
   *
   * <p>To get a registry with standard conversions, use:
   *
   * <pre>{@code
   * new LayeredConversionRegistry()
   *     .withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD)
   * }</pre>
   */
  public LayeredConversionRegistry() {
    this.rulesByPriority = new EnumMap<>(ConversionRulePriority.class);
    for (ConversionRulePriority p : ConversionRulePriority.values()) {
      rulesByPriority.put(p, List.of());
    }
  }

  private LayeredConversionRegistry(Map<ConversionRulePriority, List<ConversionRule>> rules) {
    this.rulesByPriority = rules;
  }

  /**
   * Converts a quantity to the target unit without ingredient context.
   *
   * <p>This method only matches generic rules (rules where {@code ingredientName} is null). Rules
   * are searched in priority order: {@code HOUSE} → {@code RECIPE} → {@code STANDARD}.
   *
   * @param quantity the quantity to convert (must not be null)
   * @param targetUnit the target unit for conversion (must not be null)
   * @return the converted quantity with the target unit
   * @throws UnsupportedConversionException if no applicable rule exists for this conversion
   */
  @Override
  public Quantity convert(Quantity quantity, Unit targetUnit)
      throws UnsupportedConversionException {
    // same as ingredient version but only generic rules
    Unit fromUnit = quantity.getUnit();
    if (fromUnit == targetUnit) {
      return quantity;
    }
    // check priorities in order: HOUSE, RECIPE, STANDARD
    for (ConversionRulePriority priority : ConversionRulePriority.values()) {
      List<ConversionRule> rules = rulesByPriority.getOrDefault(priority, List.of());
      // only generic rules (ingredientName == null)
      for (ConversionRule rule : rules) {
        if (rule.ingredientName() == null && rule.canConvert(fromUnit, targetUnit, null)) {
          return rule.convert(quantity);
        }
      }
    }
    throw UnsupportedConversionException.forUnits(fromUnit, targetUnit);
  }

  /**
   * Converts a quantity to the target unit with ingredient context.
   *
   * <p>This method can match both ingredient-specific rules and generic rules. At each priority
   * level, ingredient-specific rules are checked before generic rules.
   *
   * <p>Rules are searched in priority order: {@code HOUSE} → {@code RECIPE} → {@code STANDARD}.
   *
   * @param quantity the quantity to convert (must not be null)
   * @param targetUnit the target unit for conversion (must not be null)
   * @param ingredientName the ingredient name for context (may be null for generic conversions)
   * @return the converted quantity with the target unit
   * @throws UnsupportedConversionException if no applicable rule exists for this conversion
   */
  @Override
  public Quantity convert(Quantity quantity, Unit targetUnit, @Nullable String ingredientName)
      throws UnsupportedConversionException {
    Unit fromUnit = quantity.getUnit();
    if (fromUnit == targetUnit) {
      return quantity;
    }
    // check priorities in order: HOUSE, RECIPE, STANDARD
    for (ConversionRulePriority priority : ConversionRulePriority.values()) {
      List<ConversionRule> rules = rulesByPriority.getOrDefault(priority, List.of());
      // ingredient-specific first
      for (ConversionRule rule : rules) {
        if (rule.ingredientName() != null
            && rule.canConvert(fromUnit, targetUnit, ingredientName)) {
          return rule.convert(quantity);
        }
      }
      // then generic
      for (ConversionRule rule : rules) {
        if (rule.ingredientName() == null
            && rule.canConvert(fromUnit, targetUnit, ingredientName)) {
          return rule.convert(quantity);
        }
      }
    }
    if (ingredientName != null) {
      throw UnsupportedConversionException.forIngredient(fromUnit, targetUnit, ingredientName);
    }
    throw UnsupportedConversionException.forUnits(fromUnit, targetUnit);
  }

  /**
   * Returns a new registry with the given rule added at the specified priority level.
   *
   * <p>The original registry is not modified (registries are immutable).
   *
   * @param rule the rule to add (must not be null)
   * @param priority the priority level for this rule (must not be null)
   * @return a new LayeredConversionRegistry containing all existing rules plus the new rule
   */
  @Override
  public ConversionRegistry withRule(ConversionRule rule, ConversionRulePriority priority) {
    Map<ConversionRulePriority, List<ConversionRule>> newRules = new EnumMap<>(rulesByPriority);
    List<ConversionRule> updated = new ArrayList<>(rulesByPriority.get(priority));
    updated.add(rule);
    newRules.put(priority, List.copyOf(updated));
    return new LayeredConversionRegistry(newRules);
  }

  /**
   * Returns a new registry with the given rules added at the specified priority level.
   *
   * <p>The original registry is not modified (registries are immutable).
   *
   * <p>Rules in the collection maintain their relative order (first in collection = added earlier).
   * Rules added via this call are considered "later" than rules already in the registry at the same
   * priority level.
   *
   * @param rules the rules to add (must not be null, but may be empty)
   * @param priority the priority level for these rules (must not be null)
   * @return a new LayeredConversionRegistry containing all existing rules plus the new rules
   */
  @Override
  public ConversionRegistry withRules(
      Collection<ConversionRule> rules, ConversionRulePriority priority) {
    Map<ConversionRulePriority, List<ConversionRule>> newRules = new EnumMap<>(rulesByPriority);
    List<ConversionRule> updated = new ArrayList<>(rulesByPriority.get(priority));
    updated.addAll(rules);
    newRules.put(priority, List.copyOf(updated));
    return new LayeredConversionRegistry(newRules);
  }
}
