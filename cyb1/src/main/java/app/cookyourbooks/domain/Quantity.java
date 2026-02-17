package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;

/** Base class for recipe quantities with an associated unit. */
public abstract class Quantity {
  private final @NonNull Unit unit;

  /**
   * Creates a quantity with the specified unit.
   *
   * @param unit the unit
   */
  protected Quantity(@NonNull Unit unit) {
    this.unit = unit;
  }

  /**
   * Returns the unit.
   *
   * @return the unit
   */
  public @NonNull Unit getUnit() {
    return unit;
  }

  /**
   * Converts this quantity to a decimal value.
   *
   * @return the decimal representation
   */
  public abstract double toDecimal();

  @Override
  public abstract String toString();
}
