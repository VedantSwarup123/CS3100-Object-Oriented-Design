package app.cookyourbooks.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ExactQuantityTest {

  @Test
  void testConstructorWithValidAmount() {
    ExactQuantity eq = new ExactQuantity(2.5, Unit.CUP);
    assertEquals(2.5, eq.getAmount(), 0.001);
    assertEquals(Unit.CUP, eq.getUnit());
  }

  @Test
  void testConstructorWithAmountOfOne() {
    ExactQuantity eq = new ExactQuantity(1.0, Unit.GRAM);
    assertEquals(1.0, eq.getAmount(), 0.001);
  }

  @Test
  void testConstructorWithSmallPositiveAmount() {
    ExactQuantity eq = new ExactQuantity(0.001, Unit.TEASPOON);
    assertEquals(0.001, eq.getAmount(), 0.0001);
  }

  @Test
  void testConstructorRejectsZeroAmount() {
    assertThrows(IllegalArgumentException.class, () -> new ExactQuantity(0.0, Unit.CUP));
  }

  @Test
  void testConstructorRejectsNegativeAmount() {
    assertThrows(IllegalArgumentException.class, () -> new ExactQuantity(-1.0, Unit.CUP));
  }

  @Test
  void testConstructorRejectsNegativeSmallAmount() {
    assertThrows(IllegalArgumentException.class, () -> new ExactQuantity(-0.001, Unit.CUP));
  }

  @Test
  void testToDecimalReturnsAmount() {
    ExactQuantity eq = new ExactQuantity(3.14159, Unit.LITER);
    assertEquals(3.14159, eq.toDecimal(), 0.00001);
  }

  @Test
  void testToStringSingularFormWhenAmountIsOne() {
    ExactQuantity eq = new ExactQuantity(1.0, Unit.CUP);
    assertEquals("1 cup", eq.toString());
  }

  @Test
  void testToStringPluralFormWhenAmountIsNotOne() {
    ExactQuantity eq = new ExactQuantity(2.5, Unit.CUP);
    assertEquals("2.5 cups", eq.toString());
  }

  @Test
  void testToStringWholeNumberFormatting() {
    ExactQuantity eq = new ExactQuantity(2.0, Unit.CUP);
    assertEquals("2 cups", eq.toString());
  }

  @Test
  void testToStringDecimalPrecision() {
    ExactQuantity eq = new ExactQuantity(2.123, Unit.GRAM);
    assertEquals("2.123 g", eq.toString());
  }

  @Test
  void testToStringRemovesTrailingZeros() {
    ExactQuantity eq = new ExactQuantity(2.100, Unit.CUP);
    assertEquals("2.1 cups", eq.toString());
  }

  @Test
  void testToStringWithMetricUnit() {
    ExactQuantity eq = new ExactQuantity(100, Unit.GRAM);
    assertEquals("100 g", eq.toString());
  }

  @Test
  void testToStringWithTablespoon() {
    ExactQuantity eq = new ExactQuantity(2.0, Unit.TABLESPOON);
    assertEquals("2 tbsp", eq.toString());
  }

  @Test
  void testToStringSingularWithGram() {
    ExactQuantity eq = new ExactQuantity(1.0, Unit.GRAM);
    assertEquals("1 g", eq.toString());
  }

  @Test
  void testToStringFractionalLessThanOne() {
    ExactQuantity eq = new ExactQuantity(0.5, Unit.CUP);
    assertEquals("0.5 cups", eq.toString());
  }

  @Test
  void testGetUnitReturnsCorrectUnit() {
    ExactQuantity eq = new ExactQuantity(5.0, Unit.KILOGRAM);
    assertEquals(Unit.KILOGRAM, eq.getUnit());
  }

  @Test
  void testDecimalPrecisionConstantIsThree() {
    assertEquals(3, ExactQuantity.DECIMAL_PRECISION);
  }

  @Test
  void testToStringPluralFormWhenAmountIsLessThanOne() {
    ExactQuantity eq = new ExactQuantity(0.99, Unit.CUP);
    assertEquals("0.99 cups", eq.toString());
  }

  @Test
  void testToStringPluralFormWhenAmountIsGreaterThanOne() {
    ExactQuantity eq = new ExactQuantity(1.01, Unit.CUP);
    assertEquals("1.01 cups", eq.toString());
  }

  @Test
  void testToStringSingularDecisionBeforeFormatting() {
    // 1.0004 rounds to 1 when formatted, but should still use plural
    ExactQuantity eq = new ExactQuantity(1.0004, Unit.CUP);
    assertEquals("1 cups", eq.toString());
  }

  @Test
  void testToStringWithPinchUnit() {
    ExactQuantity eq = new ExactQuantity(2.0, Unit.PINCH);
    assertEquals("2 pinches", eq.toString());
  }

  @Test
  void testToStringSingularWithPinchUnit() {
    ExactQuantity eq = new ExactQuantity(1.0, Unit.PINCH);
    assertEquals("1 pinch", eq.toString());
  }

  @Test
  void testToStringVerySmallAmount() {
    ExactQuantity eq = new ExactQuantity(0.001, Unit.GRAM);
    assertEquals("0.001 g", eq.toString());
  }
}
