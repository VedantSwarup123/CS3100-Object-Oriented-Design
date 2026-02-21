package app.cookyourbooks.exception;

/**
 * Exception thrown when a recipe cannot be found.
 *
 * <p>This is an unchecked exception indicating that a recipe with the specified ID does not exist
 * in the repository.
 */
public class RecipeNotFoundException extends RuntimeException {

  /**
   * Constructs a RecipeNotFoundException for the given recipe ID.
   *
   * @param recipeId the ID of the recipe that was not found
   */
  public RecipeNotFoundException(String recipeId) {
    super("Recipe not found: " + recipeId);
  }
}
