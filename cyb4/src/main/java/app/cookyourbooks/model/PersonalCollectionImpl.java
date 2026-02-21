package app.cookyourbooks.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Implementation of the {@link PersonalCollection} interface representing a personal recipe
 * collection.
 *
 * <p><strong>Immutability:</strong> This class is immutable. All fields are final, and the recipes
 * list is defensively copied via {@link java.util.List#copyOf(java.util.Collection)}. Methods like
 * {@link #addRecipe} and {@link #removeRecipe} return new instances rather than modifying the
 * current object.
 *
 * <p><strong>Builder Pattern:</strong> Use {@link #builder()} to create instances. The builder
 * validates that the required field (title) is set and that optional string fields treat blank
 * strings as absent.
 *
 * <p><strong>Jackson Serialization:</strong> The {@code @JsonCreator} annotation on the private
 * constructor enables JSON deserialization. Polymorphic type handling is configured on the {@link
 * RecipeCollection} interface.
 *
 * @see PersonalCollection
 * @see RecipeCollection
 */
public final class PersonalCollectionImpl implements PersonalCollection {

  private final String id;
  private final String title;
  private final List<Recipe> recipes;
  private final @Nullable String description;
  private final @Nullable String notes;

  /**
   * Private constructor used by the Builder and Jackson deserialization.
   *
   * @param id the unique identifier (auto-generated if null)
   * @param title the collection title
   * @param recipes the list of recipes
   * @param description optional description
   * @param notes optional notes
   */
  @JsonCreator
  private PersonalCollectionImpl(
      @JsonProperty("id") @Nullable String id,
      @JsonProperty("title") String title,
      @JsonProperty("recipes") List<Recipe> recipes,
      @JsonProperty("description") @Nullable String description,
      @JsonProperty("notes") @Nullable String notes) {
    this.id = (id != null) ? id : UUID.randomUUID().toString();
    this.title = title;
    this.recipes = List.copyOf(recipes);
    this.description = isBlank(description) ? null : description;
    this.notes = isBlank(notes) ? null : notes;
  }

  private static boolean isBlank(@Nullable String s) {
    return s == null || s.isBlank();
  }

  /** Returns a new builder for creating {@link PersonalCollectionImpl} instances. */
  public static Builder builder() {
    return new Builder();
  }

  @Override
  public @NonNull String getId() {
    return id;
  }

  @Override
  public @NonNull String getTitle() {
    return title;
  }

  /**
   * Returns {@link SourceType#PERSONAL} since this is a personal collection.
   *
   * @return always returns PERSONAL
   */
  @Override
  public @NonNull SourceType getSourceType() {
    return SourceType.PERSONAL;
  }

  @Override
  public @NonNull List<Recipe> getRecipes() {
    return recipes; // Already unmodifiable from List.copyOf()
  }

  @Override
  public Optional<Recipe> findRecipeById(String recipeId) {
    return recipes.stream().filter(r -> r.getId().equals(recipeId)).findFirst();
  }

  @Override
  public boolean containsRecipe(String recipeId) {
    return recipes.stream().anyMatch(r -> r.getId().equals(recipeId));
  }

  /**
   * Returns a new personal collection with the given recipe added.
   *
   * @param recipe the recipe to add
   * @return a new PersonalCollection with the recipe added
   * @throws IllegalArgumentException if a recipe with the same ID already exists
   */
  @Override
  public PersonalCollection addRecipe(Recipe recipe) {
    if (containsRecipe(recipe.getId())) {
      throw new IllegalArgumentException(
          "Recipe with ID '" + recipe.getId() + "' already exists in this collection");
    }
    List<Recipe> newRecipes = new ArrayList<>(recipes);
    newRecipes.add(recipe);
    return new PersonalCollectionImpl(id, title, newRecipes, description, notes);
  }

  /**
   * Returns a new personal collection with the specified recipe removed.
   *
   * @param recipeId the ID of the recipe to remove
   * @return a new PersonalCollection with the recipe removed
   * @throws IllegalArgumentException if no recipe with the given ID exists
   */
  @Override
  public PersonalCollection removeRecipe(String recipeId) {
    if (!containsRecipe(recipeId)) {
      throw new IllegalArgumentException(
          "No recipe with ID '" + recipeId + "' exists in this collection");
    }
    List<Recipe> newRecipes = recipes.stream().filter(r -> !r.getId().equals(recipeId)).toList();
    return new PersonalCollectionImpl(id, title, newRecipes, description, notes);
  }

  @Override
  public Optional<String> getDescription() {
    return Optional.ofNullable(description);
  }

  @Override
  public Optional<String> getNotes() {
    return Optional.ofNullable(notes);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof PersonalCollectionImpl that)) {
      return false;
    }
    return id.equals(that.id)
        && title.equals(that.title)
        && Objects.equals(description, that.description)
        && Objects.equals(notes, that.notes)
        && recipes.equals(that.recipes);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, title, description, notes, recipes);
  }

  @Override
  public String toString() {
    return "PersonalCollectionImpl{"
        + "id='"
        + id
        + '\''
        + ", title='"
        + title
        + '\''
        + ", description="
        + getDescription().orElse("(none)")
        + ", recipes="
        + recipes.size()
        + " recipes"
        + '}';
  }

  /** Builder for creating {@link PersonalCollectionImpl} instances. */
  public static final class Builder {

    private @Nullable String id;
    private @Nullable String title;
    private List<Recipe> recipes = List.of();
    private @Nullable String description;
    private @Nullable String notes;

    /** Sets the unique identifier. */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Sets the title (required).
     *
     * @throws IllegalArgumentException if title is blank
     */
    public Builder title(String title) {
      if (title.isBlank()) {
        throw new IllegalArgumentException("title must not be blank");
      }
      this.title = title;
      return this;
    }

    /**
     * Sets the list of recipes.
     *
     * @throws IllegalArgumentException if the list contains duplicate recipe IDs
     */
    public Builder recipes(List<Recipe> recipes) {
      Set<String> seenIds = new HashSet<>();
      for (Recipe recipe : recipes) {
        if (!seenIds.add(recipe.getId())) {
          throw new IllegalArgumentException(
              "Duplicate recipe ID: '" + recipe.getId() + "' in recipes list");
        }
      }
      this.recipes = List.copyOf(recipes);
      return this;
    }

    /** Sets the description. */
    public Builder description(String description) {
      this.description = description;
      return this;
    }

    /** Sets the notes. */
    public Builder notes(String notes) {
      this.notes = notes;
      return this;
    }

    /**
     * Builds the PersonalCollectionImpl instance.
     *
     * @throws IllegalStateException if required field (title) is not set
     */
    public PersonalCollectionImpl build() {
      if (title == null) {
        throw new IllegalStateException("title is required but was not set");
      }
      return new PersonalCollectionImpl(id, title, recipes, description, notes);
    }
  }
}
