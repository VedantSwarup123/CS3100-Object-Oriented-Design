package app.cookyourbooks.model;

import java.util.List;

import org.jspecify.annotations.NonNull;

/** Implementation of {@link ShoppingList} containing aggregated items and uncountable items. */
public class ShoppingListImpl implements ShoppingList {

  private final List<ShoppingItem> items;
  private final List<String> uncountableItems;

  /**
   * Constructs a shopping list with the given items and uncountable items.
   *
   * @param items the list of measured shopping items (must not be null)
   * @param uncountableItems the list of uncountable ingredient names (must not be null)
   */
  public ShoppingListImpl(List<ShoppingItem> items, List<String> uncountableItems) {
    this.items = List.copyOf(items);
    this.uncountableItems = List.copyOf(uncountableItems);
  }

  @Override
  public @NonNull List<ShoppingItem> getItems() {
    return items;
  }

  @Override
  public @NonNull List<String> getUncountableItems() {
    return uncountableItems;
  }
}
