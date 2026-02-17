package app.cookyourbooks.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VagueIngredientTest {

  @Test
  void testConstructorWithAllParameters() {
    VagueIngredient vi = new VagueIngredient("salt", "to taste", "finely ground", "use sea salt");
    assertEquals("salt", vi.getName());
    assertEquals("to taste", vi.getDescription());
    assertEquals("finely ground", vi.getPreparation());
    assertEquals("use sea salt", vi.getNotes());
  }

  @Test
  void testConstructorWithNullDescription() {
    VagueIngredient vi = new VagueIngredient("water", null, null, null);
    assertEquals("water", vi.getName());
    assertNull(vi.getDescription());
    assertNull(vi.getPreparation());
    assertNull(vi.getNotes());
  }

  @Test
  void testConstructorRejectsBlankName() {
    assertThrows(IllegalArgumentException.class, () -> new VagueIngredient("", null, null, null));
  }

  @Test
  void testConstructorRejectsWhitespaceOnlyName() {
    assertThrows(
        IllegalArgumentException.class, () -> new VagueIngredient("   ", null, null, null));
  }

  @Test
  void testConstructorTrimsName() {
    VagueIngredient vi = new VagueIngredient("  salt  ", null, null, null);
    assertEquals("salt", vi.getName());
  }

  @Test
  void testConstructorTrimsDescription() {
    VagueIngredient vi = new VagueIngredient("salt", "  to taste  ", null, null);
    assertEquals("to taste", vi.getDescription());
  }

  @Test
  void testConstructorTrimsPreparation() {
    VagueIngredient vi = new VagueIngredient("salt", null, "  ground  ", null);
    assertEquals("ground", vi.getPreparation());
  }

  @Test
  void testConstructorTrimsNotes() {
    VagueIngredient vi = new VagueIngredient("salt", null, null, "  notes  ");
    assertEquals("notes", vi.getNotes());
  }

  @Test
  void testToStringNameOnly() {
    VagueIngredient vi = new VagueIngredient("water", null, null, null);
    assertEquals("water", vi.toString());
  }

  @Test
  void testToStringWithDescription() {
    VagueIngredient vi = new VagueIngredient("salt", "to taste", null, null);
    assertEquals("salt (to taste)", vi.toString());
  }

  @Test
  void testToStringWithPreparation() {
    VagueIngredient vi = new VagueIngredient("tomatoes", null, "diced", null);
    assertEquals("tomatoes, diced", vi.toString());
  }

  @Test
  void testToStringWithDescriptionAndPreparation() {
    VagueIngredient vi = new VagueIngredient("pepper", "freshly ground", "coarsely chopped", null);
    assertEquals("pepper (freshly ground), coarsely chopped", vi.toString());
  }

  @Test
  void testToStringWithEmptyDescription() {
    VagueIngredient vi = new VagueIngredient("salt", "", null, null);
    assertEquals("salt", vi.toString());
  }

  @Test
  void testToStringWithEmptyPreparation() {
    VagueIngredient vi = new VagueIngredient("salt", "to taste", "", null);
    assertEquals("salt (to taste)", vi.toString());
  }

  @Test
  void testToStringWithEmptyDescriptionAndPreparation() {
    VagueIngredient vi = new VagueIngredient("salt", "", "", null);
    assertEquals("salt", vi.toString());
  }

  @Test
  void testGetDescriptionReturnsCorrectValue() {
    VagueIngredient vi = new VagueIngredient("salt", "to taste", null, null);
    assertEquals("to taste", vi.getDescription());
  }

  @Test
  void testGetDescriptionReturnsNullWhenNotSet() {
    VagueIngredient vi = new VagueIngredient("water", null, null, null);
    assertNull(vi.getDescription());
  }

  @Test
  void testToStringComplexExample() {
    VagueIngredient vi = new VagueIngredient("herbs", "fresh", "minced", null);
    assertEquals("herbs (fresh), minced", vi.toString());
  }

  @Test
  void testToStringWithWhitespaceOnlyDescription() {
    VagueIngredient vi = new VagueIngredient("salt", "   ", null, null);
    // Whitespace-only description should be trimmed to empty, not included
    assertEquals("salt", vi.toString());
  }

  @Test
  void testToStringWithWhitespaceOnlyPreparation() {
    VagueIngredient vi = new VagueIngredient("salt", "to taste", "   ", null);
    // Whitespace-only preparation should be trimmed to empty
    assertEquals("salt (to taste)", vi.toString());
  }

  @Test
  void testToStringWithWhitespaceOnlyBoth() {
    VagueIngredient vi = new VagueIngredient("water", "   ", "   ", null);
    assertEquals("water", vi.toString());
  }

  @Test
  void testConstructorRejectsTabOnlyName() {
    assertThrows(
        IllegalArgumentException.class, () -> new VagueIngredient("\t\n", null, null, null));
  }

  @Test
  void testToStringParenthesesPlacement() {
    // Ensure parentheses are around description, not after comma
    VagueIngredient vi = new VagueIngredient("pepper", "black", "ground", null);
    String result = vi.toString();
    // Should be "pepper (black), ground" not "pepper, (black) ground" or other variants
    assertEquals("pepper (black), ground", result);
  }

  @Test
  void testToStringCommaPlacement() {
    // Ensure comma is before preparation, not after
    VagueIngredient vi = new VagueIngredient("onion", null, "diced", null);
    assertEquals("onion, diced", vi.toString());
  }

  @Test
  void testToStringDoesNotIncludeNotes() {
    VagueIngredient vi = new VagueIngredient("salt", "to taste", "finely ground", "use sea salt");
    String result = vi.toString();
    // notes should be stored but NOT appear in toString output
    assertEquals("use sea salt", vi.getNotes());
    assertEquals("salt (to taste), finely ground", result);
  }
}
