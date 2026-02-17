package app.cookyourbooks.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link UserLibrary} implementation.
 *
 * <p>Order Independence: Methods like {@link UserLibrary#getCollections()} and {@link
 * UserLibrary#findRecipesByTitle(String)} have unspecified ordering.
 */
@DisplayName("UserLibrary")
class UserLibraryTest {

  @Nested
  @DisplayName("addCollection")
  class AddCollection {

    @Test
    @DisplayName("returns new library with collection added")
    void returnsNewLibraryWithCollectionAdded() {
      UserLibrary library = new UserLibraryImpl(List.of());
      Cookbook cookbook = CookbookImpl.builder().id("c1").title("My Cookbook").build();

      UserLibrary updated = library.addCollection(cookbook);

      assertTrue(library.getCollections().isEmpty(), "Original should be unchanged");
      assertEquals(1, updated.getCollections().size());
    }

    @Test
    @DisplayName("throws when adding collection with duplicate ID")
    void throwsWhenAddingDuplicateId() {
      Cookbook c1 = CookbookImpl.builder().id("same-id").title("First").build();
      Cookbook c2 = CookbookImpl.builder().id("same-id").title("Second").build();
      UserLibrary library = new UserLibraryImpl(List.of(c1));

      assertThrows(IllegalArgumentException.class, () -> library.addCollection(c2));
    }
  }

  @Nested
  @DisplayName("removeCollection")
  class RemoveCollection {

    @Test
    @DisplayName("returns new library without the collection")
    void returnsNewLibraryWithoutCollection() {
      Cookbook c1 = CookbookImpl.builder().id("c1").title("First").build();
      UserLibrary library = new UserLibraryImpl(List.of(c1));

      UserLibrary updated = library.removeCollection("c1");

      assertEquals(1, library.getCollections().size());
      assertTrue(updated.getCollections().isEmpty());
    }

    @Test
    @DisplayName("throws when collection not found")
    void throwsWhenCollectionNotFound() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertThrows(IllegalArgumentException.class, () -> library.removeCollection("nonexistent"));
    }
  }

  @Nested
  @DisplayName("findRecipesByTitle")
  class FindRecipesByTitle {

    @Test
    @DisplayName("finds recipes across multiple collections with case-insensitive match")
    void findsRecipesAcrossCollections() {
      Recipe r1 = new Recipe("r1", "Chocolate Cake", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "chocolate cake", null, List.of(), List.of(), List.of());
      Cookbook c1 = CookbookImpl.builder().title("C1").recipes(List.of(r1)).build();
      PersonalCollection c2 =
          PersonalCollectionImpl.builder().title("C2").recipes(List.of(r2)).build();
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2));

      List<Recipe> results = library.findRecipesByTitle("CHOCOLATE CAKE");

      assertEquals(2, results.size());
    }

    @Test
    @DisplayName("returns empty list when no recipes match")
    void returnsEmptyWhenNoMatch() {
      Cookbook c = CookbookImpl.builder().title("C1").build();
      UserLibrary library = new UserLibraryImpl(List.of(c));

      List<Recipe> results = library.findRecipesByTitle("Nonexistent");

      assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("returns empty list for empty library")
    void returnsEmptyForEmptyLibrary() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertTrue(library.findRecipesByTitle("Anything").isEmpty());
    }
  }

  @Nested
  @DisplayName("findCollectionByTitle")
  class FindCollectionByTitle {

    @Test
    @DisplayName("finds collection by title case-insensitively")
    void findsCollectionCaseInsensitive() {
      Cookbook c = CookbookImpl.builder().id("c1").title("My Cookbook").build();
      UserLibrary library = new UserLibraryImpl(List.of(c));

      assertTrue(library.findCollectionByTitle("my cookbook").isPresent());
      assertTrue(library.findCollectionByTitle("MY COOKBOOK").isPresent());
    }

    @Test
    @DisplayName("returns empty when no collection matches")
    void returnsEmptyWhenNoMatch() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertTrue(library.findCollectionByTitle("Nonexistent").isEmpty());
    }
  }

  @Nested
  @DisplayName("findAllCollectionsByTitle")
  class FindAllCollectionsByTitle {

    @Test
    @DisplayName("returns all matching collections")
    void returnsAllMatching() {
      Cookbook c1 = CookbookImpl.builder().id("c1").title("Recipes").build();
      PersonalCollection c2 = PersonalCollectionImpl.builder().id("c2").title("recipes").build();
      Cookbook c3 = CookbookImpl.builder().id("c3").title("Other").build();
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2, c3));

      List<RecipeCollection> results = library.findAllCollectionsByTitle("RECIPES");

      assertEquals(2, results.size());
      assertTrue(results.stream().anyMatch(c -> c.getId().equals("c1")));
      assertTrue(results.stream().anyMatch(c -> c.getId().equals("c2")));
    }

    @Test
    @DisplayName("returns empty list when no match")
    void returnsEmptyWhenNoMatch() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertTrue(library.findAllCollectionsByTitle("Anything").isEmpty());
    }
  }

  @Nested
  @DisplayName("findRecipeById")
  class FindRecipeById {

    @Test
    @DisplayName("finds recipe across collections")
    void findsRecipeAcrossCollections() {
      Recipe r1 = new Recipe("r1", "Cake", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Pie", null, List.of(), List.of(), List.of());
      Cookbook c1 = CookbookImpl.builder().title("C1").recipes(List.of(r1)).build();
      WebCollection c2 =
          WebCollectionImpl.builder()
              .title("C2")
              .sourceUrl(URI.create("https://example.com"))
              .recipes(List.of(r2))
              .build();
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2));

      assertTrue(library.findRecipeById("r1").isPresent());
      assertEquals("Cake", library.findRecipeById("r1").get().getTitle());
      assertTrue(library.findRecipeById("r2").isPresent());
      assertEquals("Pie", library.findRecipeById("r2").get().getTitle());
    }

    @Test
    @DisplayName("returns empty when recipe not found")
    void returnsEmptyWhenNotFound() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertTrue(library.findRecipeById("nonexistent").isEmpty());
    }
  }

  @Nested
  @DisplayName("findCollectionById")
  class FindCollectionById {

    @Test
    @DisplayName("finds collection by ID")
    void findsCollectionById() {
      Cookbook c = CookbookImpl.builder().id("c1").title("Cookbook").build();
      UserLibrary library = new UserLibraryImpl(List.of(c));

      assertTrue(library.findCollectionById("c1").isPresent());
    }

    @Test
    @DisplayName("returns empty when not found")
    void returnsEmptyWhenNotFound() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertTrue(library.findCollectionById("nonexistent").isEmpty());
    }
  }
}
