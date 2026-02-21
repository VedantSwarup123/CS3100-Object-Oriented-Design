package app.cookyourbooks.exception;

/**
 * Exception thrown when a recipe import operation fails.
 *
 * <p>This is an unchecked exception indicating that a file could not be read or parsed during
 * import.
 */
public class ImportException extends RuntimeException {

  /**
   * Constructs an ImportException with the given message.
   *
   * @param message the detail message
   */
  public ImportException(String message) {
    super(message);
  }

  /**
   * Constructs an ImportException with the given message and cause.
   *
   * @param message the detail message
   * @param cause the underlying cause
   */
  public ImportException(String message, Throwable cause) {
    super(message, cause);
  }
}
