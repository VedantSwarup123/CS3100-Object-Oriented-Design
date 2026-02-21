package app.cookyourbooks.services;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.FractionalQuantity;
import app.cookyourbooks.model.Ingredient;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.Quantity;
import app.cookyourbooks.model.RangeQuantity;
import app.cookyourbooks.model.Unit;
import app.cookyourbooks.model.VagueIngredient;

/**
 * Parses ingredient text into {@link Ingredient} objects.
 *
 * <p>Handles various formats including exact quantities, fractions, mixed numbers, ranges, vague
 * ingredients, and articles ("a"/"an").
 */
public final class IngredientParser {

  private static final Pattern RANGE_PATTERN = Pattern.compile("^(\\d+)-(\\d+)\\s+(.+)$");
  private static final Pattern MIXED_FRACTION_PATTERN =
      Pattern.compile("^(\\d+)\\s+(\\d+)/(\\d+)\\s+(.+)$");
  private static final Pattern FRACTION_PATTERN = Pattern.compile("^(\\d+)/(\\d+)\\s+(.+)$");
  private static final Pattern DECIMAL_PATTERN = Pattern.compile("^(\\d+\\.\\d+)\\s+(.+)$");
  private static final Pattern INTEGER_PATTERN = Pattern.compile("^(\\d+)\\s+(.+)$");

  private IngredientParser() {}

  /**
   * Parses a single ingredient line into an {@link Ingredient}.
   *
   * @param line the ingredient text to parse
   * @return the parsed ingredient
   */
  public static Ingredient parse(String line) {
    String trimmed = line.trim();

    // Split on first comma for preparation
    String main;
    @Nullable String preparation = null;
    int commaIndex = trimmed.indexOf(',');
    if (commaIndex >= 0) {
      main = trimmed.substring(0, commaIndex).trim();
      preparation = trimmed.substring(commaIndex + 1).trim();
      if (preparation.isEmpty()) {
        preparation = null;
      }
    } else {
      main = trimmed;
    }

    // Check for "X to taste" pattern
    if (main.toLowerCase(Locale.ROOT).endsWith("to taste")) {
      String name = main.substring(0, main.length() - "to taste".length()).trim();
      if (!name.isEmpty()) {
        return new VagueIngredient(name, "to taste", preparation, null);
      }
    }

    // Check for "a"/"an" article
    String mainLower = main.toLowerCase(Locale.ROOT);
    if (mainLower.startsWith("a ") || mainLower.startsWith("an ")) {
      int skipLen = mainLower.startsWith("an ") ? 3 : 2;
      String rest = main.substring(skipLen).trim();
      return parseWithQuantity(1.0, rest, preparation);
    }

    // Try range pattern: "N-N rest"
    Matcher rangeMatcher = RANGE_PATTERN.matcher(main);
    if (rangeMatcher.matches()) {
      double min = Double.parseDouble(rangeMatcher.group(1));
      double max = Double.parseDouble(rangeMatcher.group(2));
      String rest = rangeMatcher.group(3);
      return parseRangeIngredient(min, max, rest, preparation);
    }

    // Try mixed fraction: "W N/D rest"
    Matcher mixedMatcher = MIXED_FRACTION_PATTERN.matcher(main);
    if (mixedMatcher.matches()) {
      int whole = Integer.parseInt(mixedMatcher.group(1));
      int num = Integer.parseInt(mixedMatcher.group(2));
      int den = Integer.parseInt(mixedMatcher.group(3));
      String rest = mixedMatcher.group(4);
      return parseFractionIngredient(whole, num, den, rest, preparation);
    }

    // Try fraction: "N/D rest"
    Matcher fracMatcher = FRACTION_PATTERN.matcher(main);
    if (fracMatcher.matches()) {
      int num = Integer.parseInt(fracMatcher.group(1));
      int den = Integer.parseInt(fracMatcher.group(2));
      String rest = fracMatcher.group(3);
      return parseFractionIngredient(0, num, den, rest, preparation);
    }

    // Try decimal: "N.N rest"
    Matcher decMatcher = DECIMAL_PATTERN.matcher(main);
    if (decMatcher.matches()) {
      double amount = Double.parseDouble(decMatcher.group(1));
      String rest = decMatcher.group(2);
      return parseWithQuantity(amount, rest, preparation);
    }

    // Try integer: "N rest"
    Matcher intMatcher = INTEGER_PATTERN.matcher(main);
    if (intMatcher.matches()) {
      double amount = Double.parseDouble(intMatcher.group(1));
      String rest = intMatcher.group(2);
      return parseWithQuantity(amount, rest, preparation);
    }

    // No quantity found - it's a vague ingredient
    return new VagueIngredient(main, null, preparation, null);
  }

  private static Ingredient parseRangeIngredient(
      double min, double max, String rest, @Nullable String preparation) {
    UnitAndName unitAndName = extractUnit(rest);
    Quantity quantity = new RangeQuantity(min, max, unitAndName.unit);
    String name = stripOf(unitAndName.name);
    return new MeasuredIngredient(name, quantity, preparation, null);
  }

  private static Ingredient parseFractionIngredient(
      int whole, int num, int den, String rest, @Nullable String preparation) {
    UnitAndName unitAndName = extractUnit(rest);
    Quantity quantity = new FractionalQuantity(whole, num, den, unitAndName.unit);
    String name = stripOf(unitAndName.name);
    return new MeasuredIngredient(name, quantity, preparation, null);
  }

  private static Ingredient parseWithQuantity(
      double amount, String rest, @Nullable String preparation) {
    UnitAndName unitAndName = extractUnit(rest);
    Quantity quantity = new ExactQuantity(amount, unitAndName.unit);
    String name = stripOf(unitAndName.name);
    return new MeasuredIngredient(name, quantity, preparation, null);
  }

  private static UnitAndName extractUnit(String text) {
    String[] words = text.split("\\s+", -1);

    // Try two-word unit first (e.g., "fl oz")
    if (words.length >= 2) {
      String twoWord = words[0] + " " + words[1];
      Optional<Unit> twoWordUnit = Unit.fromString(twoWord);
      if (twoWordUnit.isPresent()) {
        String remaining = joinFrom(words, 2);
        if (!remaining.isEmpty()) {
          return new UnitAndName(twoWordUnit.get(), remaining);
        }
      }
    }

    // Try single-word unit
    if (words.length >= 1) {
      Optional<Unit> singleUnit = Unit.fromString(words[0]);
      if (singleUnit.isPresent()) {
        String remaining = joinFrom(words, 1);
        if (!remaining.isEmpty()) {
          return new UnitAndName(singleUnit.get(), remaining);
        }
      }
    }

    // No unit found - use WHOLE with entire text as name
    return new UnitAndName(Unit.WHOLE, text);
  }

  private static String stripOf(String name) {
    if (name.toLowerCase(Locale.ROOT).startsWith("of ")) {
      return name.substring(3).trim();
    }
    return name;
  }

  private static String joinFrom(String[] words, int startIndex) {
    if (startIndex >= words.length) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (int i = startIndex; i < words.length; i++) {
      if (i > startIndex) {
        sb.append(" ");
      }
      sb.append(words[i]);
    }
    return sb.toString();
  }

  private record UnitAndName(Unit unit, String name) {}
}
