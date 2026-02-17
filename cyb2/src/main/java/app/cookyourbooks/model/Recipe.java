package app.cookyourbooks.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import app.cookyourbooks.conversion.ConversionRegistry;
import app.cookyourbooks.conversion.ConversionRule;
import app.cookyourbooks.conversion.ConversionRulePriority;
import app.cookyourbooks.exception.UnsupportedConversionException;

/**
 * Represents a complete recipe.
 *
 * <p>Recipes are immutable value objects. A recipe contains:
 *
 * <ul>
 *   <li>A title (the name of the recipe)
 *   <li>Optional servings (how many portions the recipe makes)
 *   <li>A list of ingredients (both {@link MeasuredIngredient} and {@link VagueIngredient})
 *   <li>A list of instructions (step-by-step directions)
 *   <li>Recipe-specific conversion rules (e.g., density conversions for ingredients in this recipe)
 * </ul>
 *
 * <p><strong>Design Note:</strong> This class provides getters for recipe data. You must design how
 * to implement recipe transformations (scaling, unit conversion) using the {@link
 * ConversionRegistry} service. Consider where transformation logic should live and how to maintain
 * separation of concerns.
 */
public class Recipe {

  private final String title;
  private final @Nullable Quantity servings;
  private final List<Ingredient> ingredients;
  private final List<Instruction> instructions;
  private final List<ConversionRule> conversionRules;

  /**
   * Constructs a recipe with the given title, servings, ingredients, instructions, and conversion
   * rules.
   *
   * <p>Creates an immutable recipe with defensive copies of all lists.
   *
   * @param title the title of the recipe (must not be null or blank)
   * @param servings the number of servings (may be null if not specified)
   * @param ingredients the list of ingredients (must not be null, but may be empty)
   * @param instructions the list of instructions (must not be null, but may be empty)
   * @param conversionRules recipe-specific conversion rules (must not be null, but may be empty)
   * @throws IllegalArgumentException if title is blank
   */
  public Recipe(
      String title,
      @Nullable Quantity servings,
      List<Ingredient> ingredients,
      List<Instruction> instructions,
      List<ConversionRule> conversionRules) {
    if (title == null || title.isBlank()) {
      throw new IllegalArgumentException("title must not be null or blank");
    }
    this.title = title;
    this.servings = servings;
    this.ingredients = List.copyOf(ingredients);
    this.instructions = List.copyOf(instructions);
    this.conversionRules = List.copyOf(conversionRules);
  }

  /**
   * Returns the title of this recipe.
   *
   * @return the title (never null or blank)
   */
  public String getTitle() {
    return title;
  }

  /**
   * Returns the servings quantity for this recipe.
   *
   * @return the servings quantity, or null if not specified
   */
  public @Nullable Quantity getServings() {
    return servings;
  }

  /**
   * Returns an unmodifiable list of ingredients in this recipe.
   *
   * @return an unmodifiable list of ingredients (never null, may be empty)
   */
  public List<Ingredient> getIngredients() {
    return ingredients;
  }

  /**
   * Returns an unmodifiable list of instructions in this recipe.
   *
   * @return an unmodifiable list of instructions (never null, may be empty)
   */
  public List<Instruction> getInstructions() {
    return instructions;
  }

  /**
   * Returns an unmodifiable list of recipe-specific conversion rules.
   *
   * @return an unmodifiable list of conversion rules (never null, may be empty)
   */
  public List<ConversionRule> getConversionRules() {
    return conversionRules;
  }

  /**
   * Scales all measured ingredient quantities by the given factor.
   *
   * <p>This method scales all {@link MeasuredIngredient} quantities by the factor. {@link
   * VagueIngredient}s remain unchanged. If servings are present, they are also scaled. Ingredient
   * references in instructions are also scaled.
   *
   * @param factor the scaling factor (must be positive)
   * @param registry the conversion registry to use (must not be null)
   * @return a new Recipe with scaled quantities
   * @throws IllegalArgumentException if factor is not positive
   */
  public Recipe scale(double factor, ConversionRegistry registry) {
    if (factor <= 0) {
      throw new IllegalArgumentException("factor must be positive");
    }

    // scale ingredients
    List<Ingredient> scaledIngredients = new ArrayList<>();
    for (Ingredient ing : ingredients) {
      if (ing instanceof MeasuredIngredient mi) {
        Quantity scaledQty = scaleQuantity(mi.getQuantity(), factor);
        scaledIngredients.add(
            new MeasuredIngredient(mi.getName(), scaledQty, mi.getPreparation(), mi.getNotes()));
      } else {
        scaledIngredients.add(ing);
      }
    }

    // scale servings if present
    Quantity scaledServings = servings != null ? scaleQuantity(servings, factor) : null;

    // scale ingredient refs in instructions
    List<Instruction> scaledInstructions = scaleInstructions(factor);

    return new Recipe(
        title, scaledServings, scaledIngredients, scaledInstructions, conversionRules);
  }

