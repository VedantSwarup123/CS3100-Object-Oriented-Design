package app.cookyourbooks.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MeasuredIngredientTest {

  @Test
  void testConstructorWithAllParameters() {
    Quantity quantity = new ExactQuantity(2.5, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, "sifted", "use bread flour");
    assertEquals("flour", mi.getName());
    assertEquals(quantity, mi.getQuantity());
    assertEquals("sifted", mi.getPreparation());
    assertEquals("use bread flour", mi.getNotes());
  }

  @Test
  void testConstructorWithNullPreparation() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("sugar", quantity, null, null);
    assertEquals("sugar", mi.getName());
    assertNull(mi.getPreparation());
    assertNull(mi.getNotes());
  }

  @Test
  void testConstructorRejectsBlankName() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    assertThrows(
        IllegalArgumentException.class, () -> new MeasuredIngredient("", quantity, null, null));
  }

  @Test
  void testConstructorRejectsWhitespaceOnlyName() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    assertThrows(
        IllegalArgumentException.class, () -> new MeasuredIngredient("   ", quantity, null, null));
  }

  @Test
  void testConstructorTrimsName() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("  flour  ", quantity, null, null);
    assertEquals("flour", mi.getName());
  }

  @Test
  void testConstructorTrimsPreparation() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, "  sifted  ", null);
    assertEquals("sifted", mi.getPreparation());
  }

  @Test
  void testConstructorTrimsNotes() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, null, "  notes  ");
    assertEquals("notes", mi.getNotes());
  }

  @Test
  void testToStringWithPreparation() {
    Quantity quantity = new ExactQuantity(2.5, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, "sifted", null);
    assertEquals("2.5 cups flour, sifted", mi.toString());
  }

  @Test
  void testToStringWithoutPreparation() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("sugar", quantity, null, null);
    assertEquals("1 cup sugar", mi.toString());
  }

  @Test
  void testToStringWithEmptyPreparation() {
    Quantity quantity = new ExactQuantity(2.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, "", null);
    assertEquals("2 cups flour", mi.toString());
  }

  @Test
  void testToStringWithFractionalQuantity() {
    Quantity quantity = new FractionalQuantity(1, 1, 2, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, null, null);
    assertEquals("1 1/2 cups flour", mi.toString());
  }

  @Test
  void testToStringWithRangeQuantity() {
    Quantity quantity = new RangeQuantity(2.0, 3.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, null, null);
    assertEquals("2-3 cups flour", mi.toString());
  }

  @Test
  void testToStringWithMetricUnit() {
    Quantity quantity = new ExactQuantity(100, Unit.GRAM);
    MeasuredIngredient mi = new MeasuredIngredient("butter", quantity, "melted", null);
    assertEquals("100 g butter, melted", mi.toString());
  }

  @Test
  void testToStringWithWholeUnit() {
    Quantity quantity = new ExactQuantity(3.0, Unit.WHOLE);
    MeasuredIngredient mi = new MeasuredIngredient("eggs", quantity, "room temperature", null);
    assertEquals("3 whole eggs, room temperature", mi.toString());
  }

  @Test
  void testGetQuantityReturnsCorrectQuantity() {
    Quantity quantity = new ExactQuantity(2.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, null, null);
    assertEquals(quantity, mi.getQuantity());
  }

  @Test
  void testToStringWithSingularQuantity() {
    Quantity quantity = new ExactQuantity(1.0, Unit.GRAM);
    MeasuredIngredient mi = new MeasuredIngredient("salt", quantity, null, null);
    assertEquals("1 g salt", mi.toString());
  }

  @Test
  void testToStringWithWhitespaceOnlyPreparation() {
    Quantity quantity = new ExactQuantity(2.0, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, "   ", null);
    // Whitespace-only preparation should be trimmed to empty, so not included in output
    assertEquals("2 cups flour", mi.toString());
  }

  @Test
  void testConstructorRejectsTabOnlyName() {
    Quantity quantity = new ExactQuantity(1.0, Unit.CUP);
    assertThrows(
        IllegalArgumentException.class, () -> new MeasuredIngredient("\t", quantity, null, null));
  }

  @Test
  void testToStringNoExtraCommaWithNullPreparation() {
    Quantity quantity = new ExactQuantity(1.5, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("flour", quantity, null, "some notes");
    // Notes should not appear in toString, only preparation
    assertEquals("1.5 cups flour", mi.toString());
  }

  @Test
  void testToStringWithSingularFractionalQuantity() {
    Quantity quantity = new FractionalQuantity(1, 0, 1, Unit.CUP);
    MeasuredIngredient mi = new MeasuredIngredient("sugar", quantity, null, null);
    assertEquals("1 cup sugar", mi.toString());
  }
}
