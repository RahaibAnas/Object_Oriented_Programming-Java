package model;

/**
 * Interface representing any domain entity that can be matched against a search
 * query.
 */
public interface Searchable {

    /**
     * Checks if this entity matches the given keyword search query.
     *
     * @param query case-insensitive search keyword
     * @return true if the entity contains matching text in any searchable field
     */
    boolean matchesQuery(String query);
}