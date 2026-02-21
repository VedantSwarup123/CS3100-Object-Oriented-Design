package app.cookyourbooks.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import app.cookyourbooks.conversion.ConversionRegistry;
import app.cookyourbooks.exception.CollectionNotFoundException;
import app.cookyourbooks.exception.ImportException;
import app.cookyourbooks.exception.ParseException;
import app.cookyourbooks.exception.RecipeNotFoundException;
import app.cookyourbooks.exception.UnsupportedConversionException;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.FractionalQuantity;
import app.cookyourbooks.model.Ingredient;
import app.cookyourbooks.model.Instruction;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.RangeQuantity;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.model.ShoppingList;
import app.cookyourbooks.model.Unit;
import app.cookyourbooks.model.VagueIngredient;
import app.cookyourbooks.repository.RecipeCollectionRepository;
import app.cookyourbooks.repository.RecipeRepository;

/** Comprehensive tests for {@link RecipeServiceImpl}. */
@SuppressWarnings("NullAway")
@ExtendWith(MockitoExtension.class)
class RecipeServiceImplTest {

  @Mock private RecipeRepository recipeRepository;
  @Mock private RecipeCollectionRepository collectionRepository;
  @Mock private ConversionRegistry conversionRegistry;
  @Mock private RecipeCollection mockCollection;
  @Mock private RecipeCollection updatedCollection;

  private RecipeService service;

  @BeforeEach
  void setUp() {
    service = new RecipeServiceImpl(recipeRepository, collectionRepository, conversionRegistry);
  }

  private Recipe createTestRecipe(String id, String title, int servingsAmount) {
    return new Recipe(
        id,
        title,
        new ExactQuantity(servingsAmount, Unit.WHOLE),
        List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
        List.of(new Instruction(1, "Mix ingredients", List.of())),
        List.of());
  }

  private Recipe createTestRecipeNoServings(String id, String title) {
    return new Recipe(
        id,
        title,
        null,
        List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
        List.of(new Instruction(1, "Mix ingredients", List.of())),
        List.of());
  }

  @Nested
  @DisplayName("importFromJson")
  class ImportFromJsonTests {

    @TempDir Path tempDir;

    @Test
    @DisplayName("should import recipe from valid JSON file")
    void shouldImportRecipeFromValidJson() throws IOException {
      Path jsonFile = tempDir.resolve("recipe.json");
      String json =
          """
          {
            "id": "test-id",
            "title": "Chocolate Cake",
            "servings": {"type": "exact", "amount": 8, "unit": "WHOLE"},
            "ingredients": [],
            "instructions": [],
            "conversionRules": []
          }
          """;
      Files.writeString(jsonFile, json);

      when(collectionRepository.findById("desserts")).thenReturn(Optional.of(mockCollection));
      when(mockCollection.addRecipe(any(Recipe.class))).thenReturn(updatedCollection);

      Recipe result = service.importFromJson(jsonFile, "desserts");

      assertThat(result.getTitle()).isEqualTo("Chocolate Cake");
      verify(recipeRepository).save(any(Recipe.class));
      verify(collectionRepository).save(updatedCollection);
    }

    @Test
    @DisplayName("should throw CollectionNotFoundException before attempting file read")
    void shouldThrowCollectionNotFoundBeforeFileRead() {
      when(collectionRepository.findById("nonexistent")).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.importFromJson(Path.of("/fake/path.json"), "nonexistent"))
          .isInstanceOf(CollectionNotFoundException.class);

      verify(recipeRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw ImportException for non-existent file")
    void shouldThrowImportExceptionForNonExistentFile() {
      when(collectionRepository.findById("col1")).thenReturn(Optional.of(mockCollection));

      assertThatThrownBy(() -> service.importFromJson(Path.of("/nonexistent/recipe.json"), "col1"))
          .isInstanceOf(ImportException.class);
    }

    @Test
    @DisplayName("should throw ImportException for invalid JSON")
    void shouldThrowImportExceptionForInvalidJson() throws IOException {
      Path jsonFile = tempDir.resolve("bad.json");
      Files.writeString(jsonFile, "not valid json");

      when(collectionRepository.findById("col1")).thenReturn(Optional.of(mockCollection));

      assertThatThrownBy(() -> service.importFromJson(jsonFile, "col1"))
          .isInstanceOf(ImportException.class);
    }
  }

  @Nested
  @DisplayName("importFromText")
  class ImportFromTextTests {

