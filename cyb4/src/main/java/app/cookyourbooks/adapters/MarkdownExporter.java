package app.cookyourbooks.adapters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import app.cookyourbooks.model.Cookbook;
import app.cookyourbooks.model.Ingredient;
import app.cookyourbooks.model.Instruction;
import app.cookyourbooks.model.PersonalCollection;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.model.WebCollection;
import app.cookyourbooks.repository.RepositoryException;

/**
 * Exports recipes and recipe collections to Markdown format.
 *
 * @see Recipe
 * @see RecipeCollection
 */
public class MarkdownExporter {

  private static final String FOOTER =
      "_Exported from CookYourBooks, learn more at https://www.cookyourbooks.app_";

  /** Constructs a new MarkdownExporter. */
  public MarkdownExporter() {}

  /**
   * Exports a recipe to Markdown format.
   *
   * @param recipe the recipe to export
   * @return the recipe as a Markdown string
   */
  public String exportRecipe(Recipe recipe) {
    StringBuilder sb = new StringBuilder();
    appendRecipeBody(sb, recipe);
    sb.append("---\n");
    sb.append(FOOTER);
    return sb.toString();
  }

  /**
   * Exports a recipe collection to Markdown format.
   *
   * @param collection the collection to export
   * @return the collection as a Markdown string
   */
  public String exportCollection(RecipeCollection collection) {
    StringBuilder sb = new StringBuilder();
    sb.append("## ").append(collection.getTitle()).append("\n");
    appendMetadata(sb, collection);

    List<Recipe> recipes = collection.getRecipes();
    if (!recipes.isEmpty()) {
      for (Recipe recipe : recipes) {
        sb.append("\n---\n\n");
        appendRecipeBody(sb, recipe);
      }
      sb.append("\n---\n\n");
      sb.append(FOOTER);
    }
    return sb.toString();
  }

  /**
   * Exports a recipe to a Markdown file.
   *
   * @param recipe the recipe to export
   * @param file the path to write the Markdown file
   * @throws RepositoryException if the file cannot be written
   */
  public void exportToFile(Recipe recipe, Path file) {
    try {
      Files.writeString(file, exportRecipe(recipe));
    } catch (IOException e) {
      throw new RepositoryException("Failed to write recipe to file: " + file, e);
    }
  }

  /**
   * Exports a recipe collection to a Markdown file.
   *
   * @param collection the collection to export
   * @param file the path to write the Markdown file
   * @throws RepositoryException if the file cannot be written
   */
  public void exportToFile(RecipeCollection collection, Path file) {
    try {
      Files.writeString(file, exportCollection(collection));
    } catch (IOException e) {
      throw new RepositoryException("Failed to write collection to file: " + file, e);
    }
  }

  private void appendRecipeBody(StringBuilder sb, Recipe recipe) {
    sb.append("# ").append(recipe.getTitle()).append("\n");
    if (recipe.getServings() != null) {
      sb.append("_Serves: ").append(recipe.getServings().toString()).append("_\n");
    }
    sb.append("\n## Ingredients\n");
    for (Ingredient ingredient : recipe.getIngredients()) {
      sb.append("- ").append(ingredient.toString()).append("\n");
    }
    sb.append("## Instructions\n");
    for (Instruction instruction : recipe.getInstructions()) {
      sb.append(instruction.toString()).append("\n");
    }
  }

  private void appendMetadata(StringBuilder sb, RecipeCollection collection) {
    if (collection instanceof Cookbook cookbook) {
      cookbook.getAuthor().ifPresent(author -> sb.append("_By: ").append(author).append("_\n"));
    } else if (collection instanceof PersonalCollection personal) {
      personal.getDescription().ifPresent(desc -> sb.append("_").append(desc).append("_\n"));
    } else if (collection instanceof WebCollection web) {
      sb.append("_Source: ").append(web.getSourceUrl()).append("_\n");
    }
  }
}
