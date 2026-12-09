package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertThrows;

import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.seed.SeedData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InMemoryPostRepository (task B5)")
class InMemoryPostRepositoryTest extends PostRepositoryContractTest {

    @Override
    protected PostRepository createPostRepository(SeedData seed, UserRepository users) {
        return new InMemoryPostRepository(seed);
    }

    @Test
    @DisplayName("needs seed data")
    void rejectsNullSeed() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryPostRepository(null));
    }
}