    @Test
    @DisplayName("should import recipe from valid text")
    void shouldImportRecipeFromValidText() throws ParseException {
      String text =
          """
          Pancakes
          Makes 4 servings

          Ingredients:
          2 cups flour
          1 cup milk
          2 eggs

          Instructions:
          1. Mix dry ingredients
          2. Add wet ingredients
          """;

      when(collectionRepository.findById("breakfast")).thenReturn(Optional.of(mockCollection));
      when(mockCollection.addRecipe(any(Recipe.class))).thenReturn(updatedCollection);

      Recipe result = service.importFromText(text, "breakfast");

      assertThat(result.getTitle()).isEqualTo("Pancakes");
      assertThat(result.getIngredients()).hasSize(3);
      assertThat(result.getInstructions()).hasSize(2);
      verify(recipeRepository).save(any(Recipe.class));
      verify(collectionRepository).save(updatedCollection);
    }

    @Test
    @DisplayName("should throw CollectionNotFoundException before parsing")
    void shouldThrowCollectionNotFoundBeforeParsing() {
      when(collectionRepository.findById("nonexistent")).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.importFromText("Some recipe text", "nonexistent"))
          .isInstanceOf(CollectionNotFoundException.class);

      verify(recipeRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw ParseException for empty text")
    void shouldThrowParseExceptionForEmptyText() {
      when(collectionRepository.findById("col1")).thenReturn(Optional.of(mockCollection));

      assertThatThrownBy(() -> service.importFromText("", "col1"))
          .isInstanceOf(ParseException.class);
    }

    @Test
    @DisplayName("should throw ParseException for blank text")
    void shouldThrowParseExceptionForBlankText() {
      when(collectionRepository.findById("col1")).thenReturn(Optional.of(mockCollection));

      assertThatThrownBy(() -> service.importFromText("   \n  \n  ", "col1"))
          .isInstanceOf(ParseException.class);
    }

    @Test
    @DisplayName("should parse recipe with title only")
    void shouldParseRecipeWithTitleOnly() throws ParseException {
      when(collectionRepository.findById("col1")).thenReturn(Optional.of(mockCollection));
      when(mockCollection.addRecipe(any(Recipe.class))).thenReturn(updatedCollection);

      Recipe result = service.importFromText("Simple Recipe", "col1");

      assertThat(result.getTitle()).isEqualTo("Simple Recipe");
      assertThat(result.getIngredients()).isEmpty();
      assertThat(result.getInstructions()).isEmpty();
    }

    @Test
    @DisplayName("should parse servings with description")
    void shouldParseServingsWithDescription() throws ParseException {
      String text = "Cookies\nMakes 24 cookies\n\nIngredients:\n1 cup flour";

      when(collectionRepository.findById("col1")).thenReturn(Optional.of(mockCollection));
      when(mockCollection.addRecipe(any(Recipe.class))).thenReturn(updatedCollection);

      Recipe result = service.importFromText(text, "col1");

      assertThat(result.getServings()).isNotNull();
      assertThat(result.getServings().toDecimal()).isEqualTo(24.0);
    }
  }

  @Nested
  @DisplayName("scaleRecipe")
  class ScaleRecipeTests {

    @Test
    @DisplayName("should scale recipe to target servings")
    void shouldScaleRecipeToTargetServings() {
      Recipe recipe = createTestRecipe("r1", "Cookies", 12);
      when(recipeRepository.findById("r1")).thenReturn(Optional.of(recipe));

      Recipe result = service.scaleRecipe("r1", 24);

      assertThat(result.getId()).isNotEqualTo("r1");
      verify(recipeRepository).save(any(Recipe.class));
    }

