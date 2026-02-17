package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;

/** A quantity range such as "2-3 cups" or "100-150 grams". */
public class RangeQuantity extends Quantity {
  /** Maximum decimal places when formatting. */
  public static final int DECIMAL_PRECISION = 3;

  private final double min;
  private final double max;

  /**
   * Creates a range quantity.
   *
   * @param min the minimum (must be positive)
   * @param max the maximum (must be greater than min)
   * @param unit the unit
   * @throws IllegalArgumentException if preconditions are violated
   */
  public RangeQuantity(double min, double max, @NonNull Unit unit) {
    super(unit);
    if (min <= 0.0) {
      throw new IllegalArgumentException("Min must be positive");
    }
    if (max <= min) {
      throw new IllegalArgumentException("Max must be greater than min");
    }
    this.min = min;
    this.max = max;
  }

  /**
   * Returns the minimum.
   *
   * @return the minimum
   */
  public double getMin() {
    return min;
  }

  /**
   * Returns the maximum.
   *
   * @return the maximum
   */
  public double getMax() {
    return max;
  }

  @Override
  public double toDecimal() {
    return (min + max) / 2.0;
  }

  @Override
  public String toString() {
    return formatDecimal(min) + "-" + formatDecimal(max) + " " + getUnit().getPluralAbbreviation();
  }

  private String formatDecimal(double value) {
    String s = String.format("%." + DECIMAL_PRECISION + "f", value);
    return s.replaceAll("0+$", "").replaceAll("\\.$", "");
  }
}
