package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;

/** A precise decimal quantity such as "2.5 cups" or "100 grams". */
public class ExactQuantity extends Quantity {
  /** Maximum decimal places when formatting. */
  public static final int DECIMAL_PRECISION = 3;

  private final double amount;

  /**
   * Creates an exact quantity.
   *
   * @param amount the amount (must be positive)
   * @param unit the unit
   * @throws IllegalArgumentException if amount is not positive
   */
  public ExactQuantity(double amount, @NonNull Unit unit) {
    super(unit);
    if (amount <= 0.0) {
      throw new IllegalArgumentException("Amount must be positive");
    }
    this.amount = amount;
  }

  /**
   * Returns the amount.
   *
   * @return the amount
   */
  public double getAmount() {
    return amount;
  }

  @Override
  public double toDecimal() {
    return amount;
  }

  @Override
  public String toString() {
    String formatted = formatDecimal(amount);
    String abbrev =
        (amount == 1.0) ? getUnit().getAbbreviation() : getUnit().getPluralAbbreviation();
    return formatted + " " + abbrev;
  }

  private String formatDecimal(double value) {
    String s = String.format("%." + DECIMAL_PRECISION + "f", value);
    s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
    return s;
  }
}