    @Test
    @DisplayName("should throw IllegalArgumentException for non-positive target servings")
    void shouldThrowForNonPositiveTargetServings() {
      assertThatThrownBy(() -> service.scaleRecipe("r1", 0))
          .isInstanceOf(IllegalArgumentException.class);

      assertThatThrownBy(() -> service.scaleRecipe("r1", -1))
          .isInstanceOf(IllegalArgumentException.class);

      verify(recipeRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("should throw RecipeNotFoundException for missing recipe")
    void shouldThrowRecipeNotFoundForMissingRecipe() {
      when(recipeRepository.findById("missing")).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.scaleRecipe("missing", 4))
          .isInstanceOf(RecipeNotFoundException.class);
    }

    @Test
    @DisplayName("should throw IllegalArgumentException for recipe without servings")
    void shouldThrowForRecipeWithoutServings() {
      Recipe recipe = createTestRecipeNoServings("r1", "Test");
      when(recipeRepository.findById("r1")).thenReturn(Optional.of(recipe));

      assertThatThrownBy(() -> service.scaleRecipe("r1", 4))
          .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("exception precedence: invalid servings before recipe lookup")
    void exceptionPrecedenceInvalidServingsBeforeRecipeLookup() {
      assertThatThrownBy(() -> service.scaleRecipe("r1", 0))
          .isInstanceOf(IllegalArgumentException.class);

      verify(recipeRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("should save scaled recipe with new ID")
    void shouldSaveScaledRecipeWithNewId() {
      Recipe recipe = createTestRecipe("r1", "Bread", 4);
      when(recipeRepository.findById("r1")).thenReturn(Optional.of(recipe));

      Recipe result = service.scaleRecipe("r1", 8);

      ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
      verify(recipeRepository).save(captor.capture());
      Recipe saved = captor.getValue();
      assertThat(saved.getId()).isNotEqualTo("r1");
      assertThat(saved.getTitle()).isEqualTo("Bread");
    }
  }

  @Nested
  @DisplayName("convertRecipe")
  class ConvertRecipeTests {

    @Test
    @DisplayName("should throw RecipeNotFoundException for missing recipe")
    void shouldThrowRecipeNotFoundForMissingRecipe() {
      when(recipeRepository.findById("missing")).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.convertRecipe("missing", Unit.GRAM))
          .isInstanceOf(RecipeNotFoundException.class);
    }

    @Test
    @DisplayName("should convert recipe and save with new ID")
    void shouldConvertAndSaveWithNewId() throws UnsupportedConversionException {
      Recipe recipe =
          new Recipe(
              "r1",
              "Test Recipe",
              null,
              List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
              List.of(),
              List.of());
      when(recipeRepository.findById("r1")).thenReturn(Optional.of(recipe));
      when(conversionRegistry.convert(any(), eq(Unit.GRAM), anyString()))
          .thenReturn(new ExactQuantity(240, Unit.GRAM));

      Recipe result = service.convertRecipe("r1", Unit.GRAM);

      assertThat(result.getId()).isNotEqualTo("r1");
      verify(recipeRepository).save(any(Recipe.class));
    }
  }

  @Nested
  @DisplayName("generateShoppingList")
  class GenerateShoppingListTests {

    @Test
    @DisplayName("should return empty shopping list for empty recipe list")
    void shouldReturnEmptyShoppingListForEmptyList() {
      ShoppingList result = service.generateShoppingList(List.of());

      assertThat(result.getItems()).isEmpty();
      assertThat(result.getUncountableItems()).isEmpty();
    }

    @Test
    @DisplayName("should aggregate same ingredients with same unit")
    void shouldAggregateSameIngredients() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
              List.of(),
              List.of());
      Recipe r2 =
          new Recipe(
              "r2",
              "Recipe 2",
              null,
              List.of(new MeasuredIngredient("flour", new ExactQuantity(3, Unit.CUP), null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findById("r1")).thenReturn(Optional.of(r1));
      when(recipeRepository.findById("r2")).thenReturn(Optional.of(r2));

      ShoppingList result = service.generateShoppingList(List.of("r1", "r2"));

      assertThat(result.getItems()).hasSize(1);
      assertThat(result.getItems().get(0).getName()).isEqualTo("flour");
      assertThat(result.getItems().get(0).getQuantity().toDecimal()).isEqualTo(5.0);
    }

    @Test
    @DisplayName("should keep separate items for different units")
    void shouldKeepSeparateItemsForDifferentUnits() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(
                  new MeasuredIngredient("butter", new ExactQuantity(2, Unit.CUP), null, null),
                  new MeasuredIngredient("butter", new ExactQuantity(100, Unit.GRAM), null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findById("r1")).thenReturn(Optional.of(r1));

      ShoppingList result = service.generateShoppingList(List.of("r1"));

      assertThat(result.getItems()).hasSize(2);
    }

    @Test
    @DisplayName("should collect vague ingredients as uncountable items")
    void shouldCollectVagueIngredientsAsUncountable() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(new VagueIngredient("salt", "to taste", null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findById("r1")).thenReturn(Optional.of(r1));

      ShoppingList result = service.generateShoppingList(List.of("r1"));

      assertThat(result.getUncountableItems()).containsExactly("salt");
    }

    @Test
    @DisplayName("should deduplicate vague ingredients case-insensitively")
    void shouldDeduplicateVagueIngredientsCaseInsensitively() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(new VagueIngredient("Salt", "to taste", null, null)),
              List.of(),
              List.of());
      Recipe r2 =
          new Recipe(
              "r2",
              "Recipe 2",
              null,
              List.of(new VagueIngredient("salt", "to taste", null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findById("r1")).thenReturn(Optional.of(r1));
      when(recipeRepository.findById("r2")).thenReturn(Optional.of(r2));

      ShoppingList result = service.generateShoppingList(List.of("r1", "r2"));

      assertThat(result.getUncountableItems()).hasSize(1);
      assertThat(result.getUncountableItems().get(0)).isEqualTo("Salt");
    }

    @Test
    @DisplayName("should throw RecipeNotFoundException if any recipe missing")
    void shouldThrowRecipeNotFoundIfAnyMissing() {
      when(recipeRepository.findById("r1")).thenReturn(Optional.of(createTestRecipe("r1", "A", 4)));
      when(recipeRepository.findById("r2")).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.generateShoppingList(List.of("r1", "r2")))
          .isInstanceOf(RecipeNotFoundException.class);
    }

    @Test
    @DisplayName("should aggregate case-insensitively by name")
    void shouldAggregateCaseInsensitively() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(new MeasuredIngredient("Flour", new ExactQuantity(2, Unit.CUP), null, null)),
              List.of(),
              List.of());
      Recipe r2 =
          new Recipe(
              "r2",
              "Recipe 2",
              null,
              List.of(new MeasuredIngredient("flour", new ExactQuantity(1, Unit.CUP), null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findById("r1")).thenReturn(Optional.of(r1));
      when(recipeRepository.findById("r2")).thenReturn(Optional.of(r2));

      ShoppingList result = service.generateShoppingList(List.of("r1", "r2"));

      assertThat(result.getItems()).hasSize(1);
      assertThat(result.getItems().get(0).getQuantity().toDecimal()).isEqualTo(3.0);
      assertThat(result.getItems().get(0).getName()).isEqualTo("Flour");
    }
  }

  @Nested
  @DisplayName("findByIngredient")
  class FindByIngredientTests {

    @Test
    @DisplayName("should find recipes by ingredient name substring")
    void shouldFindBySubstring() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(
                  new MeasuredIngredient(
                      "chicken breast", new ExactQuantity(1, Unit.POUND), null, null)),
              List.of(),
              List.of());
      Recipe r2 =
          new Recipe(
              "r2",
              "Recipe 2",
              null,
              List.of(
                  new MeasuredIngredient(
                      "ground beef", new ExactQuantity(1, Unit.POUND), null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findAll()).thenReturn(List.of(r1, r2));

      List<Recipe> results = service.findByIngredient("chicken");

      assertThat(results).hasSize(1);
      assertThat(results.get(0).getTitle()).isEqualTo("Recipe 1");
    }

    @Test
    @DisplayName("should be case-insensitive")
    void shouldBeCaseInsensitive() {
      Recipe r1 =
          new Recipe(
              "r1",
              "Recipe 1",
              null,
              List.of(
                  new MeasuredIngredient(
                      "Chicken Thighs", new ExactQuantity(1, Unit.POUND), null, null)),
              List.of(),
              List.of());

      when(recipeRepository.findAll()).thenReturn(List.of(r1));

      List<Recipe> results = service.findByIngredient("chicken");

      assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("should return empty list when no match")
    void shouldReturnEmptyWhenNoMatch() {
      when(recipeRepository.findAll()).thenReturn(List.of());

      List<Recipe> results = service.findByIngredient("flour");

      assertThat(results).isEmpty();
    }
  }

  @Nested
  @DisplayName("Ingredient Parsing")
  class IngredientParsingTests {

    @Test
    @DisplayName("should parse exact quantity with unit")
    void shouldParseExactQuantityWithUnit() {
      Ingredient result = IngredientParser.parse("2 cups flour");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getName()).isEqualTo("flour");
      assertThat(m.getQuantity()).isInstanceOf(ExactQuantity.class);
      assertThat(m.getQuantity().toDecimal()).isEqualTo(2.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.CUP);
    }

    @Test
    @DisplayName("should parse fraction")
    void shouldParseFraction() {
      Ingredient result = IngredientParser.parse("1/2 cup sugar");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getName()).isEqualTo("sugar");
      assertThat(m.getQuantity()).isInstanceOf(FractionalQuantity.class);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.CUP);
    }

