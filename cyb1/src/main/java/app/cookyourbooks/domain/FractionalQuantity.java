package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;

/** A quantity expressed as a mixed number (whole + fraction), such as "1/2 cup" or "2 1/3 tbsp". */
public class FractionalQuantity extends Quantity {
  private final int whole;
  private final int numerator;
  private final int denominator;

  /**
   * Creates a fractional quantity.
   *
   * @param whole the whole number part (non-negative)
   * @param numerator the fraction numerator (non-negative)
   * @param denominator the fraction denominator (positive)
   * @param unit the unit
   * @throws IllegalArgumentException if preconditions are violated
   */
  public FractionalQuantity(int whole, int numerator, int denominator, @NonNull Unit unit) {
    super(unit);
    if (whole < 0) {
      throw new IllegalArgumentException("Whole must be non-negative");
    }
    if (numerator < 0) {
      throw new IllegalArgumentException("Numerator must be non-negative");
    }
    if (denominator <= 0) {
      throw new IllegalArgumentException("Denominator must be positive");
    }
    if (whole == 0 && numerator == 0) {
      throw new IllegalArgumentException("Quantity must be positive");
    }
    this.whole = whole;
    this.numerator = numerator;
    this.denominator = denominator;
  }

  /**
   * Returns the whole number part.
   *
   * @return the whole number part
   */
  public int getWhole() {
    return whole;
  }

  /**
   * Returns the numerator.
   *
   * @return the numerator
   */
  public int getNumerator() {
    return numerator;
  }

  /**
   * Returns the denominator.
   *
   * @return the denominator
   */
  public int getDenominator() {
    return denominator;
  }

  @Override
  public double toDecimal() {
    return whole + numerator / (double) denominator;
  }

  @Override
  public String toString() {
    if (whole > 0 && numerator > 0) {
      return whole + " " + numerator + "/" + denominator + " " + getUnit().getPluralAbbreviation();
    }
    if (whole > 0) {
      String abbrev =
          (whole == 1) ? getUnit().getAbbreviation() : getUnit().getPluralAbbreviation();
      return whole + " " + abbrev;
    }
    if (numerator == 1 && denominator == 1) {
      return "1 " + getUnit().getAbbreviation();
    }
    return numerator + "/" + denominator + " " + getUnit().getAbbreviation();
  }
}
