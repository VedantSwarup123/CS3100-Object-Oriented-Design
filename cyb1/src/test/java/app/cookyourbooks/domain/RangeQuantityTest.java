package app.cookyourbooks.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RangeQuantityTest {

  @Test
  void testConstructorWithValidRange() {
    RangeQuantity rq = new RangeQuantity(2.0, 3.0, Unit.CUP);
    assertEquals(2.0, rq.getMin(), 0.001);
    assertEquals(3.0, rq.getMax(), 0.001);
    assertEquals(Unit.CUP, rq.getUnit());
  }

  @Test
  void testConstructorWithDecimalRange() {
    RangeQuantity rq = new RangeQuantity(1.5, 2.5, Unit.GRAM);
    assertEquals(1.5, rq.getMin(), 0.001);
    assertEquals(2.5, rq.getMax(), 0.001);
  }

  @Test
  void testConstructorWithSmallPositiveMin() {
    RangeQuantity rq = new RangeQuantity(0.001, 0.002, Unit.TEASPOON);
    assertEquals(0.001, rq.getMin(), 0.0001);
    assertEquals(0.002, rq.getMax(), 0.0001);
  }

  @Test
  void testConstructorRejectsZeroMin() {
    assertThrows(IllegalArgumentException.class, () -> new RangeQuantity(0.0, 3.0, Unit.CUP));
  }

  @Test
  void testConstructorRejectsNegativeMin() {
    assertThrows(IllegalArgumentException.class, () -> new RangeQuantity(-1.0, 3.0, Unit.CUP));
  }

  @Test
  void testConstructorRejectsMaxEqualToMin() {
    assertThrows(IllegalArgumentException.class, () -> new RangeQuantity(2.0, 2.0, Unit.CUP));
  }

  @Test
  void testConstructorRejectsMaxLessThanMin() {
    assertThrows(IllegalArgumentException.class, () -> new RangeQuantity(3.0, 2.0, Unit.CUP));
  }

  @Test
  void testToDecimalReturnsMidpoint() {
    RangeQuantity rq = new RangeQuantity(2.0, 4.0, Unit.CUP);
    assertEquals(3.0, rq.toDecimal(), 0.001);
  }

  @Test
  void testToDecimalWithDecimalRange() {
    RangeQuantity rq = new RangeQuantity(1.5, 2.5, Unit.LITER);
    assertEquals(2.0, rq.toDecimal(), 0.001);
  }

  @Test
  void testToDecimalWithOddMidpoint() {
    RangeQuantity rq = new RangeQuantity(1.0, 2.0, Unit.CUP);
    assertEquals(1.5, rq.toDecimal(), 0.001);
  }

  @Test
  void testToStringWholeNumbers() {
    RangeQuantity rq = new RangeQuantity(2.0, 3.0, Unit.CUP);
    assertEquals("2-3 cups", rq.toString());
  }

  @Test
  void testToStringDecimalNumbers() {
    RangeQuantity rq = new RangeQuantity(1.5, 2.5, Unit.CUP);
    assertEquals("1.5-2.5 cups", rq.toString());
  }

  @Test
  void testToStringRemovesTrailingZeros() {
    RangeQuantity rq = new RangeQuantity(2.100, 3.200, Unit.CUP);
    assertEquals("2.1-3.2 cups", rq.toString());
  }

  @Test
  void testToStringWithMetricUnit() {
    RangeQuantity rq = new RangeQuantity(100, 150, Unit.GRAM);
    assertEquals("100-150 g", rq.toString());
  }

  @Test
  void testToStringAlwaysUsesPlural() {
    RangeQuantity rq = new RangeQuantity(0.5, 1.5, Unit.CUP);
    assertEquals("0.5-1.5 cups", rq.toString());
  }

  @Test
  void testToStringWithTablespoon() {
    RangeQuantity rq = new RangeQuantity(1.0, 2.0, Unit.TABLESPOON);
    assertEquals("1-2 tbsp", rq.toString());
  }

  @Test
  void testGetUnitReturnsCorrectUnit() {
    RangeQuantity rq = new RangeQuantity(2.0, 3.0, Unit.KILOGRAM);
    assertEquals(Unit.KILOGRAM, rq.getUnit());
  }

  @Test
  void testDecimalPrecisionConstantIsThree() {
    assertEquals(3, RangeQuantity.DECIMAL_PRECISION);
  }

  @Test
  void testToStringWithPrecision() {
    RangeQuantity rq = new RangeQuantity(1.123, 2.456, Unit.GRAM);
    assertEquals("1.123-2.456 g", rq.toString());
  }

  @Test
  void testLargeRange() {
    RangeQuantity rq = new RangeQuantity(100.0, 200.0, Unit.GRAM);
    assertEquals(150.0, rq.toDecimal(), 0.001);
  }

  @Test
  void testToDecimalMidpointNotDifference() {
    // This test catches the bug where someone does (max-min)/2 instead of (min+max)/2
    RangeQuantity rq = new RangeQuantity(10.0, 20.0, Unit.CUP);
    assertEquals(15.0, rq.toDecimal(), 0.001);
  }

  @Test
  void testToDecimalMidpointAsymmetric() {
    // Asymmetric range to catch various midpoint bugs
    RangeQuantity rq = new RangeQuantity(3.0, 7.0, Unit.CUP);
    assertEquals(5.0, rq.toDecimal(), 0.001);
  }

  @Test
  void testToStringWithPinchAlwaysPlural() {
    RangeQuantity rq = new RangeQuantity(1.0, 2.0, Unit.PINCH);
    assertEquals("1-2 pinches", rq.toString());
  }

  @Test
  void testToStringRangeIncludesOne() {
    // Even when min is 1, ranges always use plural
    RangeQuantity rq = new RangeQuantity(1.0, 3.0, Unit.CUP);
    assertEquals("1-3 cups", rq.toString());
  }

  @Test
  void testConstructorRejectsNegativeMax() {
    assertThrows(IllegalArgumentException.class, () -> new RangeQuantity(1.0, -2.0, Unit.CUP));
  }

  @Test
  void testConstructorAcceptsMinimallyGreaterMax() {
    RangeQuantity rq = new RangeQuantity(1.0, 1.001, Unit.CUP);
    assertEquals(1.0, rq.getMin(), 0.0001);
    assertEquals(1.001, rq.getMax(), 0.0001);
  }
}
