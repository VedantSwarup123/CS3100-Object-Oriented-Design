package app.cookyourbooks.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.cookyourbooks.conversion.ConversionRegistry;
import app.cookyourbooks.exception.CollectionNotFoundException;
import app.cookyourbooks.exception.ImportException;
import app.cookyourbooks.exception.ParseException;
import app.cookyourbooks.exception.RecipeNotFoundException;
import app.cookyourbooks.exception.UnsupportedConversionException;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Ingredient;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.model.ShoppingItem;
import app.cookyourbooks.model.ShoppingItemImpl;
import app.cookyourbooks.model.ShoppingList;
import app.cookyourbooks.model.ShoppingListImpl;
import app.cookyourbooks.model.Unit;
import app.cookyourbooks.model.VagueIngredient;
import app.cookyourbooks.repository.RecipeCollectionRepository;
import app.cookyourbooks.repository.RecipeRepository;

/**
 * Implementation of {@link RecipeService} providing recipe management operations.
 *
 * <p>Coordinates between repositories, conversion registries, and parsers to provide a unified
 * facade for recipe import, transformation, aggregation, and search.
 */
public class RecipeServiceImpl implements RecipeService {

  private static final Logger logger = LoggerFactory.getLogger(RecipeServiceImpl.class);

  private final RecipeRepository recipeRepository;
  private final RecipeCollectionRepository collectionRepository;
  private final ConversionRegistry conversionRegistry;
  private final ObjectMapper objectMapper;

  /**
   * Constructs a RecipeServiceImpl with the given dependencies.
   *
   * @param recipeRepository the recipe repository
   * @param collectionRepository the collection repository
   * @param conversionRegistry the conversion registry
   */
  public RecipeServiceImpl(
      RecipeRepository recipeRepository,
      RecipeCollectionRepository collectionRepository,
      ConversionRegistry conversionRegistry) {
    this.recipeRepository = recipeRepository;
    this.collectionRepository = collectionRepository;
    this.conversionRegistry = conversionRegistry;
    this.objectMapper = new ObjectMapper();
    this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
  }

  @Override
  public Recipe importFromJson(Path jsonFile, String collectionId) {
    // Check collection exists first
    RecipeCollection collection =
        collectionRepository
            .findById(collectionId)
            .orElseThrow(() -> new CollectionNotFoundException(collectionId));

    try {
      String json = Files.readString(jsonFile);
      Recipe recipe = objectMapper.readValue(json, Recipe.class);
      recipeRepository.save(recipe);
      RecipeCollection updated = collection.addRecipe(recipe);
      collectionRepository.save(updated);
      logger.info(
          "Imported recipe '{}' from JSON to collection '{}'", recipe.getTitle(), collectionId);
      return recipe;
    } catch (IOException e) {
      logger.error("Failed to read file: {}", jsonFile, e);
      throw new ImportException("Failed to import recipe from " + jsonFile, e);
    }
  }

  @Override
  public Recipe importFromText(String recipeText, String collectionId) throws ParseException {
    // Check collection exists first
    RecipeCollection collection =
        collectionRepository
            .findById(collectionId)
            .orElseThrow(() -> new CollectionNotFoundException(collectionId));

    logger.debug("Parsing recipe text ({} characters)", recipeText.length());

    try {
      Recipe recipe = RecipeTextParser.parse(recipeText);

      logger.debug("Parsed {} ingredients", recipe.getIngredients().size());
      logger.debug("Parsed {} instructions", recipe.getInstructions().size());

      recipeRepository.save(recipe);
      RecipeCollection updated = collection.addRecipe(recipe);
      collectionRepository.save(updated);
      logger.info(
          "Imported recipe '{}' from text to collection '{}'", recipe.getTitle(), collectionId);
      return recipe;
    } catch (ParseException e) {
      logger.error("Failed to parse recipe text", e);
      throw e;
    }
  }

