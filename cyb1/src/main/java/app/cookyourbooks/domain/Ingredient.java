package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Base class for recipe ingredients. Ingredients have a name and may include preparation
 * instructions and notes.
 */
public abstract class Ingredient {
  private final @NonNull String name;
  private final @Nullable String preparation;
  private final @Nullable String notes;

  /**
   * Creates an ingredient.
   *
   * @param name the ingredient name (must not be blank)
   * @param preparation optional preparation instructions
   * @param notes optional notes
   * @throws IllegalArgumentException if name is blank
   */
  protected Ingredient(@NonNull String name, @Nullable String preparation, @Nullable String notes) {
    String trimmed = name.trim();
    if (trimmed.isEmpty()) {
      throw new IllegalArgumentException("Name cannot be blank");
    }
    this.name = trimmed;
    this.preparation = preparation != null ? preparation.trim() : null;
    this.notes = notes != null ? notes.trim() : null;
  }

  /**
   * Returns the ingredient name.
   *
   * @return the ingredient name
   */
  public @NonNull String getName() {
    return name;
  }

  /**
   * Returns the preparation instructions.
   *
   * @return the preparation instructions, or null if none
   */
  public @Nullable String getPreparation() {
    return preparation;
  }

  /**
   * Returns the notes.
   *
   * @return the notes, or null if none
   */
  public @Nullable String getNotes() {
    return notes;
  }

  @Override
  public abstract String toString();
}
