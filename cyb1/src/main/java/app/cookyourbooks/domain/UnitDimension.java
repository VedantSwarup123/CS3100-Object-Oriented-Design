package app.cookyourbooks.domain;

/** Physical dimensions that units can measure. */
public enum UnitDimension {
  /** Mass (grams, ounces, pounds). */
  WEIGHT,
  /** Volume (milliliters, cups, tablespoons). */
  VOLUME,
  /** Discrete items (whole eggs). */
  COUNT,
  /** Informal amounts (pinch, dash, to taste). */
  OTHER
}
