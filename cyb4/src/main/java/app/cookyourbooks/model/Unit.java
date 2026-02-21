package app.cookyourbooks.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * An enumeration representing units of measurement for ingredients.
 *
 * <p>Each unit belongs to a specific {@link UnitSystem}, has a {@link UnitDimension} (weight,
 * volume, count, or other), and has both singular and plural abbreviations for proper display
 * formatting.
 */
public enum Unit {
  // Imperial units
  /** Cup (imperial) - "cup"/"cups" */
  CUP(UnitSystem.IMPERIAL, UnitDimension.VOLUME, "cup", "cups"),
  /** Tablespoon (imperial) - "tbsp"/"tbsp" */
  TABLESPOON(UnitSystem.IMPERIAL, UnitDimension.VOLUME, "tbsp", "tbsp"),
  /** Teaspoon (imperial) - "tsp"/"tsp" */
  TEASPOON(UnitSystem.IMPERIAL, UnitDimension.VOLUME, "tsp", "tsp"),
  /** Fluid ounce (imperial) - "fl oz"/"fl oz" */
  FLUID_OUNCE(UnitSystem.IMPERIAL, UnitDimension.VOLUME, "fl oz", "fl oz"),
  /** Ounce (imperial) - "oz"/"oz" */
  OUNCE(UnitSystem.IMPERIAL, UnitDimension.WEIGHT, "oz", "oz"),
  /** Pound (imperial) - "lb"/"lb" */
  POUND(UnitSystem.IMPERIAL, UnitDimension.WEIGHT, "lb", "lb"),

  // Metric units
  /** Milliliter (metric) - "ml"/"ml" */
  MILLILITER(UnitSystem.METRIC, UnitDimension.VOLUME, "ml", "ml"),
  /** Liter (metric) - "L"/"L" */
  LITER(UnitSystem.METRIC, UnitDimension.VOLUME, "L", "L"),
  /** Gram (metric) - "g"/"g" */
  GRAM(UnitSystem.METRIC, UnitDimension.WEIGHT, "g", "g"),
  /** Kilogram (metric) - "kg"/"kg" */
  KILOGRAM(UnitSystem.METRIC, UnitDimension.WEIGHT, "kg", "kg"),

  // House count units
  /** Whole (for counting items like eggs) - "whole"/"whole" */
  WHOLE(UnitSystem.HOUSE, UnitDimension.COUNT, "whole", "whole"),

  // House units
  /** Pinch (house) - "pinch"/"pinches" */
  PINCH(UnitSystem.HOUSE, UnitDimension.OTHER, "pinch", "pinches"),
  /** Dash (house) - "dash"/"dashes" */
  DASH(UnitSystem.HOUSE, UnitDimension.OTHER, "dash", "dashes"),
  /** Handful (house) - "handful"/"handfuls" */
  HANDFUL(UnitSystem.HOUSE, UnitDimension.OTHER, "handful", "handfuls"),
  /** To taste (house) - "to taste"/"to taste" */
  TO_TASTE(UnitSystem.HOUSE, UnitDimension.OTHER, "to taste", "to taste");

  private static final Map<String, Unit> ALIAS_MAP = new HashMap<>();

  static {
    // Register all standard aliases (case-insensitive via lowercase keys)
    ALIAS_MAP.put("cup", CUP);
    ALIAS_MAP.put("cups", CUP);
    ALIAS_MAP.put("c", CUP);

    ALIAS_MAP.put("tbsp", TABLESPOON);
    ALIAS_MAP.put("tbs", TABLESPOON);
    ALIAS_MAP.put("tablespoon", TABLESPOON);
    ALIAS_MAP.put("tablespoons", TABLESPOON);

    ALIAS_MAP.put("tsp", TEASPOON);
    ALIAS_MAP.put("teaspoon", TEASPOON);
    ALIAS_MAP.put("teaspoons", TEASPOON);

    ALIAS_MAP.put("fl oz", FLUID_OUNCE);
    ALIAS_MAP.put("fluid ounce", FLUID_OUNCE);
    ALIAS_MAP.put("fluid ounces", FLUID_OUNCE);

    ALIAS_MAP.put("oz", OUNCE);
    ALIAS_MAP.put("ounce", OUNCE);
    ALIAS_MAP.put("ounces", OUNCE);

    ALIAS_MAP.put("lb", POUND);
    ALIAS_MAP.put("lbs", POUND);
    ALIAS_MAP.put("pound", POUND);
    ALIAS_MAP.put("pounds", POUND);

    ALIAS_MAP.put("ml", MILLILITER);
    ALIAS_MAP.put("milliliter", MILLILITER);
    ALIAS_MAP.put("milliliters", MILLILITER);

    ALIAS_MAP.put("l", LITER);
    ALIAS_MAP.put("liter", LITER);
    ALIAS_MAP.put("liters", LITER);

    ALIAS_MAP.put("g", GRAM);
    ALIAS_MAP.put("gram", GRAM);
    ALIAS_MAP.put("grams", GRAM);

    ALIAS_MAP.put("kg", KILOGRAM);
    ALIAS_MAP.put("kilogram", KILOGRAM);
    ALIAS_MAP.put("kilograms", KILOGRAM);

    ALIAS_MAP.put("whole", WHOLE);

    ALIAS_MAP.put("pinch", PINCH);
    ALIAS_MAP.put("pinches", PINCH);

    ALIAS_MAP.put("dash", DASH);
    ALIAS_MAP.put("dashes", DASH);

    ALIAS_MAP.put("handful", HANDFUL);
    ALIAS_MAP.put("handfuls", HANDFUL);

    ALIAS_MAP.put("to taste", TO_TASTE);
  }

  private final UnitSystem system;
  private final UnitDimension dimension;
  private final String abbreviation;
  private final String pluralAbbreviation;

  /**
   * Constructs a Unit enum constant with its system, dimension, and abbreviations.
   *
   * @param system the unit system this unit belongs to
   * @param dimension the physical dimension of this unit
   * @param abbreviation the singular abbreviation
   * @param pluralAbbreviation the plural abbreviation
   */
  Unit(UnitSystem system, UnitDimension dimension, String abbreviation, String pluralAbbreviation) {
    this.system = system;
    this.dimension = dimension;
    this.abbreviation = abbreviation;
    this.pluralAbbreviation = pluralAbbreviation;
  }

  /**
   * Returns the unit system this unit belongs to.
   *
   * @return the unit system (never null)
   */
  public UnitSystem getSystem() {
    return system;
  }

  /**
   * Returns the physical dimension of this unit.
   *
   * @return the dimension (never null)
   */
  public UnitDimension getDimension() {
    return dimension;
  }

  /**
   * Returns the singular form abbreviation for display.
   *
   * @return the singular abbreviation (never null)
   */
  public String getAbbreviation() {
    return abbreviation;
  }

  /**
   * Returns the plural form abbreviation for display.
   *
   * @return the plural abbreviation (never null)
   */
  public String getPluralAbbreviation() {
    return pluralAbbreviation;
  }

  /**
   * Looks up a Unit by text, matching case-insensitively against abbreviations and common aliases.
   *
   * <p>Supports multi-word aliases like "fl oz" and "fluid ounce".
   *
   * @param text the text to look up (must not be null)
   * @return an Optional containing the matching Unit, or empty if no match
   */
  public static Optional<Unit> fromString(String text) {
    return Optional.ofNullable(ALIAS_MAP.get(text.toLowerCase(java.util.Locale.ROOT).trim()));
  }
}