    @Test
    @DisplayName("should parse mixed fraction")
    void shouldParseMixedFraction() {
      Ingredient result = IngredientParser.parse("2 1/2 tbsp butter");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getName()).isEqualTo("butter");
      assertThat(m.getQuantity()).isInstanceOf(FractionalQuantity.class);
      assertThat(m.getQuantity().toDecimal()).isEqualTo(2.5);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.TABLESPOON);
    }

    @Test
    @DisplayName("should parse decimal quantity")
    void shouldParseDecimalQuantity() {
      Ingredient result = IngredientParser.parse("1.5 cups water");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(1.5);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.CUP);
    }

    @Test
    @DisplayName("should parse metric units")
    void shouldParseMetricUnits() {
      Ingredient result = IngredientParser.parse("100 g chocolate");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(100.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.GRAM);
      assertThat(m.getName()).isEqualTo("chocolate");
    }

    @Test
    @DisplayName("should parse implicit WHOLE unit")
    void shouldParseImplicitWholeUnit() {
      Ingredient result = IngredientParser.parse("3 eggs");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(3.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.WHOLE);
      assertThat(m.getName()).isEqualTo("eggs");
    }

    @Test
    @DisplayName("should parse 'a pinch of' pattern")
    void shouldParsePinchOf() {
      Ingredient result = IngredientParser.parse("a pinch of nutmeg");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(1.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.PINCH);
      assertThat(m.getName()).isEqualTo("nutmeg");
    }

