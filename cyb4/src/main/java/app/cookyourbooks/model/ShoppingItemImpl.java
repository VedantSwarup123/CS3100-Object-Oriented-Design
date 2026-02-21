package app.cookyourbooks.model;

import org.jspecify.annotations.NonNull;

/** Implementation of {@link ShoppingItem} representing an aggregated ingredient with quantity. */
public class ShoppingItemImpl implements ShoppingItem {

  private final String name;
  private final Quantity quantity;

  /**
   * Constructs a shopping item with the given name and quantity.
   *
   * @param name the ingredient name (must not be null)
   * @param quantity the aggregated quantity (must not be null)
   */
  public ShoppingItemImpl(String name, Quantity quantity) {
    this.name = name;
    this.quantity = quantity;
  }

  @Override
  public @NonNull String getName() {
    return name;
  }

  @Override
  public @NonNull Quantity getQuantity() {
    return quantity;
  }
}
