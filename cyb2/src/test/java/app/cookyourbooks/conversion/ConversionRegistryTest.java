package app.cookyourbooks.conversion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import app.cookyourbooks.exception.UnsupportedConversionException;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Quantity;
import app.cookyourbooks.model.Unit;

// Tests for the {@link ConversionRegistry} interface.
class ConversionRegistryTest {

  private ConversionRegistry standardRegistry() {
    return new LayeredConversionRegistry()
        .withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD);
  }

  @Nested
  @DisplayName("convert(Quantity, Unit)")
  class ConvertWithoutIngredient {

    @Test
    @DisplayName("should convert quantity using standard conversion rules")
    void shouldConvertUsingStandardRules() throws UnsupportedConversionException {
      ConversionRegistry registry = standardRegistry();
      Quantity cups = new ExactQuantity(2, Unit.CUP);

      Quantity result = registry.convert(cups, Unit.MILLILITER);

      assertThat(result.getUnit()).isEqualTo(Unit.MILLILITER);
      // 2 cups * 236.588 ml/cup = 473.176 ml
      assertThat(result.toDecimal()).isCloseTo(473.176, within(0.01));
    }

    @Test
    @DisplayName("throws for unsupported conversion")
    void throwsForUnsupportedConversion() {
      ConversionRegistry registry = standardRegistry();
      Quantity cups = new ExactQuantity(1, Unit.CUP);

      // cant convert volume to weight without density
      assertThatThrownBy(() -> registry.convert(cups, Unit.GRAM))
          .isInstanceOf(UnsupportedConversionException.class);
    }

    @Test
    @DisplayName("should not match ingredient-specific rules without ingredient context")
    void shouldNotMatchIngredientSpecificRulesWithoutContext() {
      ConversionRule flourRule = new ConversionRule(Unit.CUP, Unit.GRAM, 125.0, "flour");
      ConversionRegistry registry =
          new LayeredConversionRegistry().withRule(flourRule, ConversionRulePriority.STANDARD);

      Quantity cups = new ExactQuantity(1, Unit.CUP);
      assertThatThrownBy(() -> registry.convert(cups, Unit.GRAM))
          .isInstanceOf(UnsupportedConversionException.class);
    }

    @Test
    @DisplayName("earlier-added rules take precedence over later-added rules")
    void earlierRulesTakePrecedence() throws UnsupportedConversionException {
      ConversionRule earlierRule = new ConversionRule(Unit.CUP, Unit.TABLESPOON, 16.0, null);
      ConversionRule laterRule = new ConversionRule(Unit.CUP, Unit.TABLESPOON, 20.0, null);
      ConversionRegistry registry =
          new LayeredConversionRegistry()
              .withRule(earlierRule, ConversionRulePriority.STANDARD)
              .withRule(laterRule, ConversionRulePriority.STANDARD);

      Quantity result = registry.convert(new ExactQuantity(1, Unit.CUP), Unit.TABLESPOON);

      assertThat(result.toDecimal()).isCloseTo(16.0, within(0.01));
    }
  }

  @Nested
  @DisplayName("convert(Quantity, Unit, String)")
  class ConvertWithIngredient {

    @Test
    @DisplayName("should convert quantity with ingredient context")
    void shouldConvertWithIngredientContext() throws UnsupportedConversionException {
      ConversionRule flourRule = new ConversionRule(Unit.CUP, Unit.GRAM, 125.0, "flour");
      ConversionRegistry registry =
          new LayeredConversionRegistry()
              .withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD)
              .withRule(flourRule, ConversionRulePriority.STANDARD);
      Quantity cups = new ExactQuantity(2, Unit.CUP);

      Quantity result = registry.convert(cups, Unit.GRAM, "flour");

      assertThat(result.getUnit()).isEqualTo(Unit.GRAM);
      assertThat(result.toDecimal()).isCloseTo(250.0, within(0.01));
    }

    @Test
    @DisplayName("should use house conversion rule for flour volume to weight")
    void shouldUseHouseRuleForFlourVolumeToWeight() throws UnsupportedConversionException {
      ConversionRule houseFlourRule = new ConversionRule(Unit.CUP, Unit.GRAM, 120.0, "flour");
      ConversionRegistry registry =
          new LayeredConversionRegistry()
              .withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD)
              .withRule(houseFlourRule, ConversionRulePriority.HOUSE);
      Quantity cups = new ExactQuantity(2, Unit.CUP);

      Quantity result = registry.convert(cups, Unit.GRAM, "flour");

      assertThat(result.getUnit()).isEqualTo(Unit.GRAM);
      assertThat(result.toDecimal()).isCloseTo(240.0, within(0.01));
    }

    @Test
    @DisplayName("house priority beats recipe priority")
    void housePriorityBeatsRecipe() throws UnsupportedConversionException {
      ConversionRule houseRule = new ConversionRule(Unit.CUP, Unit.GRAM, 100.0, "flour");
      ConversionRule recipeRule = new ConversionRule(Unit.CUP, Unit.GRAM, 130.0, "flour");
      ConversionRegistry registry =
          new LayeredConversionRegistry()
              .withRule(recipeRule, ConversionRulePriority.RECIPE)
              .withRule(houseRule, ConversionRulePriority.HOUSE);

      Quantity result = registry.convert(new ExactQuantity(1, Unit.CUP), Unit.GRAM, "flour");

      assertThat(result.toDecimal()).isCloseTo(100.0, within(0.01));
    }

    @Test
    @DisplayName("ingredient-specific beats generic at same priority")
    void ingredientSpecificBeatsGeneric() throws UnsupportedConversionException {
      ConversionRule genericRule = new ConversionRule(Unit.CUP, Unit.GRAM, 200.0, null);
      ConversionRule flourRule = new ConversionRule(Unit.CUP, Unit.GRAM, 125.0, "flour");
      ConversionRegistry registry =
          new LayeredConversionRegistry()
              .withRule(genericRule, ConversionRulePriority.STANDARD)
              .withRule(flourRule, ConversionRulePriority.STANDARD);

      Quantity result = registry.convert(new ExactQuantity(1, Unit.CUP), Unit.GRAM, "flour");

      assertThat(result.toDecimal()).isCloseTo(125.0, within(0.01));
    }

    @Test
    @DisplayName("exception message should include ingredient name when conversion fails")
    void exceptionShouldIncludeIngredientName() {
      ConversionRegistry registry = new LayeredConversionRegistry();
      Quantity cups = new ExactQuantity(1, Unit.CUP);

      assertThatThrownBy(() -> registry.convert(cups, Unit.GRAM, "sugar"))
          .isInstanceOf(UnsupportedConversionException.class)
          .hasMessageContaining("sugar");
    }

    @Test
    @DisplayName("HOUSE generic beats RECIPE specific")
    void houseGenericBeatsRecipeSpecific() throws UnsupportedConversionException {
      ConversionRule houseGeneric = new ConversionRule(Unit.CUP, Unit.GRAM, 100.0, null);
      ConversionRule recipeSpecific = new ConversionRule(Unit.CUP, Unit.GRAM, 200.0, "flour");
      ConversionRegistry registry =
          new LayeredConversionRegistry()
              .withRule(recipeSpecific, ConversionRulePriority.RECIPE)
              .withRule(houseGeneric, ConversionRulePriority.HOUSE);

      Quantity result = registry.convert(new ExactQuantity(1, Unit.CUP), Unit.GRAM, "flour");

      assertThat(result.toDecimal()).isCloseTo(100.0, within(0.01));
    }
  }

  @Nested
  @DisplayName("Registry Immutability")
  class RegistryImmutability {

    @Test
    @DisplayName("withRule should not modify the original registry")
    void withRuleShouldNotModifyOriginal() {
      ConversionRegistry original = new LayeredConversionRegistry();
      ConversionRule rule = new ConversionRule(Unit.CUP, Unit.GRAM, 125.0, "flour");

      ConversionRegistry newRegistry = original.withRule(rule, ConversionRulePriority.STANDARD);

      Quantity cups = new ExactQuantity(1, Unit.CUP);
      assertThatThrownBy(() -> original.convert(cups, Unit.GRAM, "flour"))
          .isInstanceOf(UnsupportedConversionException.class);
      assertThatCode(() -> newRegistry.convert(cups, Unit.GRAM, "flour"))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("withRules should not modify the original registry")
    void withRulesShouldNotModifyOriginal() {
      ConversionRegistry original = new LayeredConversionRegistry();
      ConversionRegistry newRegistry =
          original.withRules(StandardConversions.getAllRules(), ConversionRulePriority.STANDARD);

      Quantity cups = new ExactQuantity(1, Unit.CUP);
      assertThatThrownBy(() -> original.convert(cups, Unit.TABLESPOON))
          .isInstanceOf(UnsupportedConversionException.class);
      assertThatCode(() -> newRegistry.convert(cups, Unit.TABLESPOON)).doesNotThrowAnyException();
    }
  }
}
