package app.cookyourbooks.adapters;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import app.cookyourbooks.model.CookbookImpl;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Instruction;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.PersonalCollectionImpl;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.Unit;
import app.cookyourbooks.model.VagueIngredient;
import app.cookyourbooks.model.WebCollectionImpl;
import app.cookyourbooks.repository.RepositoryException;

/**
 * Tests for the MarkdownExporter class.
 *
 * <p>For {@code exportRecipe}, test exact string matches against the expected Markdown format. For
 * {@code exportCollection}, focus on verifying that required content is present rather than exact
 * format.
 */
@DisplayName("MarkdownExporter")
class MarkdownExporterTest {

  private MarkdownExporter exporter;

  @BeforeEach
  void setUp() {
    exporter = new MarkdownExporter();
  }

  @Nested
  @DisplayName("exportRecipe")
  class ExportRecipe {

    @Test
    @DisplayName("exports recipe with servings in correct format")
    void exportsRecipeWithServings() {
      Recipe recipe =
          new Recipe(
              "id",
              "Pancakes",
              new ExactQuantity(4, Unit.WHOLE),
              List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
              List.of(new Instruction(1, "Mix ingredients", List.of())),
              List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.startsWith("# Pancakes\n"));
      assertTrue(markdown.contains("_Serves: 4 whole_"));
      assertTrue(markdown.contains("## Ingredients"));
      assertTrue(markdown.contains("- 2 cups flour"));
      assertTrue(markdown.contains("## Instructions"));
      assertTrue(markdown.contains("1. Mix ingredients"));
      assertTrue(markdown.contains("_Exported from CookYourBooks"));
    }

    @Test
    @DisplayName("omits servings line when recipe has no servings")
    void omitsServingsWhenNull() {
      Recipe recipe = new Recipe("id", "Simple Recipe", null, List.of(), List.of(), List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.startsWith("# Simple Recipe\n\n## Ingredients"));
    }

    @Test
    @DisplayName("includes empty sections when no ingredients or instructions")
    void includesEmptySections() {
      Recipe recipe = new Recipe("id", "Empty Recipe", null, List.of(), List.of(), List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.contains("## Ingredients"));
      assertTrue(markdown.contains("## Instructions"));
      assertTrue(markdown.contains("---"));
      assertTrue(markdown.contains("_Exported from CookYourBooks"));
    }

    @Test
    @DisplayName("exports recipe with vague ingredients")
    void exportsVagueIngredients() {
      Recipe recipe =
          new Recipe(
              "id",
              "Seasoned Dish",
              null,
              List.of(new VagueIngredient("salt", "to taste", null, null)),
              List.of(new Instruction(1, "Season well", List.of())),
              List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.contains("- salt"));
      assertTrue(markdown.contains("1. Season well"));
    }

    @Test
    @DisplayName("exports recipe with multiple ingredients and instructions")
    void exportsMultipleIngredientsAndInstructions() {
      Recipe recipe =
          new Recipe(
              "id",
              "Complex Recipe",
              new ExactQuantity(4, Unit.WHOLE),
              List.of(
                  new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null),
                  new MeasuredIngredient("sugar", new ExactQuantity(1, Unit.CUP), null, null)),
              List.of(
                  new Instruction(1, "Sift flour", List.of()),
                  new Instruction(2, "Add sugar", List.of())),
              List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.contains("- 2 cups flour"));
      assertTrue(markdown.contains("- 1 cup sugar"));
      assertTrue(markdown.contains("1. Sift flour"));
      assertTrue(markdown.contains("2. Add sugar"));
    }

    @Test
    @DisplayName("footer appears at the end")
    void footerAtEnd() {
      Recipe recipe = new Recipe("id", "Test", null, List.of(), List.of(), List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(
          markdown.endsWith(
              "_Exported from CookYourBooks, learn more at https://www.cookyourbooks.app_"));
    }
  }

  @Nested
  @DisplayName("exportCollection")
  class ExportCollection {

