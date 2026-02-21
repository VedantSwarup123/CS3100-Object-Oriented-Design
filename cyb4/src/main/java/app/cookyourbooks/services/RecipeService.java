package app.cookyourbooks.services;

import java.nio.file.Path;
import java.util.List;

import app.cookyourbooks.exception.ParseException;
import app.cookyourbooks.exception.UnsupportedConversionException;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.ShoppingList;
import app.cookyourbooks.model.Unit;

/**
 * Facade service for recipe management operations.
 *
 * <p>RecipeService provides a unified interface for importing, transforming, aggregating, and
 * searching recipes. It coordinates between repositories, conversion registries, and parsers.
 */
public interface RecipeService {

  /**
   * Imports a recipe from a JSON file and adds it to the specified collection.
   *
   * @param jsonFile the path to the JSON file containing the recipe
   * @param collectionId the ID of the collection to add the recipe to
   * @return the imported recipe
   * @throws app.cookyourbooks.exception.CollectionNotFoundException if the collection does not
   *     exist
   * @throws app.cookyourbooks.exception.ImportException if the file cannot be read or parsed
   */
  Recipe importFromJson(Path jsonFile, String collectionId);

  /**
   * Imports a recipe from plain text and adds it to the specified collection.
   *
   * @param recipeText the plain text recipe to parse
   * @param collectionId the ID of the collection to add the recipe to
   * @return the imported recipe
   * @throws app.cookyourbooks.exception.CollectionNotFoundException if the collection does not
   *     exist
   * @throws ParseException if the text cannot be parsed into a valid recipe
   */
  Recipe importFromText(String recipeText, String collectionId) throws ParseException;

  /**
   * Scales a recipe to the target number of servings.
   *
   * @param recipeId the ID of the recipe to scale
   * @param targetServings the desired number of servings (must be positive)
   * @return a new scaled recipe with a new auto-generated ID
   * @throws IllegalArgumentException if targetServings is not positive or recipe has no servings
   * @throws app.cookyourbooks.exception.RecipeNotFoundException if the recipe does not exist
   */
  Recipe scaleRecipe(String recipeId, int targetServings);

  /**
   * Converts all measured ingredients in a recipe to the target unit.
   *
   * @param recipeId the ID of the recipe to convert
   * @param targetUnit the target unit for conversion
   * @return a new converted recipe with a new auto-generated ID
   * @throws app.cookyourbooks.exception.RecipeNotFoundException if the recipe does not exist
   * @throws UnsupportedConversionException if any conversion is not supported
   */
  Recipe convertRecipe(String recipeId, Unit targetUnit) throws UnsupportedConversionException;

  /**
   * Generates a shopping list by aggregating ingredients from the specified recipes.
   *
   * @param recipeIds the list of recipe IDs to include
   * @return a shopping list with aggregated ingredients
   * @throws app.cookyourbooks.exception.RecipeNotFoundException if any recipe ID is not found
   */
  ShoppingList generateShoppingList(List<String> recipeIds);

  /**
   * Finds all recipes containing the specified ingredient.
   *
   * @param ingredientName the ingredient name to search for (case-insensitive substring match)
   * @return a list of recipes containing the ingredient
   */
  List<Recipe> findByIngredient(String ingredientName);
}
