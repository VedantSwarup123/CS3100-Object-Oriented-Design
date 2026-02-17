package app.cookyourbooks.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for recipe collection implementations.
 *
 * <p>Write tests against the interfaces ({@link Cookbook}, {@link PersonalCollection}, {@link
 * WebCollection}), not your implementation classes directly.
 */
@DisplayName("RecipeCollection")
class RecipeCollectionTest {

  @Nested
  @DisplayName("Cookbook")
  class CookbookTests {

    @Test
    @DisplayName("getSourceType returns PUBLISHED_BOOK")
    void getSourceTypeReturnsPublishedBook() {
      Cookbook cookbook = CookbookImpl.builder().title("Test").build();

      assertEquals(SourceType.PUBLISHED_BOOK, cookbook.getSourceType());
    }

    @Test
    @DisplayName("getRecipes returns unmodifiable list")
    void getRecipesReturnsUnmodifiableList() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder().title("Test").recipes(List.of(recipe)).build();

      List<Recipe> recipes = cookbook.getRecipes();

      assertThrows(
          UnsupportedOperationException.class,
          () -> recipes.add(new Recipe("r2", "Pie", null, List.of(), List.of(), List.of())));
      assertEquals(1, cookbook.getRecipes().size());
    }

    @Test
    @DisplayName("findRecipeById returns the correct recipe from multiple")
    void findRecipeByIdReturnsCorrectRecipe() {
      Recipe r1 = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Pie", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Bread", null, List.of(), List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder().title("Test").recipes(List.of(r1, r2, r3)).build();

      assertEquals(r1, cookbook.findRecipeById("r1").get());
      assertEquals(r2, cookbook.findRecipeById("r2").get());
      assertEquals(r3, cookbook.findRecipeById("r3").get());
      assertTrue(cookbook.findRecipeById("r4").isEmpty());
    }

    @Test
    @DisplayName("removeRecipe throws when recipe not found")
    void removeRecipeThrowsWhenNotFound() {
      Cookbook cookbook = CookbookImpl.builder().title("Test").build();

      assertThrows(IllegalArgumentException.class, () -> cookbook.removeRecipe("nonexistent"));
    }

    @Test
    @DisplayName("removeRecipe throws for non-existent ID in non-empty cookbook")
    void removeRecipeThrowsForNonExistentInNonEmpty() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder().title("Test").recipes(List.of(recipe)).build();

