package app.cookyourbooks.adapters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.jspecify.annotations.NonNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.repository.RecipeRepository;
import app.cookyourbooks.repository.RepositoryException;

/**
 * JSON file-based implementation of {@link RecipeRepository}.
 *
 * <p>Each recipe is stored as {@code {id}.json} in the storage directory.
 *
 * @see RecipeRepository
 */
public class JsonRecipeRepository implements RecipeRepository {

  /** Pre-configured ObjectMapper for JSON serialization. */
  protected final ObjectMapper objectMapper;

  private final Path storageDirectory;

  /**
   * Constructs a new JSON recipe repository.
   *
   * @param storageDirectory the directory where recipe JSON files will be stored
   * @throws RepositoryException if the directory cannot be created or path is not a directory
   */
  public JsonRecipeRepository(@NonNull Path storageDirectory) {
    this.objectMapper = createObjectMapper();
    this.storageDirectory = storageDirectory;
    try {
      Files.createDirectories(storageDirectory);
    } catch (IOException e) {
      throw new RepositoryException("Failed to create storage directory: " + storageDirectory, e);
    }
    if (!Files.isDirectory(storageDirectory)) {
      throw new RepositoryException("Path is not a directory: " + storageDirectory);
    }
  }

  private static ObjectMapper createObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new Jdk8Module());
    mapper.registerModule(new JavaTimeModule());
    return mapper;
  }

  @Override
  public void save(Recipe recipe) {
    Path file = storageDirectory.resolve(recipe.getId() + ".json");
    try {
      objectMapper.writeValue(file.toFile(), recipe);
    } catch (IOException e) {
      throw new RepositoryException("Failed to save recipe: " + recipe.getId(), e);
    }
  }

  @Override
  public Optional<Recipe> findById(String id) {
    Path file = storageDirectory.resolve(id + ".json");
    if (!Files.exists(file)) {
      return Optional.empty();
    }
    try {
      return Optional.of(objectMapper.readValue(file.toFile(), Recipe.class));
    } catch (IOException e) {
      throw new RepositoryException("Failed to read recipe: " + id, e);
    }
  }

  @Override
  public Optional<Recipe> findByTitle(String title) {
    return findAll().stream().filter(r -> r.getTitle().equalsIgnoreCase(title)).findFirst();
  }

  @Override
  public List<Recipe> findAllByTitle(String title) {
    return findAll().stream().filter(r -> r.getTitle().equalsIgnoreCase(title)).toList();
  }

  @Override
  public List<Recipe> findAll() {
    try (Stream<Path> files = Files.list(storageDirectory)) {
      List<Recipe> recipes = new ArrayList<>();
      for (Path file : files.filter(p -> p.toString().endsWith(".json")).toList()) {
        try {
          recipes.add(objectMapper.readValue(file.toFile(), Recipe.class));
        } catch (IOException e) {
          throw new RepositoryException("Failed to read recipe file: " + file, e);
        }
      }
      return recipes;
    } catch (IOException e) {
      throw new RepositoryException("Failed to list recipe files", e);
    }
  }

  @Override
  public void delete(String id) {
    Path file = storageDirectory.resolve(id + ".json");
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      throw new RepositoryException("Failed to delete recipe: " + id, e);
    }
  }
}
