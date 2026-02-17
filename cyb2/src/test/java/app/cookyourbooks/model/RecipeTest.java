package app.cookyourbooks.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import app.cookyourbooks.conversion.ConversionRegistry;
import app.cookyourbooks.conversion.ConversionRule;
import app.cookyourbooks.conversion.ConversionRulePriority;
import app.cookyourbooks.conversion.LayeredConversionRegistry;
import app.cookyourbooks.conversion.StandardConversions;
import app.cookyourbooks.exception.UnsupportedConversionException;

/** Tests for the {@link Recipe} class. */
class RecipeTest {

  @Nested
  @DisplayName("Recipe Transformations")
  class RecipeTransformations {

    private ConversionRegistry standardRegistry() {
      return new LayeredConversionRegistry()
          .withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD);
    }

    @Nested
    @DisplayName("scale()")
    class Scale {

      @Test
      @DisplayName("should scale MeasuredIngredient quantities by the given factor")
      void shouldScaleMeasuredIngredientQuantities() {
        Ingredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test Recipe", null, List.of(flour), List.of(), List.of());
        ConversionRegistry registry = standardRegistry();

        Recipe scaled = recipe.scale(2.0, registry);

        MeasuredIngredient scaledFlour = (MeasuredIngredient) scaled.getIngredients().get(0);
        assertThat(scaledFlour.getQuantity().getUnit()).isEqualTo(Unit.CUP);
        assertThat(scaledFlour.getQuantity().toDecimal()).isCloseTo(4.0, within(0.001));
      }

      @Test
      @DisplayName("vague ingredients stay unchanged when scaling")
      void vagueIngredientsUnchanged() {
        Ingredient salt = new VagueIngredient("salt", "a pinch", null, null);
        Ingredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test Recipe", null, List.of(flour, salt), List.of(), List.of());

        Recipe scaled = recipe.scale(3.0, standardRegistry());

        assertThat(scaled.getIngredients().get(1)).isInstanceOf(VagueIngredient.class);
        VagueIngredient scaledSalt = (VagueIngredient) scaled.getIngredients().get(1);
        assertThat(scaledSalt.getDescription()).isEqualTo("a pinch");
      }

      @Test
      @DisplayName("servings get scaled too")
      void servingsScaled() {
        Recipe recipe =
            new Recipe("Test", new ExactQuantity(4, Unit.WHOLE), List.of(), List.of(), List.of());

        Recipe scaled = recipe.scale(0.5, standardRegistry());

        Quantity scaledServings = Objects.requireNonNull(scaled.getServings());
        assertThat(scaledServings.toDecimal()).isCloseTo(2.0, within(0.001));
      }

      @Test
      @DisplayName("throws if factor is not positive")
      void throwsOnNonPositiveFactor() {
        Recipe recipe = new Recipe("Test", null, List.of(), List.of(), List.of());

        assertThatThrownBy(() -> recipe.scale(0, standardRegistry()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> recipe.scale(-1, standardRegistry()))
            .isInstanceOf(IllegalArgumentException.class);
      }

      @Test
      @DisplayName("should scale IngredientRefs in instructions")
      void shouldScaleIngredientRefsInInstructions() {
        MeasuredIngredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null);
        IngredientRef flourRef = new IngredientRef(flour, new ExactQuantity(1, Unit.CUP));
        Instruction step = new Instruction(1, "Add flour", List.of(flourRef));
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(step), List.of());

        Recipe scaled = recipe.scale(2.0, standardRegistry());

        Instruction scaledStep = scaled.getInstructions().get(0);
        IngredientRef scaledRef = scaledStep.getIngredientRefs().get(0);
        assertThat(scaledRef.quantity().toDecimal()).isCloseTo(2.0, within(0.001));
        assertThat(scaledRef.quantity().getUnit()).isEqualTo(Unit.CUP);
      }

      @Test
      @DisplayName("IngredientRef quantity must actually change after scaling")
      void ingredientRefQuantityMustChange() {
        MeasuredIngredient sugar =
            new MeasuredIngredient("sugar", new ExactQuantity(1, Unit.CUP), null, null);
        IngredientRef sugarRef = new IngredientRef(sugar, new ExactQuantity(0.5, Unit.CUP));
        Instruction step = new Instruction(1, "Add half the sugar", List.of(sugarRef));
        Recipe recipe = new Recipe("Test", null, List.of(sugar), List.of(step), List.of());

        Recipe scaled = recipe.scale(3.0, standardRegistry());

        IngredientRef scaledRef = scaled.getInstructions().get(0).getIngredientRefs().get(0);
        assertThat(scaledRef.quantity().toDecimal()).isCloseTo(1.5, within(0.001));
      }

      @Test
      @DisplayName("should preserve ingredient preparation and notes when scaling")
      void shouldPreserveIngredientMetadata() {
        MeasuredIngredient flour =
            new MeasuredIngredient(
                "flour", new ExactQuantity(2, Unit.CUP), "sifted", "use unbleached");
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of());

        Recipe scaled = recipe.scale(2.0, standardRegistry());