      assertThrows(IllegalArgumentException.class, () -> cookbook.removeRecipe("r99"));
    }

    @Nested
    @DisplayName("addRecipe")
    class AddRecipe {

      @Test
      @DisplayName("returns new cookbook with recipe added")
      void returnsNewCookbookWithRecipeAdded() {
        Cookbook original = CookbookImpl.builder().title("Test Cookbook").build();
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());

        Cookbook updated = original.addRecipe(recipe);

        assertTrue(original.getRecipes().isEmpty(), "Original should be unchanged");
        assertEquals(1, updated.getRecipes().size());
        assertEquals("Pancakes", updated.getRecipes().get(0).getTitle());
      }

      @Test
      @DisplayName("throws when adding recipe with duplicate ID")
      void throwsWhenAddingDuplicateId() {
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Cookbook cookbook =
            CookbookImpl.builder().title("Test Cookbook").recipes(List.of(recipe)).build();

        Recipe duplicate =
            new Recipe("r1", "Different Recipe", null, List.of(), List.of(), List.of());

        assertThrows(IllegalArgumentException.class, () -> cookbook.addRecipe(duplicate));
      }
    }
  }

  @Nested
  @DisplayName("PersonalCollection")
  class PersonalCollectionTests {

    @Test
    @DisplayName("builder creates collection with required fields")
    void builderCreatesWithRequiredFields() {
      PersonalCollection pc = PersonalCollectionImpl.builder().title("My Recipes").build();

      assertEquals("My Recipes", pc.getTitle());
      assertEquals(SourceType.PERSONAL, pc.getSourceType());
      assertTrue(pc.getRecipes().isEmpty());
      assertTrue(pc.getDescription().isEmpty());
      assertTrue(pc.getNotes().isEmpty());
    }

    @Test
    @DisplayName("builder creates collection with all fields")
    void builderCreatesWithAllFields() {
      PersonalCollection pc =
          PersonalCollectionImpl.builder()
              .id("pc-1")
              .title("Family Recipes")
              .description("Grandma's collection")
              .notes("Handle with care")
              .build();

      assertEquals("pc-1", pc.getId());
      assertEquals("Family Recipes", pc.getTitle());
      assertEquals("Grandma's collection", pc.getDescription().orElse(null));
      assertEquals("Handle with care", pc.getNotes().orElse(null));
    }

    @Test
    @DisplayName("blank description returns Optional.empty")
    void blankDescriptionReturnsEmpty() {
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").description("  ").build();

      assertTrue(pc.getDescription().isEmpty());
    }

    @Test
    @DisplayName("blank notes returns Optional.empty")
    void blankNotesReturnsEmpty() {
      PersonalCollection pc = PersonalCollectionImpl.builder().title("Test").notes("").build();

      assertTrue(pc.getNotes().isEmpty());
    }

    @Test
    @DisplayName("builder throws when title not set")
    void builderThrowsWhenTitleNotSet() {
      assertThrows(IllegalStateException.class, () -> PersonalCollectionImpl.builder().build());
    }

    @Test
    @DisplayName("builder throws when title is blank")
    void builderThrowsWhenTitleBlank() {
      assertThrows(
          IllegalArgumentException.class, () -> PersonalCollectionImpl.builder().title("  "));
    }

    @Test
    @DisplayName("builder throws on duplicate recipe IDs")
    void builderThrowsOnDuplicateRecipeIds() {
      Recipe r1 = new Recipe("same-id", "Recipe 1", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("same-id", "Recipe 2", null, List.of(), List.of(), List.of());

      assertThrows(
          IllegalArgumentException.class,
          () -> PersonalCollectionImpl.builder().title("Test").recipes(List.of(r1, r2)));
    }

    @Test
    @DisplayName("addRecipe returns new collection preserving immutability")
    void addRecipeReturnsNewCollection() {
      PersonalCollection original = PersonalCollectionImpl.builder().title("Test").build();
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());

      PersonalCollection updated = original.addRecipe(recipe);

      assertTrue(original.getRecipes().isEmpty());
      assertEquals(1, updated.getRecipes().size());
    }

    @Test
    @DisplayName("addRecipe throws on duplicate ID")
    void addRecipeThrowsOnDuplicate() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").recipes(List.of(recipe)).build();

      assertThrows(IllegalArgumentException.class, () -> pc.addRecipe(recipe));
    }

    @Test
    @DisplayName("removeRecipe returns new collection without the recipe")
    void removeRecipeReturnsNewCollection() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").recipes(List.of(recipe)).build();

      PersonalCollection updated = pc.removeRecipe("r1");

      assertEquals(1, pc.getRecipes().size());
      assertTrue(updated.getRecipes().isEmpty());
    }

    @Test
    @DisplayName("removeRecipe throws when recipe not found")
    void removeRecipeThrowsWhenNotFound() {
      PersonalCollection pc = PersonalCollectionImpl.builder().title("Test").build();

      assertThrows(IllegalArgumentException.class, () -> pc.removeRecipe("nonexistent"));
    }

    @Test
    @DisplayName("findRecipeById returns the correct recipe from multiple")
    void findRecipeByIdReturnsCorrectRecipe() {
      Recipe r1 = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Pie", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Bread", null, List.of(), List.of(), List.of());
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").recipes(List.of(r1, r2, r3)).build();

      assertEquals(r1, pc.findRecipeById("r1").get());
      assertEquals(r2, pc.findRecipeById("r2").get());
      assertEquals(r3, pc.findRecipeById("r3").get());
      assertTrue(pc.findRecipeById("r4").isEmpty());
    }

    @Test
    @DisplayName("containsRecipe returns correct result")
    void containsRecipeWorks() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").recipes(List.of(recipe)).build();

      assertTrue(pc.containsRecipe("r1"));
      assertFalse(pc.containsRecipe("r2"));
    }

    @Test
    @DisplayName("equals and hashCode work correctly")
    void equalsAndHashCode() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      PersonalCollection pc1 =
          PersonalCollectionImpl.builder()
              .id("id-1")
              .title("Test")
              .description("desc")
              .recipes(List.of(recipe))
              .build();
      PersonalCollection pc2 =
          PersonalCollectionImpl.builder()
              .id("id-1")
              .title("Test")
              .description("desc")
              .recipes(List.of(recipe))
              .build();

      assertEquals(pc1, pc2);
      assertEquals(pc1.hashCode(), pc2.hashCode());
    }

    @Test
    @DisplayName("auto-generates ID when not set")
    void autoGeneratesId() {
      PersonalCollection pc = PersonalCollectionImpl.builder().title("Test").build();

      assertFalse(pc.getId().isEmpty());
    }

    @Test
    @DisplayName("getRecipes returns unmodifiable list")
    void getRecipesReturnsUnmodifiableList() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").recipes(List.of(recipe)).build();

      List<Recipe> recipes = pc.getRecipes();

      assertThrows(
          UnsupportedOperationException.class,
          () -> recipes.add(new Recipe("r2", "Pie", null, List.of(), List.of(), List.of())));
      assertEquals(1, pc.getRecipes().size());
    }

    @Test
    @DisplayName("removeRecipe throws for non-existent ID in non-empty collection")
    void removeRecipeThrowsForNonExistentInNonEmpty() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      PersonalCollection pc =
          PersonalCollectionImpl.builder().title("Test").recipes(List.of(recipe)).build();

      assertThrows(IllegalArgumentException.class, () -> pc.removeRecipe("r99"));
    }
  }

  @Nested
  @DisplayName("WebCollection")
  class WebCollectionTests {

    private static final URI TEST_URL = URI.create("https://example.com/recipes");

    @Test
    @DisplayName("builder creates collection with required fields")
    void builderCreatesWithRequiredFields() {
      WebCollection wc =
          WebCollectionImpl.builder().title("Web Recipes").sourceUrl(TEST_URL).build();

      assertEquals("Web Recipes", wc.getTitle());
      assertEquals(SourceType.WEBSITE, wc.getSourceType());
      assertEquals(TEST_URL, wc.getSourceUrl());
      assertTrue(wc.getRecipes().isEmpty());
      assertTrue(wc.getDateAccessed().isEmpty());
      assertTrue(wc.getSiteName().isEmpty());
    }

    @Test
    @DisplayName("builder creates collection with all fields")
    void builderCreatesWithAllFields() {
      LocalDate date = LocalDate.of(2024, 1, 15);
      WebCollection wc =
          WebCollectionImpl.builder()
              .id("wc-1")
              .title("Food Blog")
              .sourceUrl(TEST_URL)
              .dateAccessed(date)
              .siteName("Example Kitchen")
              .build();

      assertEquals("wc-1", wc.getId());
      assertEquals(date, wc.getDateAccessed().orElse(null));
      assertEquals("Example Kitchen", wc.getSiteName().orElse(null));
    }

    @Test
    @DisplayName("blank siteName returns Optional.empty")
    void blankSiteNameReturnsEmpty() {
      WebCollection wc =
          WebCollectionImpl.builder().title("Test").sourceUrl(TEST_URL).siteName("  ").build();

      assertTrue(wc.getSiteName().isEmpty());
    }

    @Test
    @DisplayName("builder throws when title not set")
    void builderThrowsWhenTitleNotSet() {
      assertThrows(
          IllegalStateException.class,
          () -> WebCollectionImpl.builder().sourceUrl(TEST_URL).build());
    }

    @Test
    @DisplayName("builder throws when sourceUrl not set")
    void builderThrowsWhenSourceUrlNotSet() {
      assertThrows(
          IllegalStateException.class, () -> WebCollectionImpl.builder().title("Test").build());
    }

    @Test
    @DisplayName("builder throws when title is blank")
    void builderThrowsWhenTitleBlank() {
      assertThrows(IllegalArgumentException.class, () -> WebCollectionImpl.builder().title("  "));
    }

    @Test
    @DisplayName("builder throws on duplicate recipe IDs")
    void builderThrowsOnDuplicateRecipeIds() {
      Recipe r1 = new Recipe("same-id", "Recipe 1", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("same-id", "Recipe 2", null, List.of(), List.of(), List.of());

      assertThrows(
          IllegalArgumentException.class,
          () ->
              WebCollectionImpl.builder()
                  .title("Test")
                  .sourceUrl(TEST_URL)
                  .recipes(List.of(r1, r2)));
    }

    @Test
    @DisplayName("addRecipe returns new collection preserving immutability")
    void addRecipeReturnsNewCollection() {
      WebCollection original =
          WebCollectionImpl.builder().title("Test").sourceUrl(TEST_URL).build();
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());

      WebCollection updated = original.addRecipe(recipe);

      assertTrue(original.getRecipes().isEmpty());
      assertEquals(1, updated.getRecipes().size());
    }

    @Test
    @DisplayName("addRecipe throws on duplicate ID")
    void addRecipeThrowsOnDuplicate() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      WebCollection wc =
          WebCollectionImpl.builder()
              .title("Test")
              .sourceUrl(TEST_URL)
              .recipes(List.of(recipe))
              .build();

      assertThrows(IllegalArgumentException.class, () -> wc.addRecipe(recipe));
    }

    @Test
    @DisplayName("removeRecipe returns new collection without the recipe")
    void removeRecipeReturnsNewCollection() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      WebCollection wc =
          WebCollectionImpl.builder()
              .title("Test")
              .sourceUrl(TEST_URL)
              .recipes(List.of(recipe))
              .build();

      WebCollection updated = wc.removeRecipe("r1");

      assertEquals(1, wc.getRecipes().size());
      assertTrue(updated.getRecipes().isEmpty());
    }

    @Test
    @DisplayName("removeRecipe throws when recipe not found")
    void removeRecipeThrowsWhenNotFound() {
      WebCollection wc = WebCollectionImpl.builder().title("Test").sourceUrl(TEST_URL).build();

      assertThrows(IllegalArgumentException.class, () -> wc.removeRecipe("nonexistent"));
    }

    @Test
    @DisplayName("removeRecipe throws for non-existent ID in non-empty collection")
    void removeRecipeThrowsForNonExistentInNonEmpty() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      WebCollection wc =
          WebCollectionImpl.builder()
              .title("Test")
              .sourceUrl(TEST_URL)
              .recipes(List.of(recipe))
              .build();

      assertThrows(IllegalArgumentException.class, () -> wc.removeRecipe("r99"));
    }

    @Test
    @DisplayName("findRecipeById returns the correct recipe from multiple")
    void findRecipeByIdReturnsCorrectRecipe() {
      Recipe r1 = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Pie", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Bread", null, List.of(), List.of(), List.of());
      WebCollection wc =
          WebCollectionImpl.builder()
              .title("Test")
              .sourceUrl(TEST_URL)
              .recipes(List.of(r1, r2, r3))
              .build();

      assertEquals(r1, wc.findRecipeById("r1").get());
      assertEquals(r2, wc.findRecipeById("r2").get());
      assertEquals(r3, wc.findRecipeById("r3").get());
      assertTrue(wc.findRecipeById("r4").isEmpty());
    }

    @Test
    @DisplayName("containsRecipe returns correct result")
    void containsRecipeWorks() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      WebCollection wc =
          WebCollectionImpl.builder()
              .title("Test")
              .sourceUrl(TEST_URL)
              .recipes(List.of(recipe))
              .build();

      assertTrue(wc.containsRecipe("r1"));
      assertFalse(wc.containsRecipe("r2"));
    }

    @Test
    @DisplayName("getRecipes returns unmodifiable list")
    void getRecipesReturnsUnmodifiableList() {
      Recipe recipe = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      WebCollection wc =
          WebCollectionImpl.builder()
              .title("Test")
              .sourceUrl(TEST_URL)
              .recipes(List.of(recipe))
              .build();

      List<Recipe> recipes = wc.getRecipes();

      assertThrows(
          UnsupportedOperationException.class,
          () -> recipes.add(new Recipe("r2", "Pie", null, List.of(), List.of(), List.of())));
      assertEquals(1, wc.getRecipes().size());
    }

    @Test
    @DisplayName("equals and hashCode work correctly")
    void equalsAndHashCode() {
      WebCollection wc1 =
          WebCollectionImpl.builder()
              .id("id-1")
              .title("Test")
              .sourceUrl(TEST_URL)
              .siteName("Site")
              .build();
      WebCollection wc2 =
          WebCollectionImpl.builder()
              .id("id-1")
              .title("Test")
              .sourceUrl(TEST_URL)
              .siteName("Site")
              .build();

      assertEquals(wc1, wc2);
      assertEquals(wc1.hashCode(), wc2.hashCode());
    }

    @Test
    @DisplayName("auto-generates ID when not set")
    void autoGeneratesId() {
      WebCollection wc = WebCollectionImpl.builder().title("Test").sourceUrl(TEST_URL).build();

      assertFalse(wc.getId().isEmpty());
    }
  }
}
