package app.cookyourbooks.model;

import java.net.URI;
import java.time.LocalDate;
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
 * Implementation of the {@link WebCollection} interface representing recipes imported from a
 * website.
 *
 * <p><strong>Immutability:</strong> This class is immutable. All fields are final, and the recipes
 * list is defensively copied via {@link java.util.List#copyOf(java.util.Collection)}. Methods like
 * {@link #addRecipe} and {@link #removeRecipe} return new instances rather than modifying the
 * current object.
 *
 * <p><strong>Builder Pattern:</strong> Use {@link #builder()} to create instances. The builder
 * validates that required fields (title and sourceUrl) are set and that optional string fields
 * treat blank strings as absent.
 *
 * <p><strong>Jackson Serialization:</strong> The {@code @JsonCreator} annotation on the private
 * constructor enables JSON deserialization. Polymorphic type handling is configured on the {@link
 * RecipeCollection} interface.
 *
 * @see WebCollection
 * @see RecipeCollection
 */
public final class WebCollectionImpl implements WebCollection {

  private final String id;
  private final String title;
  private final List<Recipe> recipes;
  private final URI sourceUrl;
  private final @Nullable LocalDate dateAccessed;
  private final @Nullable String siteName;

  /**
   * Private constructor used by the Builder and Jackson deserialization.
   *
   * @param id the unique identifier (auto-generated if null)
   * @param title the collection title
   * @param recipes the list of recipes
   * @param sourceUrl the source URL (required)
   * @param dateAccessed optional date accessed
   * @param siteName optional site name
   */
  @JsonCreator
  private WebCollectionImpl(
      @JsonProperty("id") @Nullable String id,
      @JsonProperty("title") String title,
      @JsonProperty("recipes") List<Recipe> recipes,
      @JsonProperty("sourceUrl") URI sourceUrl,
      @JsonProperty("dateAccessed") @Nullable LocalDate dateAccessed,
      @JsonProperty("siteName") @Nullable String siteName) {
    this.id = (id != null) ? id : UUID.randomUUID().toString();
    this.title = title;
    this.recipes = List.copyOf(recipes);
    this.sourceUrl = sourceUrl;
    this.dateAccessed = dateAccessed;
    this.siteName = isBlank(siteName) ? null : siteName;
  }

  private static boolean isBlank(@Nullable String s) {
    return s == null || s.isBlank();
  }

  /** Returns a new builder for creating {@link WebCollectionImpl} instances. */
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
   * Returns {@link SourceType#WEBSITE} since this is a web-imported collection.
   *
   * @return always returns WEBSITE
   */
  @Override
  public @NonNull SourceType getSourceType() {
    return SourceType.WEBSITE;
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
   * Returns a new web collection with the given recipe added.
   *
   * @param recipe the recipe to add
   * @return a new WebCollection with the recipe added
   * @throws IllegalArgumentException if a recipe with the same ID already exists
   */
  @Override
  public WebCollection addRecipe(Recipe recipe) {
    if (containsRecipe(recipe.getId())) {
      throw new IllegalArgumentException(
          "Recipe with ID '" + recipe.getId() + "' already exists in this collection");
    }
    List<Recipe> newRecipes = new ArrayList<>(recipes);
    newRecipes.add(recipe);
    return new WebCollectionImpl(id, title, newRecipes, sourceUrl, dateAccessed, siteName);
  }

  /**
   * Returns a new web collection with the specified recipe removed.
   *
   * @param recipeId the ID of the recipe to remove
   * @return a new WebCollection with the recipe removed
   * @throws IllegalArgumentException if no recipe with the given ID exists
   */
  @Override
  public WebCollection removeRecipe(String recipeId) {
    if (!containsRecipe(recipeId)) {
      throw new IllegalArgumentException(
          "No recipe with ID '" + recipeId + "' exists in this collection");
    }
    List<Recipe> newRecipes = recipes.stream().filter(r -> !r.getId().equals(recipeId)).toList();
    return new WebCollectionImpl(id, title, newRecipes, sourceUrl, dateAccessed, siteName);
  }

  @Override
  public URI getSourceUrl() {
    return sourceUrl;
  }

  @Override
  public Optional<LocalDate> getDateAccessed() {
    return Optional.ofNullable(dateAccessed);
  }

  @Override
  public Optional<String> getSiteName() {
    return Optional.ofNullable(siteName);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof WebCollectionImpl that)) {
      return false;
    }
    return id.equals(that.id)
        && title.equals(that.title)
        && sourceUrl.equals(that.sourceUrl)
        && Objects.equals(dateAccessed, that.dateAccessed)
        && Objects.equals(siteName, that.siteName)
        && recipes.equals(that.recipes);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, title, sourceUrl, dateAccessed, siteName, recipes);
  }

  @Override
  public String toString() {
    return "WebCollectionImpl{"
        + "id='"
        + id
        + '\''
        + ", title='"
        + title
        + '\''
        + ", sourceUrl="
        + sourceUrl
        + ", recipes="
        + recipes.size()
        + " recipes"
        + '}';
  }

  /** Builder for creating {@link WebCollectionImpl} instances. */
  public static final class Builder {

    private @Nullable String id;
    private @Nullable String title;
    private List<Recipe> recipes = List.of();
    private @Nullable URI sourceUrl;
    private @Nullable LocalDate dateAccessed;
    private @Nullable String siteName;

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

    /** Sets the source URL (required). */
    public Builder sourceUrl(URI sourceUrl) {
      this.sourceUrl = sourceUrl;
      return this;
    }

    /** Sets the date accessed. */
    public Builder dateAccessed(LocalDate dateAccessed) {
      this.dateAccessed = dateAccessed;
      return this;
    }

    /** Sets the site name. */
    public Builder siteName(String siteName) {
      this.siteName = siteName;
      return this;
    }

    /**
     * Builds the WebCollectionImpl instance.
     *
     * @throws IllegalStateException if required fields (title, sourceUrl) are not set
     */
    public WebCollectionImpl build() {
      if (title == null) {
        throw new IllegalStateException("title is required but was not set");
      }
      if (sourceUrl == null) {
        throw new IllegalStateException("sourceUrl is required but was not set");
      }
      return new WebCollectionImpl(id, title, recipes, sourceUrl, dateAccessed, siteName);
    }
  }
}
