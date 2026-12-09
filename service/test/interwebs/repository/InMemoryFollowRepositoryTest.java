package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertThrows;

import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.seed.SeedData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InMemoryFollowRepository (task B5)")
class InMemoryFollowRepositoryTest extends FollowRepositoryContractTest {

    @Override
    protected FollowRepository createFollowRepository(SeedData seed, UserRepository users) {
        return new InMemoryFollowRepository(seed);
    }

    @Test
    @DisplayName("needs seed data")
    void rejectsNullSeed() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryFollowRepository(null));
    }
}