    @Test
    @DisplayName("should parse 'a large egg'")
    void shouldParseArticleWithNoUnit() {
      Ingredient result = IngredientParser.parse("a large egg");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(1.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.WHOLE);
      assertThat(m.getName()).isEqualTo("large egg");
    }

    @Test
    @DisplayName("should parse 'an onion'")
    void shouldParseAnOnion() {
      Ingredient result = IngredientParser.parse("an onion");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(1.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.WHOLE);
      assertThat(m.getName()).isEqualTo("onion");
    }

    @Test
    @DisplayName("should parse vague ingredient 'salt to taste'")
    void shouldParseVagueToTaste() {
      Ingredient result = IngredientParser.parse("salt to taste");

      assertThat(result).isInstanceOf(VagueIngredient.class);
      VagueIngredient v = (VagueIngredient) result;
      assertThat(v.getName()).isEqualTo("salt");
      assertThat(v.getDescription()).isEqualTo("to taste");
    }

    @Test
    @DisplayName("should parse vague ingredient 'fresh herbs'")
    void shouldParseVagueBareName() {
      Ingredient result = IngredientParser.parse("fresh herbs");

      assertThat(result).isInstanceOf(VagueIngredient.class);
      VagueIngredient v = (VagueIngredient) result;
      assertThat(v.getName()).isEqualTo("fresh herbs");
    }

