package app.cookyourbooks.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FractionalQuantityTest {

  @Test
  void testConstructorWithMixedNumber() {
    FractionalQuantity fq = new FractionalQuantity(2, 1, 3, Unit.CUP);
    assertEquals(2, fq.getWhole());
    assertEquals(1, fq.getNumerator());
    assertEquals(3, fq.getDenominator());
    assertEquals(Unit.CUP, fq.getUnit());
  }

  @Test
  void testConstructorWithWholeOnly() {
    FractionalQuantity fq = new FractionalQuantity(3, 0, 1, Unit.GRAM);
    assertEquals(3, fq.getWhole());
    assertEquals(0, fq.getNumerator());
  }

  @Test
  void testConstructorWithFractionOnly() {
    FractionalQuantity fq = new FractionalQuantity(0, 1, 2, Unit.CUP);
    assertEquals(0, fq.getWhole());
    assertEquals(1, fq.getNumerator());
    assertEquals(2, fq.getDenominator());
  }

  @Test
  void testConstructorRejectsNegativeWhole() {
    assertThrows(IllegalArgumentException.class, () -> new FractionalQuantity(-1, 1, 2, Unit.CUP));
  }

  @Test
  void testConstructorRejectsNegativeNumerator() {
    assertThrows(IllegalArgumentException.class, () -> new FractionalQuantity(1, -1, 2, Unit.CUP));
  }

  @Test
  void testConstructorRejectsZeroDenominator() {
    assertThrows(IllegalArgumentException.class, () -> new FractionalQuantity(1, 1, 0, Unit.CUP));
  }

  @Test
  void testConstructorRejectsNegativeDenominator() {
    assertThrows(IllegalArgumentException.class, () -> new FractionalQuantity(1, 1, -1, Unit.CUP));
  }

  @Test
  void testConstructorRejectsZeroQuantity() {
    assertThrows(IllegalArgumentException.class, () -> new FractionalQuantity(0, 0, 1, Unit.CUP));
  }

  @Test
  void testToDecimalMixedNumber() {
    FractionalQuantity fq = new FractionalQuantity(2, 1, 3, Unit.CUP);
    assertEquals(2.333333, fq.toDecimal(), 0.001);
  }

  @Test
  void testToDecimalWholeOnly() {
    FractionalQuantity fq = new FractionalQuantity(3, 0, 1, Unit.CUP);
    assertEquals(3.0, fq.toDecimal(), 0.001);
  }

  @Test
  void testToDecimalFractionOnly() {
    FractionalQuantity fq = new FractionalQuantity(0, 1, 2, Unit.CUP);
    assertEquals(0.5, fq.toDecimal(), 0.001);
  }

  @Test
  void testToStringMixedNumber() {
    FractionalQuantity fq = new FractionalQuantity(2, 1, 3, Unit.CUP);
    assertEquals("2 1/3 cups", fq.toString());
  }

  @Test
  void testToStringWholeOnlyPlural() {
    FractionalQuantity fq = new FractionalQuantity(2, 0, 1, Unit.CUP);
    assertEquals("2 cups", fq.toString());
  }

  @Test
  void testToStringWholeOnlySingular() {
    FractionalQuantity fq = new FractionalQuantity(1, 0, 1, Unit.CUP);
    assertEquals("1 cup", fq.toString());
  }

  @Test
  void testToStringFractionOnlySingular() {
    FractionalQuantity fq = new FractionalQuantity(0, 1, 2, Unit.CUP);
    assertEquals("1/2 cup", fq.toString());
  }

  @Test
  void testToStringFractionOneOverOne() {
    FractionalQuantity fq = new FractionalQuantity(0, 1, 1, Unit.CUP);
    assertEquals("1 cup", fq.toString());
  }

  @Test
  void testToStringWithTablespoon() {
    FractionalQuantity fq = new FractionalQuantity(1, 1, 2, Unit.TABLESPOON);
    assertEquals("1 1/2 tbsp", fq.toString());
  }

  @Test
  void testToStringWithGram() {
    FractionalQuantity fq = new FractionalQuantity(0, 3, 4, Unit.GRAM);
    assertEquals("3/4 g", fq.toString());
  }

  @Test
  void testGetUnitReturnsCorrectUnit() {
    FractionalQuantity fq = new FractionalQuantity(1, 0, 1, Unit.TEASPOON);
    assertEquals(Unit.TEASPOON, fq.getUnit());
  }

  @Test
  void testLargeWhole() {
    FractionalQuantity fq = new FractionalQuantity(100, 0, 1, Unit.GRAM);
    assertEquals(100.0, fq.toDecimal(), 0.001);
  }

  @Test
  void testLargeFraction() {
    FractionalQuantity fq = new FractionalQuantity(0, 99, 100, Unit.CUP);
    assertEquals(0.99, fq.toDecimal(), 0.001);
  }

  @Test
  void testToStringFractionTwoOverTwo() {
    // 2/2 is not the same as 1/1, so it should use singular abbreviation for fraction-only
    FractionalQuantity fq = new FractionalQuantity(0, 2, 2, Unit.CUP);
    assertEquals("2/2 cup", fq.toString());
  }

  @Test
  void testToStringWithPinchPlural() {
    FractionalQuantity fq = new FractionalQuantity(2, 0, 1, Unit.PINCH);
    assertEquals("2 pinches", fq.toString());
  }

  @Test
  void testToStringWithPinchSingular() {
    FractionalQuantity fq = new FractionalQuantity(1, 0, 1, Unit.PINCH);
    assertEquals("1 pinch", fq.toString());
  }

  @Test
  void testToDecimalWithOneOverOne() {
    FractionalQuantity fq = new FractionalQuantity(0, 1, 1, Unit.CUP);
    assertEquals(1.0, fq.toDecimal(), 0.001);
  }

  @Test
  void testConstructorAllowsWholeZeroWithPositiveNumerator() {
    FractionalQuantity fq = new FractionalQuantity(0, 5, 3, Unit.CUP);
    assertEquals(0, fq.getWhole());
    assertEquals(5, fq.getNumerator());
  }

  @Test
  void testConstructorAllowsNumeratorZeroWithPositiveWhole() {
    FractionalQuantity fq = new FractionalQuantity(5, 0, 3, Unit.CUP);
    assertEquals(5, fq.getWhole());
    assertEquals(0, fq.getNumerator());
  }
}
