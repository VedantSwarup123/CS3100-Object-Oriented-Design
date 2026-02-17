package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** An ingredient with a precise quantity, such as "2.5 cups flour" or "100g butter, melted". */
public class MeasuredIngredient extends Ingredient {
  private final @NonNull Quantity quantity;

  /**
   * Creates a measured ingredient.
   *
   * @param name the ingredient name (must not be blank)
   * @param quantity the quantity
   * @param preparation optional preparation instructions
   * @param notes optional notes
   * @throws IllegalArgumentException if name is blank
   */
  public MeasuredIngredient(
      @NonNull String name,
      @NonNull Quantity quantity,
      @Nullable String preparation,
      @Nullable String notes) {
    super(name, preparation, notes);
    this.quantity = quantity;
  }

  /**
   * Returns the quantity.
   *
   * @return the quantity
   */
  public @NonNull Quantity getQuantity() {
    return quantity;
  }

  @Override
  public String toString() {
    String prep = getPreparation();
    if (prep != null && !prep.isEmpty()) {
      return quantity + " " + getName() + ", " + prep;
    }
    return quantity + " " + getName();
  }
}
