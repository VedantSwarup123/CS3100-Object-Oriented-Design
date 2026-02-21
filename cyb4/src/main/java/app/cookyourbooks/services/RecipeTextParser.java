package app.cookyourbooks.services;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

import app.cookyourbooks.exception.ParseException;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Ingredient;
import app.cookyourbooks.model.Instruction;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.Unit;

/**
 * Parses plain text into {@link Recipe} objects.
 *
 * <p>Expected format:
 *
 * <pre>
 * Title
 * Makes/Serves N [description]
 *
 * Ingredients:
 * ingredient lines...
 *
 * Instructions:/Directions:/Steps:
 * 1. instruction text...
 * 2. instruction text...
 * </pre>
 */
public final class RecipeTextParser {

  private static final Pattern SERVINGS_PATTERN =
      Pattern.compile("^(?:makes|serves):?\\s+(\\d+)\\s*(.*?)$", Pattern.CASE_INSENSITIVE);
  private static final Pattern INGREDIENTS_HEADER =
      Pattern.compile("^ingredients:?\\s*$", Pattern.CASE_INSENSITIVE);
  private static final Pattern INSTRUCTIONS_HEADER =
      Pattern.compile("^(?:instructions|directions|steps):?\\s*$", Pattern.CASE_INSENSITIVE);
  private static final Pattern INSTRUCTION_NUMBER_PREFIX = Pattern.compile("^\\d+[.):]\\s*");

  private static final int SECTION_NONE = 0;
  private static final int SECTION_INGREDIENTS = 1;
  private static final int SECTION_INSTRUCTIONS = 2;

  private RecipeTextParser() {}

  /**
   * Parses recipe text into a {@link Recipe}.
   *
   * @param text the recipe text to parse
   * @return the parsed recipe
   * @throws ParseException if the text cannot be parsed
   */
  public static Recipe parse(String text) throws ParseException {
    if (text.isBlank()) {
      throw new ParseException("Recipe text is empty");
    }

    String[] lines = text.split("\\r?\\n", -1);

    @Nullable String title = null;
    @Nullable ExactQuantity servings = null;
    List<Ingredient> ingredients = new ArrayList<>();
    List<Instruction> instructions = new ArrayList<>();
    int currentSection = SECTION_NONE;

    for (String rawLine : lines) {
      String line = rawLine.trim();
      if (line.isEmpty()) {
        continue;
      }

      // Title: first non-blank line
      if (title == null) {
        title = line;
        continue;
      }

      // Check for servings (before any section header)
      if (currentSection == SECTION_NONE) {
        Matcher servingsMatcher = SERVINGS_PATTERN.matcher(line);
        if (servingsMatcher.matches()) {
          int amount = Integer.parseInt(servingsMatcher.group(1));
          servings = new ExactQuantity(amount, Unit.WHOLE);
          continue;
        }
      }

      // Check for ingredients header
      if (INGREDIENTS_HEADER.matcher(line).matches()) {
        currentSection = SECTION_INGREDIENTS;
        continue;
      }

      // Check for instructions header
      if (INSTRUCTIONS_HEADER.matcher(line).matches()) {
        currentSection = SECTION_INSTRUCTIONS;
        continue;
      }

      // Process line based on current section
      if (currentSection == SECTION_INGREDIENTS) {
        ingredients.add(IngredientParser.parse(line));
      } else if (currentSection == SECTION_INSTRUCTIONS) {
        String instructionText = INSTRUCTION_NUMBER_PREFIX.matcher(line).replaceFirst("");
        if (!instructionText.isBlank()) {
          instructions.add(
              new Instruction(instructions.size() + 1, instructionText.trim(), List.of()));
        }
      }
    }

    if (title == null) {
      throw new ParseException("Could not find recipe title");
    }

    return new Recipe(title, servings, ingredients, instructions, List.of());
  }
}
