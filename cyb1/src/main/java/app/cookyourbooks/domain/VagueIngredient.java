package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** An ingredient without a precise quantity, such as "salt to taste" or "water as needed". */
public class VagueIngredient extends Ingredient {
  private final @Nullable String description;

  /**
   * Creates a vague ingredient.
   *
   * @param name the ingredient name (must not be blank)
   * @param description optional description like "to taste"
   * @param preparation optional preparation instructions
   * @param notes optional notes
   * @throws IllegalArgumentException if name is blank
   */
  public VagueIngredient(
      @NonNull String name,
      @Nullable String description,
      @Nullable String preparation,
      @Nullable String notes) {
    super(name, preparation, notes);
    this.description = description != null ? description.trim() : null;
  }

  /**
   * Returns the description.
   *
   * @return the description, or null if none
   */
  public @Nullable String getDescription() {
    return description;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder(getName());

    if (description != null && !description.isEmpty()) {
      sb.append(" (").append(description).append(")");
    }

    if (getPreparation() != null && !getPreparation().isEmpty()) {
      sb.append(", ").append(getPreparation());
    }

    return sb.toString();
  }
}
