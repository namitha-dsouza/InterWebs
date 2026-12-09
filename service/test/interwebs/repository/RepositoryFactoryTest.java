package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.Post;
import interwebs.repository.file.FileFollowRepository;
import interwebs.repository.file.FilePostRepository;
import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.testsupport.TestSeedData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

@DisplayName("RepositoryFactory (task B9)")
class RepositoryFactoryTest {

    @TempDir
    Path folder;

    @Test
    @DisplayName("MEMORY mode builds the in-memory repositories (the data folder is ignored)")
    void memoryMode() {
        RepositoryFactory factory = new RepositoryFactory(new TestSeedData(), StorageMode.MEMORY, null);

        assertTrue(factory.getUserRepository() instanceof InMemoryUserRepository);
        assertTrue(factory.getPostRepository() instanceof InMemoryPostRepository);
        assertTrue(factory.getFollowRepository() instanceof InMemoryFollowRepository);
    }

    @Test
    @DisplayName("FILE mode builds the file repositories; users stay in memory")
    void fileMode() {
        RepositoryFactory factory = new RepositoryFactory(new TestSeedData(), StorageMode.FILE, folder);

        assertTrue(factory.getUserRepository() instanceof InMemoryUserRepository);
        assertTrue(factory.getPostRepository() instanceof FilePostRepository);
        assertTrue(factory.getFollowRepository() instanceof FileFollowRepository);
    }

    @Test
    @DisplayName("both modes load the seed data")
    void bothModesLoadSeed() {
        for (StorageMode mode : StorageMode.values()) {
            RepositoryFactory factory = new RepositoryFactory(new TestSeedData(), mode, folder.resolve(mode.name()));

            assertEquals(4, factory.getUserRepository().findAll().size(), mode.toString());
            assertEquals(5, factory.getPostRepository().findAll().size(), mode.toString());
        }
    }

    @Test
    @DisplayName("FILE mode keeps new posts between two factories (a restart)")
    void fileModePersists() {
        TestSeedData seed = new TestSeedData();
        RepositoryFactory first = new RepositoryFactory(seed, StorageMode.FILE, folder);
        first.getPostRepository().save(new Post(seed.dave, "saved",
                LocalDateTime.of(2020, 1, 2, 12, 0, 0)));

        RepositoryFactory second = new RepositoryFactory(new TestSeedData(), StorageMode.FILE, folder);

        assertEquals(6, second.getPostRepository().findAll().size());
    }

    @Test
    @DisplayName("MEMORY mode does not keep anything between two factories")
    void memoryModeForgets() {
        TestSeedData seed = new TestSeedData();
        new RepositoryFactory(seed, StorageMode.MEMORY, folder).getPostRepository()
                .save(new Post(seed.dave, "gone", LocalDateTime.of(2020, 1, 2, 12, 0, 0)));

        RepositoryFactory second = new RepositoryFactory(new TestSeedData(), StorageMode.MEMORY, folder);

        assertEquals(5, second.getPostRepository().findAll().size());
    }

    @Test
    @DisplayName("refuses a null seed or mode, and FILE mode without a folder")
    void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryFactory(null, StorageMode.MEMORY, folder));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryFactory(new TestSeedData(), null, folder));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryFactory(new TestSeedData(), StorageMode.FILE, null));
    }
}
