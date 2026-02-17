package app.cookyourbooks.domain;

import org.jspecify.annotations.NonNull;

/** Units of measurement for recipes. */
public enum Unit {
  /** Cup. */
  CUP("cup", "cups", UnitSystem.IMPERIAL, UnitDimension.VOLUME),
  /** Tablespoon. */
  TABLESPOON("tbsp", "tbsp", UnitSystem.IMPERIAL, UnitDimension.VOLUME),
  /** Teaspoon. */
  TEASPOON("tsp", "tsp", UnitSystem.IMPERIAL, UnitDimension.VOLUME),
  /** Fluid ounce. */
  FLUID_OUNCE("fl oz", "fl oz", UnitSystem.IMPERIAL, UnitDimension.VOLUME),
  /** Ounce. */
  OUNCE("oz", "oz", UnitSystem.IMPERIAL, UnitDimension.WEIGHT),
  /** Pound. */
  POUND("lb", "lb", UnitSystem.IMPERIAL, UnitDimension.WEIGHT),
  /** Milliliter. */
  MILLILITER("ml", "ml", UnitSystem.METRIC, UnitDimension.VOLUME),
  /** Liter. */
  LITER("L", "L", UnitSystem.METRIC, UnitDimension.VOLUME),
  /** Gram. */
  GRAM("g", "g", UnitSystem.METRIC, UnitDimension.WEIGHT),
  /** Kilogram. */
  KILOGRAM("kg", "kg", UnitSystem.METRIC, UnitDimension.WEIGHT),
  /** Whole item. */
  WHOLE("whole", "whole", UnitSystem.HOUSE, UnitDimension.COUNT),
  /** Pinch. */
  PINCH("pinch", "pinches", UnitSystem.HOUSE, UnitDimension.OTHER),
  /** Dash. */
  DASH("dash", "dashes", UnitSystem.HOUSE, UnitDimension.OTHER),
  /** Handful. */
  HANDFUL("handful", "handfuls", UnitSystem.HOUSE, UnitDimension.OTHER),
  /** To taste. */
  TO_TASTE("to taste", "to taste", UnitSystem.HOUSE, UnitDimension.OTHER);

  private final @NonNull String abbreviation;
  private final @NonNull String pluralAbbreviation;
  private final @NonNull UnitSystem system;
  private final @NonNull UnitDimension dimension;

  Unit(
      @NonNull String abbreviation,
      @NonNull String pluralAbbreviation,
      @NonNull UnitSystem system,
      @NonNull UnitDimension dimension) {
    this.abbreviation = abbreviation;
    this.pluralAbbreviation = pluralAbbreviation;
    this.system = system;
    this.dimension = dimension;
  }

  /**
   * Returns the singular abbreviation.
   *
   * @return the singular abbreviation
   */
  public @NonNull String getAbbreviation() {
    return abbreviation;
  }

  /**
   * Returns the plural abbreviation.
   *
   * @return the plural abbreviation
   */
  public @NonNull String getPluralAbbreviation() {
    return pluralAbbreviation;
  }

  /**
   * Returns the measurement system.
   *
   * @return the measurement system
   */
  public @NonNull UnitSystem getSystem() {
    return system;
  }

  /**
   * Returns the physical dimension.
   *
   * @return the physical dimension
   */
  public @NonNull UnitDimension getDimension() {
    return dimension;
  }
}
