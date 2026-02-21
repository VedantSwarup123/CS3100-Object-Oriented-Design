package app.cookyourbooks.model;

import org.jspecify.annotations.NonNull;

/**
 * Represents a single item on a shopping list with a name and aggregated quantity.
 *
 * <p>Shopping items combine quantities from multiple recipes for the same ingredient and unit.
 */
public interface ShoppingItem {

  /**
   * Returns the name of this shopping item.
   *
   * @return the ingredient name (never null)
   */
  @NonNull String getName();

  /**
   * Returns the aggregated quantity for this item.
   *
   * @return the quantity (never null)
   */
  @NonNull Quantity getQuantity();
}
