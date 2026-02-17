package app.cookyourbooks.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import app.cookyourbooks.conversion.ConversionRegistry;
import app.cookyourbooks.conversion.ConversionRulePriority;
import app.cookyourbooks.conversion.LayeredConversionRegistry;
import app.cookyourbooks.conversion.StandardConversions;
import app.cookyourbooks.exception.UnsupportedConversionException;

/** Tests for the {@link Recipe} class. */
class RecipeTest {

  @Nested
  @DisplayName("Recipe Transformations")
  class RecipeTransformations {

    /** Helper method to create a standard registry with all standard conversions. */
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

        // TODO: Enhance this test! A good next step would be to verify that
        // VagueIngredients remain unchanged after scaling. What else should you test?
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

        // TODO: Enhance this test! A good next step would be to verify that
        // the recipe is scaled to the target amount.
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

        // TODO: Enhance this test! A good next step would be to verify that
        // the recipe is converted to the target unit.
      }
    }
  }
}
