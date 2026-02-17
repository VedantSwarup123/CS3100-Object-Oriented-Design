package app.cookyourbooks.adapters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.jspecify.annotations.NonNull;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.repository.RecipeCollectionRepository;
import app.cookyourbooks.repository.RepositoryException;

/**
 * JSON file-based implementation of {@link RecipeCollectionRepository}.
 *
 * <p>Each collection is stored as {@code {id}.json} in the storage directory. Polymorphic type
 * preservation is handled by Jackson annotations on the {@link RecipeCollection} interface.
 *
 * @see RecipeCollectionRepository
 */
public class JsonRecipeCollectionRepository implements RecipeCollectionRepository {

  private final Path storageDirectory;
  private final ObjectMapper objectMapper;

  /**
   * Constructs a new JSON recipe collection repository.
   *
   * @param storageDirectory the directory where collection JSON files will be stored
   * @throws RepositoryException if the directory cannot be created or path is not a directory
   */
  public JsonRecipeCollectionRepository(@NonNull Path storageDirectory) {
    this.storageDirectory = storageDirectory;
    this.objectMapper = createObjectMapper();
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
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    return mapper;
  }

  @Override
  public void save(RecipeCollection collection) {
    Path file = storageDirectory.resolve(collection.getId() + ".json");
    try {
      objectMapper.writeValue(file.toFile(), collection);
    } catch (IOException e) {
      throw new RepositoryException("Failed to save collection: " + collection.getId(), e);
    }
  }

  @Override
  public Optional<RecipeCollection> findById(String id) {
    Path file = storageDirectory.resolve(id + ".json");
    if (!Files.exists(file)) {
      return Optional.empty();
    }
    try {
      return Optional.of(objectMapper.readValue(file.toFile(), RecipeCollection.class));
    } catch (IOException e) {
      throw new RepositoryException("Failed to read collection: " + id, e);
    }
  }

  @Override
  public Optional<RecipeCollection> findByTitle(String title) {
    return findAll().stream().filter(c -> c.getTitle().equalsIgnoreCase(title)).findFirst();
  }

  @Override
  public List<RecipeCollection> findAllByTitle(String title) {
    return findAll().stream().filter(c -> c.getTitle().equalsIgnoreCase(title)).toList();
  }

  @Override
  public List<RecipeCollection> findAll() {
    try (Stream<Path> files = Files.list(storageDirectory)) {
      List<RecipeCollection> collections = new ArrayList<>();
      for (Path file : files.filter(p -> p.toString().endsWith(".json")).toList()) {
        try {
          collections.add(objectMapper.readValue(file.toFile(), RecipeCollection.class));
        } catch (IOException e) {
          throw new RepositoryException("Failed to read collection file: " + file, e);
        }
      }
      return collections;
    } catch (IOException e) {
      throw new RepositoryException("Failed to list collection files", e);
    }
  }

  @Override
  public void delete(String id) {
    Path file = storageDirectory.resolve(id + ".json");
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      throw new RepositoryException("Failed to delete collection: " + id, e);
    }
  }
}