  @Override
  public Recipe scaleRecipe(String recipeId, int targetServings) {
    // Check targetServings first
    if (targetServings <= 0) {
      throw new IllegalArgumentException("targetServings must be positive");
    }

    // Find recipe
    Recipe recipe =
        recipeRepository
            .findById(recipeId)
            .orElseThrow(() -> new RecipeNotFoundException(recipeId));

    // Check recipe has servings
    if (recipe.getServings() == null) {
      throw new IllegalArgumentException("Recipe has no servings information");
    }

    double originalServings = recipe.getServings().toDecimal();
    double factor = (double) targetServings / originalServings;
    logger.debug("Scaling factor: {}", factor);

    Recipe scaled = recipe.scale(factor, conversionRegistry);

    // Create new recipe with new auto-generated ID
    Recipe newRecipe =
        new Recipe(
            scaled.getTitle(),
            scaled.getServings(),
            scaled.getIngredients(),
            scaled.getInstructions(),
            scaled.getConversionRules());

    recipeRepository.save(newRecipe);
    logger.info(
        "Scaled recipe '{}' from {} to {} servings",
        recipe.getTitle(),
        (int) originalServings,
        targetServings);
    return newRecipe;
  }

  @Override
  public Recipe convertRecipe(String recipeId, Unit targetUnit)
      throws UnsupportedConversionException {
    // Find recipe
    Recipe recipe =
        recipeRepository
            .findById(recipeId)
            .orElseThrow(() -> new RecipeNotFoundException(recipeId));

    Recipe converted = recipe.convert(targetUnit, conversionRegistry);

    // Create new recipe with new auto-generated ID
    Recipe newRecipe =
        new Recipe(
            converted.getTitle(),
            converted.getServings(),
            converted.getIngredients(),
            converted.getInstructions(),
            converted.getConversionRules());

    recipeRepository.save(newRecipe);
    logger.info("Converted recipe '{}' to {}", recipe.getTitle(), targetUnit);
    return newRecipe;
  }

  @Override
  public ShoppingList generateShoppingList(List<String> recipeIds) {
    if (recipeIds.isEmpty()) {
      logger.info("Generated shopping list from {} recipes", 0);
      return new ShoppingListImpl(List.of(), List.of());
    }

    // Look up all recipes first
    List<Recipe> recipes = new ArrayList<>();
    for (String id : recipeIds) {
      Recipe recipe =
          recipeRepository.findById(id).orElseThrow(() -> new RecipeNotFoundException(id));
      recipes.add(recipe);
    }

    // Aggregate ingredients
    // Key: lowercase name + "|" + unit enum name
    Map<String, Double> quantityMap = new LinkedHashMap<>();
    Map<String, String> originalNameMap = new LinkedHashMap<>();
    Map<String, Unit> unitMap = new LinkedHashMap<>();
    Set<String> uncountableKeys = new LinkedHashSet<>();
    Map<String, String> uncountableNames = new LinkedHashMap<>();

    for (Recipe recipe : recipes) {
      logger.debug("Aggregating ingredients from recipe '{}'", recipe.getTitle());
      for (Ingredient ingredient : recipe.getIngredients()) {
        if (ingredient instanceof MeasuredIngredient m) {
          String key = m.getName().toLowerCase(Locale.ROOT) + "|" + m.getQuantity().getUnit();
          quantityMap.merge(key, m.getQuantity().toDecimal(), Double::sum);
          originalNameMap.putIfAbsent(key, m.getName());
          unitMap.putIfAbsent(key, m.getQuantity().getUnit());
        } else if (ingredient instanceof VagueIngredient v) {
          String key = v.getName().toLowerCase(Locale.ROOT);
          if (uncountableKeys.add(key)) {
            uncountableNames.put(key, v.getName());
          }
        }
      }
    }

    // Build shopping items
    List<ShoppingItem> items = new ArrayList<>();
    for (Map.Entry<String, Double> entry : quantityMap.entrySet()) {
      String key = entry.getKey();
      String name = originalNameMap.get(key);
      Unit unit = unitMap.get(key);
      double total = entry.getValue();
      if (name != null && unit != null) {
        items.add(new ShoppingItemImpl(name, new ExactQuantity(total, unit)));
      }
    }

    List<String> uncountable = new ArrayList<>(uncountableNames.values());

    logger.info("Generated shopping list from {} recipes", recipeIds.size());
    return new ShoppingListImpl(items, uncountable);
  }

  @Override
  public List<Recipe> findByIngredient(String ingredientName) {
    List<Recipe> allRecipes = recipeRepository.findAll();
    String searchTerm = ingredientName.toLowerCase(Locale.ROOT);

    List<Recipe> results =
        allRecipes.stream()
            .filter(
                recipe ->
                    recipe.getIngredients().stream()
                        .anyMatch(i -> i.getName().toLowerCase(Locale.ROOT).contains(searchTerm)))
            .toList();

    logger.info("Found {} recipes containing '{}'", results.size(), ingredientName);
    return results;
  }
}
