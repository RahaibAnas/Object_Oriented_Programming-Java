package storage;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface defining standard CRUD operations.
 * Demonstrates OOP Generics, Abstraction, and the Repository Pattern.
 *
 * @param <T>  Domain entity type (must be Serializable)
 * @param <ID> Primary identifier type (e.g., String)
 */
public interface IRepository<T extends Serializable, ID> {

    /**
     * Saves a new entity or updates an existing entity in memory and on disk.
     *
     * @param entity the entity to save
     * @return true if successfully persisted
     */
    boolean save(T entity);

    /**
     * Finds an entity by its unique ID.
     *
     * @param id the entity's primary key
     * @return Optional containing the entity if found, or empty Optional
     */
    Optional<T> findById(ID id);

    /**
     * Retrieves all entities currently in storage.
     *
     * @return unmodifiable list of all entities
     */
    List<T> findAll();

    /**
     * Updates an existing entity.
     *
     * @param entity the entity with updated fields
     * @return true if updated and persisted, false if entity not found
     */
    boolean update(T entity);

    /**
     * Deletes an entity by its unique ID.
     *
     * @param id primary key of the entity to remove
     * @return true if deleted and persisted, false if not found
     */
    boolean deleteById(ID id);

    /**
     * Checks if an entity exists with the specified ID.
     *
     * @param id primary key
     * @return true if entity exists
     */
    boolean existsById(ID id);

    /**
     * Returns the total count of stored entities.
     *
     * @return entity count
     */
    int count();

    /**
     * Reloads all records from disk storage, re-synchronizing in-memory cache.
     */
    void reload();
}