        MeasuredIngredient scaledFlour = (MeasuredIngredient) scaled.getIngredients().get(0);
        assertThat(scaledFlour.getPreparation()).isEqualTo("sifted");
        assertThat(scaledFlour.getNotes()).isEqualTo("use unbleached");
      }

      @Test
      @DisplayName("metadata should not be null after scaling when originally present")
      void metadataShouldNotBeNullAfterScaling() {
        MeasuredIngredient butter =
            new MeasuredIngredient(
                "butter", new ExactQuantity(1, Unit.TABLESPOON), "softened", "room temperature");
        Recipe recipe = new Recipe("Test", null, List.of(butter), List.of(), List.of());

        Recipe scaled = recipe.scale(4.0, standardRegistry());

        MeasuredIngredient scaledButter = (MeasuredIngredient) scaled.getIngredients().get(0);
        assertThat(scaledButter.getQuantity().toDecimal()).isCloseTo(4.0, within(0.001));
        assertThat(scaledButter.getPreparation()).isNotNull();
        assertThat(scaledButter.getNotes()).isNotNull();
        assertThat(scaledButter.getPreparation()).isEqualTo("softened");
        assertThat(scaledButter.getNotes()).isEqualTo("room temperature");
      }

      @Test
      @DisplayName("should preserve RangeQuantity structure when scaling")
      void shouldPreserveRangeQuantityStructure() {
        RangeQuantity range = new RangeQuantity(1, 2, Unit.CUP);
        MeasuredIngredient flour = new MeasuredIngredient("flour", range, null, null);
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of());

        Recipe scaled = recipe.scale(2.0, standardRegistry());

        MeasuredIngredient scaledFlour = (MeasuredIngredient) scaled.getIngredients().get(0);
        Quantity scaledQty = scaledFlour.getQuantity();
        assertThat(scaledQty).isInstanceOf(RangeQuantity.class);
        RangeQuantity scaledRange = (RangeQuantity) scaledQty;
        assertThat(scaledRange.getMin()).isCloseTo(2.0, within(0.001));
        assertThat(scaledRange.getMax()).isCloseTo(4.0, within(0.001));
      }
    }

    @Nested
    @DisplayName("scaleToTarget()")
    class ScaleToTarget {

      @Test
      @DisplayName("should scale recipe so ingredient reaches target amount")
      void shouldScaleRecipeToTargetAmount() throws UnsupportedConversionException {
        Ingredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test Recipe", null, List.of(flour), List.of(), List.of());
        ConversionRegistry registry = standardRegistry();

        Quantity targetAmount = new ExactQuantity(4, Unit.CUP);
        Recipe scaled = recipe.scaleToTarget("flour", targetAmount, registry);

        MeasuredIngredient scaledFlour = (MeasuredIngredient) scaled.getIngredients().get(0);
        assertThat(scaledFlour.getQuantity().getUnit()).isEqualTo(Unit.CUP);
        assertThat(scaledFlour.getQuantity().toDecimal()).isCloseTo(4.0, within(0.001));
      }

      @Test
      @DisplayName("throws when ingredient not found")
      void throwsWhenIngredientNotFound() {
        Recipe recipe = new Recipe("Test", null, List.of(), List.of(), List.of());

        assertThatThrownBy(
                () ->
                    recipe.scaleToTarget(
                        "sugar", new ExactQuantity(1, Unit.CUP), standardRegistry()))
            .isInstanceOf(UnsupportedConversionException.class);
      }

      @Test
      @DisplayName("case insensitive ingredient matching")
      void caseInsensitiveMatch() throws UnsupportedConversionException {
        Ingredient flour =
            new MeasuredIngredient("Flour", new ExactQuantity(1, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of());

        Recipe scaled =
            recipe.scaleToTarget("FLOUR", new ExactQuantity(3, Unit.CUP), standardRegistry());

        MeasuredIngredient scaledFlour = (MeasuredIngredient) scaled.getIngredients().get(0);
        assertThat(scaledFlour.getQuantity().toDecimal()).isCloseTo(3.0, within(0.001));
      }

      @Test
      @DisplayName("should preserve ingredient metadata when scaling to target")
      void shouldPreserveMetadataWhenScalingToTarget() throws UnsupportedConversionException {
        MeasuredIngredient flour =
            new MeasuredIngredient(
                "flour", new ExactQuantity(1, Unit.CUP), "sifted", "all-purpose");
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of());

        Recipe scaled =
            recipe.scaleToTarget("flour", new ExactQuantity(2, Unit.CUP), standardRegistry());

        MeasuredIngredient scaledFlour = (MeasuredIngredient) scaled.getIngredients().get(0);
        assertThat(scaledFlour.getPreparation()).isEqualTo("sifted");
        assertThat(scaledFlour.getNotes()).isEqualTo("all-purpose");
      }

      @Test
      @DisplayName("recipe rules at RECIPE priority should beat STANDARD rules")
      void recipeRulesBeatStandardRules() throws UnsupportedConversionException {
        ConversionRule recipeFlourRule = new ConversionRule(Unit.CUP, Unit.GRAM, 150.0, "flour");
        MeasuredIngredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(1, Unit.CUP), null, null);
        MeasuredIngredient sugar =
            new MeasuredIngredient("sugar", new ExactQuantity(1, Unit.CUP), null, null);
        Recipe recipe =
            new Recipe("Test", null, List.of(flour, sugar), List.of(), List.of(recipeFlourRule));

        ConversionRule standardFlourRule = new ConversionRule(Unit.CUP, Unit.GRAM, 125.0, "flour");
        ConversionRegistry registry =
            new LayeredConversionRegistry()
                .withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD)
                .withRule(standardFlourRule, ConversionRulePriority.STANDARD);

        Recipe scaled = recipe.scaleToTarget("flour", new ExactQuantity(300, Unit.GRAM), registry);

        MeasuredIngredient scaledSugar = (MeasuredIngredient) scaled.getIngredients().get(1);
        assertThat(scaledSugar.getQuantity().toDecimal()).isCloseTo(2.0, within(0.1));
      }
    }

    @Nested
    @DisplayName("convert()")
    class Convert {

      @Test
      @DisplayName("should convert MeasuredIngredient quantities to target unit")
      void shouldConvertMeasuredIngredientQuantities() throws UnsupportedConversionException {
        Ingredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test Recipe", null, List.of(flour), List.of(), List.of());
        ConversionRegistry registry = standardRegistry();

        Recipe converted = recipe.convert(Unit.MILLILITER, registry);

        MeasuredIngredient convertedFlour = (MeasuredIngredient) converted.getIngredients().get(0);
        assertThat(convertedFlour.getQuantity().getUnit()).isEqualTo(Unit.MILLILITER);
        // 2 cups ~ 473.176 ml
        assertThat(convertedFlour.getQuantity().toDecimal()).isCloseTo(473.176, within(0.1));
      }

      @Test
      @DisplayName("vague ingredients unchanged when converting")
      void vagueIngredientsUnchanged() throws UnsupportedConversionException {
        Ingredient salt = new VagueIngredient("salt", "a pinch", null, null);
        Ingredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(1, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test", null, List.of(flour, salt), List.of(), List.of());

        Recipe converted = recipe.convert(Unit.MILLILITER, standardRegistry());

        assertThat(converted.getIngredients().get(1)).isInstanceOf(VagueIngredient.class);
      }

      @Test
      @DisplayName("uses recipe-specific conversion rules")
      void usesRecipeRules() throws UnsupportedConversionException {
        ConversionRule flourDensity = new ConversionRule(Unit.CUP, Unit.GRAM, 120.0, "flour");
        Ingredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(1, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of(flourDensity));

        Recipe converted = recipe.convert(Unit.GRAM, standardRegistry());

        MeasuredIngredient convertedFlour = (MeasuredIngredient) converted.getIngredients().get(0);
        assertThat(convertedFlour.getQuantity().toDecimal()).isCloseTo(120.0, within(0.001));
      }

      @Test
      @DisplayName("should preserve ingredient metadata when converting")
      void shouldPreserveMetadataWhenConverting() throws UnsupportedConversionException {
        MeasuredIngredient flour =
            new MeasuredIngredient(
                "flour", new ExactQuantity(1, Unit.CUP), "sifted", "use bread flour");
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of());

        Recipe converted = recipe.convert(Unit.TABLESPOON, standardRegistry());

        MeasuredIngredient convertedFlour = (MeasuredIngredient) converted.getIngredients().get(0);
        assertThat(convertedFlour.getPreparation()).isEqualTo("sifted");
        assertThat(convertedFlour.getNotes()).isEqualTo("use bread flour");
      }

      @Test
      @DisplayName("should convert IngredientRefs in instructions")
      void shouldConvertInstructionRefs() throws UnsupportedConversionException {
        ConversionRule flourDensity = new ConversionRule(Unit.CUP, Unit.GRAM, 125.0, "flour");
        MeasuredIngredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null);
        IngredientRef flourRef = new IngredientRef(flour, new ExactQuantity(1, Unit.CUP));
        Instruction step = new Instruction(1, "Add some flour", List.of(flourRef));
        Recipe recipe =
            new Recipe("Test", null, List.of(flour), List.of(step), List.of(flourDensity));

        Recipe converted = recipe.convert(Unit.GRAM, standardRegistry());

        Instruction convertedStep = converted.getInstructions().get(0);
        IngredientRef convertedRef = convertedStep.getIngredientRefs().get(0);
        assertThat(convertedRef.quantity().toDecimal()).isCloseTo(125.0, within(0.1));
        assertThat(convertedRef.quantity().getUnit()).isEqualTo(Unit.GRAM);
      }

      @Test
      @DisplayName("should throw when conversion is not possible")
      void shouldThrowWhenConversionNotPossible() {
        MeasuredIngredient flour =
            new MeasuredIngredient("flour", new ExactQuantity(1, Unit.CUP), null, null);
        Recipe recipe = new Recipe("Test", null, List.of(flour), List.of(), List.of());

        assertThatThrownBy(() -> recipe.convert(Unit.GRAM, standardRegistry()))
            .isInstanceOf(UnsupportedConversionException.class);
      }
    }
  }
}
