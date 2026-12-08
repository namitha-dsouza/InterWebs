package interwebs.repository;

/**
 * Where the service keeps its data. Passed to RepositoryFactory.
 *
 *   MEMORY - new posts and follows are lost when the service stops (meets the brief)
 *   FILE   - new posts and follows are saved in the data folder (bonus, task B9)
 */
public enum StorageMode {
    MEMORY,
    FILE
}