    @Test
    @DisplayName("exported markdown contains collection title and all recipe titles")
    void containsCollectionAndRecipeTitles() {
      var cookbook =
          CookbookImpl.builder()
              .title("Test Cookbook")
              .author("Test Author")
              .recipes(
                  List.of(
                      new Recipe("r1", "Chocolate Cake", null, List.of(), List.of(), List.of()),
                      new Recipe("r2", "Vanilla Cookies", null, List.of(), List.of(), List.of())))
              .build();

      String markdown = exporter.exportCollection(cookbook);

      assertTrue(markdown.contains("Test Cookbook"));
      assertTrue(markdown.contains("Chocolate Cake"));
      assertTrue(markdown.contains("Vanilla Cookies"));
    }

    @Test
    @DisplayName("cookbook includes author metadata")
    void cookbookIncludesAuthor() {
      var cookbook = CookbookImpl.builder().title("My Cookbook").author("John Doe").build();

      String markdown = exporter.exportCollection(cookbook);

      assertTrue(markdown.contains("_By: John Doe_"));
    }

    @Test
    @DisplayName("cookbook omits author when not present")
    void cookbookOmitsAuthorWhenAbsent() {
      var cookbook = CookbookImpl.builder().title("My Cookbook").build();

      String markdown = exporter.exportCollection(cookbook);

      assertTrue(!markdown.contains("_By:"));
    }

    @Test
    @DisplayName("personal collection includes description metadata")
    void personalCollectionIncludesDescription() {
      var pc =
          PersonalCollectionImpl.builder()
              .title("Family Recipes")
              .description("Grandma's recipes")
              .build();

      String markdown = exporter.exportCollection(pc);

      assertTrue(markdown.contains("Family Recipes"));
      assertTrue(markdown.contains("_Grandma's recipes_"));
    }

    @Test
    @DisplayName("web collection includes source URL metadata")
    void webCollectionIncludesSourceUrl() {
      var wc =
          WebCollectionImpl.builder()
              .title("Online Recipes")
              .sourceUrl(URI.create("https://example.com"))
              .build();

      String markdown = exporter.exportCollection(wc);

      assertTrue(markdown.contains("Online Recipes"));
      assertTrue(markdown.contains("_Source: https://example.com_"));
    }

    @Test
    @DisplayName("empty collection has no separators or footer")
    void emptyCollectionHasNoSeparatorsOrFooter() {
      var cookbook = CookbookImpl.builder().title("Empty Cookbook").build();

      String markdown = exporter.exportCollection(cookbook);

      assertTrue(markdown.contains("## Empty Cookbook"));
      assertTrue(!markdown.contains("---"));
      assertTrue(!markdown.contains("_Exported from CookYourBooks"));
    }

    @Test
    @DisplayName("collection footer appears at end")
    void collectionFooterAtEnd() {
      var cookbook =
          CookbookImpl.builder()
              .title("Test")
              .recipes(List.of(new Recipe("r1", "Recipe", null, List.of(), List.of(), List.of())))
              .build();

      String markdown = exporter.exportCollection(cookbook);

      assertTrue(
          markdown.endsWith(
              "_Exported from CookYourBooks, learn more at https://www.cookyourbooks.app_"));
    }
  }

  @Nested
  @DisplayName("exportToFile")
  class ExportToFile {

    @SuppressWarnings("NullAway.Init")
    @TempDir
    Path tempDir;

    @Test
    @DisplayName("writes recipe markdown to file")
    void writesRecipeToFile() throws IOException {
      Recipe recipe = new Recipe("id", "Test Recipe", null, List.of(), List.of(), List.of());
      Path file = tempDir.resolve("recipe.md");

      exporter.exportToFile(recipe, file);

      String content = Files.readString(file);
      assertTrue(content.contains("# Test Recipe"));
      assertTrue(content.contains("_Exported from CookYourBooks"));
    }

    @Test
    @DisplayName("writes collection markdown to file")
    void writesCollectionToFile() throws IOException {
      var cookbook = CookbookImpl.builder().title("Test Cookbook").build();
      Path file = tempDir.resolve("collection.md");

      exporter.exportToFile(cookbook, file);

      String content = Files.readString(file);
      assertTrue(content.contains("Test Cookbook"));
    }

    @Test
    @DisplayName("throws RepositoryException on write failure")
    void throwsOnWriteFailure() {
      Recipe recipe = new Recipe("id", "Test", null, List.of(), List.of(), List.of());
      Path badPath = tempDir.resolve("nonexistent-dir/recipe.md");

      assertThrows(RepositoryException.class, () -> exporter.exportToFile(recipe, badPath));
    }
  }
}
