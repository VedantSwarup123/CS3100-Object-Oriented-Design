package app.cookyourbooks.exception;

/**
 * Exception thrown when a recipe collection cannot be found.
 *
 * <p>This is an unchecked exception indicating that a collection with the specified ID does not
 * exist in the repository.
 */
public class CollectionNotFoundException extends RuntimeException {

  /**
   * Constructs a CollectionNotFoundException for the given collection ID.
   *
   * @param collectionId the ID of the collection that was not found
   */
  public CollectionNotFoundException(String collectionId) {
    super("Collection not found: " + collectionId);
  }
}
