package interwebs.repository;

import interwebs.repository.file.FileFollowRepository;
import interwebs.repository.file.FilePostRepository;
import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.seed.SeedData;

import java.nio.file.Path;

/**
 * Builds the three repositories for the chosen StorageMode (task B9).
 *
 * This is the Simple Factory from Lecture 04 (SimplePizzaFactory): the rest of
 * the service asks the factory for repositories and only ever sees the
 * interfaces. Choosing memory or file storage is one argument in one place:
 *
 *     RepositoryFactory factory = new RepositoryFactory(seed, StorageMode.FILE, Path.of("data"));
 *
 * Nothing else in the service changes (Open/Closed Principle).
 *
 * Users are always hard-coded (no sign-up), so they stay in memory in both modes.
 */
public class RepositoryFactory {

    private final UserRepository users;
    private final PostRepository posts;
    private final FollowRepository follows;

    /**
     * @param seed       the starting users, follows and posts
     * @param mode       MEMORY or FILE
     * @param dataFolder where FILE mode keeps posts.txt and follows.txt (ignored for MEMORY)
     */
    public RepositoryFactory(SeedData seed, StorageMode mode, Path dataFolder) {
        if (seed == null || mode == null) {
            throw new IllegalArgumentException("RepositoryFactory: seed and mode cannot be null");
        }
        users = new InMemoryUserRepository(seed);

        if (mode == StorageMode.FILE) {
            if (dataFolder == null) {
                throw new IllegalArgumentException("RepositoryFactory: FILE mode needs a data folder");
            }
            posts = new FilePostRepository(new InMemoryPostRepository(seed), users,
                                           dataFolder.resolve("posts.txt"));
            follows = new FileFollowRepository(new InMemoryFollowRepository(seed), users,
                                               dataFolder.resolve("follows.txt"));
        } else {
            posts = new InMemoryPostRepository(seed);
            follows = new InMemoryFollowRepository(seed);
        }
    }

    public UserRepository getUserRepository() {
        return users;
    }

    public PostRepository getPostRepository() {
        return posts;
    }

    public FollowRepository getFollowRepository() {
        return follows;
    }
}
