package app.cookyourbooks.model;

import java.util.List;

import org.jspecify.annotations.NonNull;

/**
 * Represents a shopping list generated from one or more recipes.
 *
 * <p>A shopping list aggregates measured ingredients into items (combining same-name, same-unit
 * ingredients) and collects vague ingredients into uncountable items.
 */
public interface ShoppingList {

  /**
   * Returns the list of measured shopping items.
   *
   * <p>Items are ordered by first encounter across recipes.
   *
   * @return an unmodifiable list of shopping items (never null)
   */
  @NonNull List<ShoppingItem> getItems();

  /**
   * Returns the list of uncountable (vague) ingredient names.
   *
   * <p>Names are deduplicated case-insensitively and ordered by first encounter.
   *
   * @return an unmodifiable list of uncountable item names (never null)
   */
  @NonNull List<String> getUncountableItems();
}
