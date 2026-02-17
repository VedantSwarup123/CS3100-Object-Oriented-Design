package app.cookyourbooks.conversion;

import org.jspecify.annotations.Nullable;

import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Quantity;
import app.cookyourbooks.model.RangeQuantity;
import app.cookyourbooks.model.Unit;

/**
 * A record representing a single conversion rule between units.
 *
 * <p>Conversion rules can be generic (applying to all ingredients) or ingredient-specific (applying
 * only to a particular ingredient). Ingredient-specific rules enable density-based conversions,
 * such as converting cups of flour to grams.
 *
 * @param fromUnit the source unit for this conversion (never null)
 * @param toUnit the target unit for this conversion (never null)
 * @param factor the multiplication factor (e.g., 236.588 for cups→mL, must be positive)
 * @param ingredientName if non-null, this rule only applies to this ingredient (case-insensitive)
 */
public record ConversionRule(
    Unit fromUnit, Unit toUnit, double factor, @Nullable String ingredientName) {

  /**
   * Compact constructor that validates the record components.
   *
   * @throws IllegalArgumentException if factor is not positive
   */
  public ConversionRule {
    if (fromUnit == null) {
      throw new IllegalArgumentException("fromUnit must not be null");
    }
    if (toUnit == null) {
      throw new IllegalArgumentException("toUnit must not be null");
    }
    if (factor <= 0) {
      throw new IllegalArgumentException("factor must be positive");
    }
  }

  /**
   * Returns true if this rule can convert from the given unit to the target unit.
   *
   * <p>If this rule has an ingredientName, it also checks that the ingredient matches
   * (case-insensitive). If ingredientName is null (generic rule), it matches any ingredient.
   *
   * @param from the source unit (must not be null)
   * @param to the target unit (must not be null)
   * @param ingredient the ingredient name to check (may be null for generic checks)
   * @return true if this rule can perform the conversion
   */
  public boolean canConvert(Unit from, Unit to, @Nullable String ingredient) {
    // units must match
    if (fromUnit != from || toUnit != to) {
      return false;
    }
    // if this is a generic rule, it matches anything
    if (ingredientName == null) {
      return true;
    }
    // ingredient-specific rule needs matching ingredient
    if (ingredient == null) {
      return false;
    }
    return ingredientName.equalsIgnoreCase(ingredient);
  }

  /**
   * Converts the given quantity using this rule's conversion factor.
   *
   * @param quantity the quantity to convert (must not be null, and its unit must equal fromUnit)
   * @return a new Quantity with converted amount(s) and toUnit
   * @throws IllegalArgumentException if quantity.getUnit() does not equal fromUnit
   */
  public Quantity convert(Quantity quantity) {
    if (quantity.getUnit() != fromUnit) {
      throw new IllegalArgumentException("quantity unit must match fromUnit");
    }
    // preserve RangeQuantity type
    if (quantity instanceof RangeQuantity rq) {
      return new RangeQuantity(rq.getMin() * factor, rq.getMax() * factor, toUnit);
    }
    return new ExactQuantity(quantity.toDecimal() * factor, toUnit);
  }
}