  private Quantity scaleQuantity(Quantity qty, double factor) {
    if (qty instanceof RangeQuantity rq) {
      return new RangeQuantity(rq.getMin() * factor, rq.getMax() * factor, rq.getUnit());
    } else {
      return new ExactQuantity(qty.toDecimal() * factor, qty.getUnit());
    }
  }

  private List<Instruction> scaleInstructions(double factor) {
    List<Instruction> result = new ArrayList<>();
    for (Instruction inst : instructions) {
      List<IngredientRef> scaledRefs = new ArrayList<>();
      for (IngredientRef ref : inst.getIngredientRefs()) {
        Ingredient ing = ref.ingredient();
        if (ing instanceof MeasuredIngredient mi) {
          // scale both the ref quantity and the ingredient quantity
          Quantity scaledQty = scaleQuantity(ref.quantity(), factor);
          Quantity ingScaled = scaleQuantity(mi.getQuantity(), factor);
          MeasuredIngredient scaledIng =
              new MeasuredIngredient(mi.getName(), ingScaled, mi.getPreparation(), mi.getNotes());
          scaledRefs.add(new IngredientRef(scaledIng, scaledQty));
        } else {
          // VagueIngredient refs should not be scaled
          scaledRefs.add(ref);
        }
      }
      result.add(new Instruction(inst.getStepNumber(), inst.getText(), scaledRefs));
    }
    return result;
  }

  /**
   * Scales the recipe so that the named ingredient reaches the target amount.
   *
   * <p>This method finds the first {@link MeasuredIngredient} matching the ingredient name
   * (case-insensitive), converts its quantity to match the target amount's unit if needed, then
   * calculates the scaling factor and scales the entire recipe accordingly.
   *
   * <p>The registry is enhanced with this recipe's conversion rules at {@link
   * app.cookyourbooks.conversion.ConversionRulePriority#RECIPE} priority for the conversion.
   *
   * @param ingredientName the name of the ingredient to scale to (must not be null or blank)
   * @param targetAmount the target quantity for the ingredient (must not be null)
   * @param registry the conversion registry to use (must not be null)
   * @return a new Recipe scaled so the ingredient reaches the target amount
   * @throws UnsupportedConversionException if the ingredient is not found, or if conversion between
   *     units is not supported
   * @throws IllegalArgumentException if ingredientName is blank
   */
  public Recipe scaleToTarget(
      String ingredientName, Quantity targetAmount, ConversionRegistry registry)
      throws UnsupportedConversionException {
    if (ingredientName == null || ingredientName.isBlank()) {
      throw new IllegalArgumentException("ingredientName must not be blank");
    }

    // add recipe rules to registry
    ConversionRegistry enhanced =
        registry.withRules(conversionRules, ConversionRulePriority.RECIPE);

    // find the ingredient
    MeasuredIngredient found = null;
    for (Ingredient ing : ingredients) {
      if (ing instanceof MeasuredIngredient mi && mi.getName().equalsIgnoreCase(ingredientName)) {
        found = mi;
        break;
      }
    }
    if (found == null) {
      throw UnsupportedConversionException.ingredientNotFound(ingredientName);
    }

    // convert current qty to target unit if needed
    Quantity currentQty = found.getQuantity();
    Unit targetUnit = targetAmount.getUnit();
    double currentInTargetUnit;
    if (currentQty.getUnit() == targetUnit) {
      currentInTargetUnit = currentQty.toDecimal();
    } else {
      Quantity converted = enhanced.convert(currentQty, targetUnit, found.getName());
      currentInTargetUnit = converted.toDecimal();
    }

    double factor = targetAmount.toDecimal() / currentInTargetUnit;

    // scale the recipe, then convert matching ingredients to target unit
    Recipe scaled = scale(factor, enhanced);

    // convert ingredients that can be converted to target unit
    List<Ingredient> convertedIngredients = new ArrayList<>();
    for (Ingredient ing : scaled.getIngredients()) {
      if (ing instanceof MeasuredIngredient mi) {
        try {
          Quantity conv = enhanced.convert(mi.getQuantity(), targetUnit, mi.getName());
          convertedIngredients.add(
              new MeasuredIngredient(mi.getName(), conv, mi.getPreparation(), mi.getNotes()));
        } catch (UnsupportedConversionException e) {
          convertedIngredients.add(mi);
        }
      } else {
        convertedIngredients.add(ing);
      }
    }

    // convert instruction refs too (best effort - don't fail if some can't convert)
    List<Instruction> convertedInstructions =
        convertInstructionRefsBestEffort(scaled.getInstructions(), targetUnit, enhanced);

    return new Recipe(
        title, scaled.getServings(), convertedIngredients, convertedInstructions, conversionRules);
  }

