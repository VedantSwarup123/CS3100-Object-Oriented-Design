package app.cookyourbooks.exception;

/**
 * Checked exception thrown when recipe text cannot be parsed.
 *
 * <p>This is a checked exception requiring callers to handle or declare it, since parse failures
 * are an expected condition when processing user-provided text.
 */
public class ParseException extends Exception {

  /**
   * Constructs a ParseException with the given message.
   *
   * @param message the detail message
   */
  public ParseException(String message) {
    super(message);
  }

  /**
   * Constructs a ParseException with the given message and cause.
   *
   * @param message the detail message
   * @param cause the underlying cause
   */
  public ParseException(String message, Throwable cause) {
    super(message, cause);
  }
}
