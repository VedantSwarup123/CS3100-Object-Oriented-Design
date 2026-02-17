package app.cookyourbooks.adapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import app.cookyourbooks.model.Cookbook;
import app.cookyourbooks.model.CookbookImpl;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Instruction;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.PersonalCollection;
import app.cookyourbooks.model.PersonalCollectionImpl;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.model.Unit;
import app.cookyourbooks.model.WebCollection;
import app.cookyourbooks.model.WebCollectionImpl;
import app.cookyourbooks.repository.RecipeCollectionRepository;
import app.cookyourbooks.repository.RepositoryException;

/**
 * Tests for the {@link JsonRecipeCollectionRepository} implementation.
 *
 * <p>Order Independence: Methods like {@link RecipeCollectionRepository#findAll()} have unspecified
 * ordering.
 */
@DisplayName("JsonRecipeCollectionRepository")
class JsonRecipeCollectionRepositoryTest {

  @TempDir Path tempDir;

  private RecipeCollectionRepository repository;

  @BeforeEach
  void setUp() {
    if (tempDir == null) {
      throw new IllegalStateException("tempDir is null, should have been injected by JUnit");
    }
    repository = new JsonRecipeCollectionRepository(tempDir);
  }

  @Nested
  @DisplayName("Cookbook round-trip")
  class CookbookRoundTrip {

    @Test
    @DisplayName("preserves cookbook type and metadata after round-trip")
    void preservesCookbookTypeAndMetadata() {
      Cookbook cookbook =
          CookbookImpl.builder()
              .id("cookbook-1")
              .title("The Joy of Cooking")
              .author("Irma Rombauer")
              .isbn("978-1501169717")
              .publicationYear(1931)
              .build();

      repository.save(cookbook);
      Optional<RecipeCollection> loaded = repository.findById("cookbook-1");

      assertTrue(loaded.isPresent());
      assertTrue(loaded.get() instanceof Cookbook, "Should preserve Cookbook type");
      Cookbook loadedCookbook = (Cookbook) loaded.get();
      assertEquals("Irma Rombauer", loadedCookbook.getAuthor().orElse(null));
      assertEquals("978-1501169717", loadedCookbook.getIsbn().orElse(null));
      assertEquals(1931, loadedCookbook.getPublicationYear().orElse(-1));
    }
  }

  @Nested
  @DisplayName("PersonalCollection round-trip")
  class PersonalCollectionRoundTrip {

    @Test
    @DisplayName("preserves personal collection type and metadata")
    void preservesPersonalCollectionTypeAndMetadata() {
      PersonalCollection pc =
          PersonalCollectionImpl.builder()
              .id("pc-1")
              .title("Family Recipes")
              .description("Grandma's collection")
              .notes("Handle with care")
              .build();

      repository.save(pc);
      Optional<RecipeCollection> loaded = repository.findById("pc-1");

      assertTrue(loaded.isPresent());
      assertTrue(loaded.get() instanceof PersonalCollection);
      PersonalCollection loadedPc = (PersonalCollection) loaded.get();
      assertEquals("Family Recipes", loadedPc.getTitle());
      assertEquals("Grandma's collection", loadedPc.getDescription().orElse(null));
      assertEquals("Handle with care", loadedPc.getNotes().orElse(null));
    }
  }

  @Nested
  @DisplayName("WebCollection round-trip")
  class WebCollectionRoundTrip {

    @Test
    @DisplayName("preserves web collection type and metadata")
    void preservesWebCollectionTypeAndMetadata() {
      LocalDate date = LocalDate.of(2024, 6, 15);
      WebCollection wc =
          WebCollectionImpl.builder()
              .id("wc-1")
              .title("Food Blog")
              .sourceUrl(URI.create("https://example.com/recipes"))
              .dateAccessed(date)
              .siteName("Example Kitchen")
              .build();

      repository.save(wc);
      Optional<RecipeCollection> loaded = repository.findById("wc-1");

      assertTrue(loaded.isPresent());
      assertTrue(loaded.get() instanceof WebCollection);
      WebCollection loadedWc = (WebCollection) loaded.get();
      assertEquals(URI.create("https://example.com/recipes"), loadedWc.getSourceUrl());
      assertEquals(date, loadedWc.getDateAccessed().orElse(null));
      assertEquals("Example Kitchen", loadedWc.getSiteName().orElse(null));
    }
  }