  /**
   * Converts all measured ingredient quantities to the target unit.
   *
   * <p>This method converts all {@link MeasuredIngredient} quantities to the target unit. {@link
   * VagueIngredient}s remain unchanged. Servings are never converted. Ingredient references in
   * instructions are also converted.
   *
   * <p>The registry is enhanced with this recipe's conversion rules at {@link
   * app.cookyourbooks.conversion.ConversionRulePriority#RECIPE} priority for the conversion.
   *
   * @param targetUnit the target unit for conversion (must not be null)
   * @param registry the conversion registry to use (must not be null)
   * @return a new Recipe with all quantities converted to the target unit
   * @throws UnsupportedConversionException if any conversion is not supported
   */
  public Recipe convert(Unit targetUnit, ConversionRegistry registry)
      throws UnsupportedConversionException {
    ConversionRegistry enhanced =
        registry.withRules(conversionRules, ConversionRulePriority.RECIPE);

    List<Ingredient> convertedIngredients = new ArrayList<>();
    for (Ingredient ing : ingredients) {
      if (ing instanceof MeasuredIngredient mi) {
        Quantity converted = enhanced.convert(mi.getQuantity(), targetUnit, mi.getName());
        convertedIngredients.add(
            new MeasuredIngredient(mi.getName(), converted, mi.getPreparation(), mi.getNotes()));
      } else {
        convertedIngredients.add(ing);
      }
    }

    List<Instruction> convertedInstructions =
        convertInstructionRefs(instructions, targetUnit, enhanced);

    return new Recipe(
        title, servings, convertedIngredients, convertedInstructions, conversionRules);
  }

  private List<Instruction> convertInstructionRefs(
      List<Instruction> insts, Unit targetUnit, ConversionRegistry registry)
      throws UnsupportedConversionException {
    List<Instruction> result = new ArrayList<>();
    for (Instruction inst : insts) {
      List<IngredientRef> convertedRefs = new ArrayList<>();
      for (IngredientRef ref : inst.getIngredientRefs()) {
        Ingredient ing = ref.ingredient();
        Quantity qty = ref.quantity();
        if (ing instanceof MeasuredIngredient mi) {
          // Let exception propagate - don't swallow it
          Quantity convQty = registry.convert(qty, targetUnit, mi.getName());
          Quantity convIngQty = registry.convert(mi.getQuantity(), targetUnit, mi.getName());
          MeasuredIngredient convIng =
              new MeasuredIngredient(mi.getName(), convIngQty, mi.getPreparation(), mi.getNotes());
          convertedRefs.add(new IngredientRef(convIng, convQty));
        } else {
          convertedRefs.add(ref);
        }
      }
      result.add(new Instruction(inst.getStepNumber(), inst.getText(), convertedRefs));
    }
    return result;
  }

  private List<Instruction> convertInstructionRefsBestEffort(
      List<Instruction> insts, Unit targetUnit, ConversionRegistry registry) {
    List<Instruction> result = new ArrayList<>();
    for (Instruction inst : insts) {
      List<IngredientRef> convertedRefs = new ArrayList<>();
      for (IngredientRef ref : inst.getIngredientRefs()) {
        Ingredient ing = ref.ingredient();
        Quantity qty = ref.quantity();
        if (ing instanceof MeasuredIngredient mi) {
          try {
            Quantity convQty = registry.convert(qty, targetUnit, mi.getName());
            Quantity convIngQty = registry.convert(mi.getQuantity(), targetUnit, mi.getName());
            MeasuredIngredient convIng =
                new MeasuredIngredient(
                    mi.getName(), convIngQty, mi.getPreparation(), mi.getNotes());
            convertedRefs.add(new IngredientRef(convIng, convQty));
          } catch (UnsupportedConversionException e) {
            // best effort - keep original if conversion fails
            convertedRefs.add(ref);
          }
        } else {
          convertedRefs.add(ref);
        }
      }
      result.add(new Instruction(inst.getStepNumber(), inst.getText(), convertedRefs));
    }
    return result;
  }

  /**
   * Compares this recipe with the specified object for equality.
   *
   * <p>Two Recipe objects are equal if they have the same title, servings, ingredients (in order),
   * instructions (in order), and conversion rules (in order).
   *
   * @param o the object to compare with
   * @return true if the objects are equal, false otherwise
   */
  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Recipe that)) {
      return false;
    }
    return Objects.equals(title, that.title)
        && Objects.equals(servings, that.servings)
        && Objects.equals(ingredients, that.ingredients)
        && Objects.equals(instructions, that.instructions)
        && Objects.equals(conversionRules, that.conversionRules);
  }

  /**
   * Returns a hash code value for this recipe.
   *
   * @return a hash code value
   */
  @Override
  public int hashCode() {
    return Objects.hash(title, servings, ingredients, instructions, conversionRules);
  }
}