    @Test
    @DisplayName("should parse range quantity")
    void shouldParseRangeQuantity() {
      Ingredient result = IngredientParser.parse("2-3 cloves garlic");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity()).isInstanceOf(RangeQuantity.class);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.WHOLE);
      assertThat(m.getName()).isEqualTo("cloves garlic");
    }

    @Test
    @DisplayName("should parse range with unit")
    void shouldParseRangeWithUnit() {
      Ingredient result = IngredientParser.parse("1-2 cups water");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity()).isInstanceOf(RangeQuantity.class);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.CUP);
      assertThat(m.getName()).isEqualTo("water");
    }

    @Test
    @DisplayName("should parse preparation after comma")
    void shouldParsePreparation() {
      Ingredient result = IngredientParser.parse("2 cups flour, sifted");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getName()).isEqualTo("flour");
      assertThat(m.getPreparation()).isEqualTo("sifted");
    }

    @Test
    @DisplayName("should parse multi-word unit 'fl oz'")
    void shouldParseFluidOunce() {
      Ingredient result = IngredientParser.parse("2 fl oz vanilla extract");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.FLUID_OUNCE);
      assertThat(m.getName()).isEqualTo("vanilla extract");
    }

    @Test
    @DisplayName("should parse case-insensitive unit 'Tbsp'")
    void shouldParseCaseInsensitiveUnit() {
      Ingredient result = IngredientParser.parse("2 Tbsp olive oil");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.TABLESPOON);
      assertThat(m.getName()).isEqualTo("olive oil");
    }

    @Test
    @DisplayName("should parse 'cup of flour' stripping 'of'")
    void shouldStripOf() {
      Ingredient result = IngredientParser.parse("1 cup of flour");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getName()).isEqualTo("flour");
    }

    @Test
    @DisplayName("should parse multi-word ingredient name")
    void shouldParseMultiWordName() {
      Ingredient result = IngredientParser.parse("1 cup semi-sweet chocolate chips");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getName()).isEqualTo("semi-sweet chocolate chips");
    }

    @Test
    @DisplayName("should parse pound unit")
    void shouldParsePoundUnit() {
      Ingredient result = IngredientParser.parse("1 lb ground beef");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.POUND);
      assertThat(m.getName()).isEqualTo("ground beef");
    }

    @Test
    @DisplayName("should parse milliliters")
    void shouldParseMilliliters() {
      Ingredient result = IngredientParser.parse("500 mL chicken broth");

      assertThat(result).isInstanceOf(MeasuredIngredient.class);
      MeasuredIngredient m = (MeasuredIngredient) result;
      assertThat(m.getQuantity().toDecimal()).isEqualTo(500.0);
      assertThat(m.getQuantity().getUnit()).isEqualTo(Unit.MILLILITER);
      assertThat(m.getName()).isEqualTo("chicken broth");
    }
  }

  @Nested
  @DisplayName("Recipe Text Parsing")
  class RecipeTextParsingTests {

    @Test
    @DisplayName("should parse full recipe text")
    void shouldParseFullRecipe() throws ParseException {
      String text =
          """
          Chocolate Chip Cookies
          Makes 24 cookies

          Ingredients:
          2 cups flour
          1 cup butter
          1/2 cup sugar
          salt to taste

          Instructions:
          1. Preheat oven to 350F
          2. Mix dry ingredients
          3. Add wet ingredients
          """;

      Recipe result = RecipeTextParser.parse(text);

      assertThat(result.getTitle()).isEqualTo("Chocolate Chip Cookies");
      assertThat(result.getServings()).isNotNull();
      assertThat(result.getServings().toDecimal()).isEqualTo(24.0);
      assertThat(result.getIngredients()).hasSize(4);
      assertThat(result.getInstructions()).hasSize(3);
      assertThat(result.getConversionRules()).isEmpty();
    }

    @Test
    @DisplayName("should parse Serves keyword")
    void shouldParseServesKeyword() throws ParseException {
      String text = "Pasta\nServes 4\n\nIngredients:\n1 cup pasta";

      Recipe result = RecipeTextParser.parse(text);

      assertThat(result.getServings()).isNotNull();
      assertThat(result.getServings().toDecimal()).isEqualTo(4.0);
    }

    @Test
    @DisplayName("should parse Directions header")
    void shouldParseDirectionsHeader() throws ParseException {
      String text = "Toast\n\nDirections:\nPut bread in toaster";

      Recipe result = RecipeTextParser.parse(text);

      assertThat(result.getInstructions()).hasSize(1);
      assertThat(result.getInstructions().get(0).getText()).isEqualTo("Put bread in toaster");
    }

    @Test
    @DisplayName("should strip instruction numbers")
    void shouldStripInstructionNumbers() throws ParseException {
      String text =
          """
          Recipe
          Steps:
          1. First step
          2) Second step
          3: Third step
          """;

      Recipe result = RecipeTextParser.parse(text);

      assertThat(result.getInstructions()).hasSize(3);
      assertThat(result.getInstructions().get(0).getText()).isEqualTo("First step");
      assertThat(result.getInstructions().get(1).getText()).isEqualTo("Second step");
      assertThat(result.getInstructions().get(2).getText()).isEqualTo("Third step");
    }

    @Test
    @DisplayName("instructions should have sequential step numbers")
    void shouldHaveSequentialStepNumbers() throws ParseException {
      String text = "Recipe\nSteps:\n1. First\n2. Second";

      Recipe result = RecipeTextParser.parse(text);

      assertThat(result.getInstructions().get(0).getStepNumber()).isEqualTo(1);
      assertThat(result.getInstructions().get(1).getStepNumber()).isEqualTo(2);
    }
  }
}