  @Nested
  @DisplayName("Collections with nested recipes")
  class NestedRecipes {

    @Test
    @DisplayName("preserves recipes within collection after round-trip")
    void preservesRecipesWithinCollection() {
      Recipe recipe =
          new Recipe(
              "r1",
              "Chocolate Cake",
              new ExactQuantity(8, Unit.WHOLE),
              List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
              List.of(new Instruction(1, "Mix well", List.of())),
              List.of());

      Cookbook cookbook =
          CookbookImpl.builder().id("cb-1").title("Baking Book").recipes(List.of(recipe)).build();

      repository.save(cookbook);
      Optional<RecipeCollection> loaded = repository.findById("cb-1");

      assertTrue(loaded.isPresent());
      assertEquals(1, loaded.get().getRecipes().size());
      assertEquals(recipe, loaded.get().getRecipes().get(0));
    }

    @Test
    @DisplayName("preserves recipe order after round-trip")
    void preservesRecipeOrder() {
      Recipe r1 = new Recipe("r1", "Alpha", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Beta", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Gamma", null, List.of(), List.of(), List.of());

      Cookbook cookbook =
          CookbookImpl.builder()
              .id("cb-order")
              .title("Order Test")
              .recipes(List.of(r1, r2, r3))
              .build();

      repository.save(cookbook);
      RecipeCollection loaded = repository.findById("cb-order").get();

      assertEquals(3, loaded.getRecipes().size());
      assertEquals("r1", loaded.getRecipes().get(0).getId());
      assertEquals("r2", loaded.getRecipes().get(1).getId());
      assertEquals("r3", loaded.getRecipes().get(2).getId());
    }

    @Test
    @DisplayName("preserves recipe order for personal collection after round-trip")
    void preservesRecipeOrderForPersonalCollection() {
      Recipe r1 = new Recipe("r1", "Alpha", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Beta", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Gamma", null, List.of(), List.of(), List.of());

      PersonalCollection pc =
          PersonalCollectionImpl.builder()
              .id("pc-order")
              .title("Order Test")
              .recipes(List.of(r1, r2, r3))
              .build();

      repository.save(pc);
      RecipeCollection loaded = repository.findById("pc-order").get();

      assertEquals(3, loaded.getRecipes().size());
      assertEquals("r1", loaded.getRecipes().get(0).getId());
      assertEquals("r2", loaded.getRecipes().get(1).getId());
      assertEquals("r3", loaded.getRecipes().get(2).getId());
    }

    @Test
    @DisplayName("preserves recipe order for web collection after round-trip")
    void preservesRecipeOrderForWebCollection() {
      Recipe r1 = new Recipe("r1", "Alpha", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Beta", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Gamma", null, List.of(), List.of(), List.of());

      WebCollection wc =
          WebCollectionImpl.builder()
              .id("wc-order")
              .title("Order Test")
              .sourceUrl(URI.create("https://example.com"))
              .recipes(List.of(r1, r2, r3))
              .build();

      repository.save(wc);
      RecipeCollection loaded = repository.findById("wc-order").get();

      assertEquals(3, loaded.getRecipes().size());
      assertEquals("r1", loaded.getRecipes().get(0).getId());
      assertEquals("r2", loaded.getRecipes().get(1).getId());
      assertEquals("r3", loaded.getRecipes().get(2).getId());
    }
  }

  @Nested
  @DisplayName("findAll preserves types")
  class FindAllPreservesTypes {

    @Test
    @DisplayName("returns all collections with correct concrete types")
    void returnsAllCollectionsWithCorrectTypes() {
      Cookbook cookbook = CookbookImpl.builder().id("c1").title("Cookbook").build();
      PersonalCollection personal =
          PersonalCollectionImpl.builder().id("p1").title("Personal").build();
      WebCollection web =
          WebCollectionImpl.builder()
              .id("w1")
              .title("Web")
              .sourceUrl(URI.create("https://example.com"))
              .build();

      repository.save(cookbook);
      repository.save(personal);
      repository.save(web);

      List<RecipeCollection> all = repository.findAll();

      assertEquals(3, all.size());
      assertEquals(1, all.stream().filter(c -> c instanceof Cookbook).count());
      assertEquals(1, all.stream().filter(c -> c instanceof PersonalCollection).count());
      assertEquals(1, all.stream().filter(c -> c instanceof WebCollection).count());
    }

    @Test
    @DisplayName("returns empty list for empty repository")
    void returnsEmptyForEmptyRepo() {
      assertTrue(repository.findAll().isEmpty());
    }
  }

  @Nested
  @DisplayName("findByTitle")
  class FindByTitle {

    @Test
    @DisplayName("finds collection case-insensitively")
    void findsCaseInsensitive() {
      Cookbook c = CookbookImpl.builder().id("c1").title("My Cookbook").build();
      repository.save(c);

      assertTrue(repository.findByTitle("my cookbook").isPresent());
      assertTrue(repository.findByTitle("MY COOKBOOK").isPresent());
    }

    @Test
    @DisplayName("returns empty when no match")
    void returnsEmptyWhenNoMatch() {
      assertTrue(repository.findByTitle("Nonexistent").isEmpty());
    }
  }

  @Nested
  @DisplayName("findAllByTitle")
  class FindAllByTitle {

    @Test
    @DisplayName("returns all matching collections")
    void returnsAllMatching() {
      Cookbook c1 = CookbookImpl.builder().id("c1").title("Recipes").build();
      PersonalCollection c2 = PersonalCollectionImpl.builder().id("c2").title("recipes").build();
      repository.save(c1);
      repository.save(c2);

      List<RecipeCollection> results = repository.findAllByTitle("RECIPES");

      assertEquals(2, results.size());
    }

    @Test
    @DisplayName("returns empty list when no match")
    void returnsEmptyWhenNoMatch() {
      assertTrue(repository.findAllByTitle("Nonexistent").isEmpty());
    }
  }

  @Nested
  @DisplayName("save")
  class Save {

    @Test
    @DisplayName("overwrites existing collection with same ID")
    void overwritesExisting() {
      Cookbook original = CookbookImpl.builder().id("c1").title("Original").build();
      Cookbook updated = CookbookImpl.builder().id("c1").title("Updated").build();

      repository.save(original);
      repository.save(updated);

      Optional<RecipeCollection> loaded = repository.findById("c1");
      assertTrue(loaded.isPresent());
      assertEquals("Updated", loaded.get().getTitle());
    }
  }

  @Nested
  @DisplayName("delete")
  class Delete {

    @Test
    @DisplayName("removes collection from repository")
    void removesCollection() {
      Cookbook c = CookbookImpl.builder().id("c1").title("Test").build();
      repository.save(c);

      repository.delete("c1");

      assertTrue(repository.findById("c1").isEmpty());
    }

    @Test
    @DisplayName("is idempotent for non-existent collection")
    void isIdempotent() {
      repository.delete("nonexistent");
    }
  }

  @Nested
  @DisplayName("constructor")
  class Constructor {

    @Test
    @DisplayName("creates directory if it does not exist")
    void createsDirectory() {
      Path newDir = tempDir.resolve("new-dir");
      assertFalse(Files.exists(newDir));

      new JsonRecipeCollectionRepository(newDir);

      assertTrue(Files.isDirectory(newDir));
    }

    @Test
    @DisplayName("throws if path exists but is not a directory")
    void throwsIfNotDirectory() throws IOException {
      Path file = tempDir.resolve("not-a-dir.txt");
      Files.createFile(file);

      assertThrows(RepositoryException.class, () -> new JsonRecipeCollectionRepository(file));
    }
  }

  @Nested
  @DisplayName("findById")
  class FindById {

    @Test
    @DisplayName("returns empty for non-existent ID")
    void returnsEmptyForNonExistent() {
      assertTrue(repository.findById("nonexistent").isEmpty());
    }
  }
}
