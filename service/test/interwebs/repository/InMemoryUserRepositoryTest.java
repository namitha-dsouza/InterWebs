package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.User;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.testsupport.TestSeedData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

@DisplayName("InMemoryUserRepository (task B5)")
class InMemoryUserRepositoryTest {

    private TestSeedData seed;
    private UserRepository users;

    @BeforeEach
    void setUp() {
        seed = new TestSeedData();
        users = new InMemoryUserRepository(seed);
    }

    @Test
    @DisplayName("findAll lists every seed user in seed order")
    void findAllInSeedOrder() {
        assertEquals(List.of(seed.alice, seed.bob, seed.carol, seed.dave), users.findAll());
    }

    @Test
    @DisplayName("findAll returns a copy: changing it does not change storage")
    void findAllIsACopy() {
        users.findAll().clear();

        assertEquals(4, users.findAll().size());
    }

    @Test
    @DisplayName("findByUsername returns the user")
    void findByUsername() throws UserNotFoundException {
        assertSame(seed.bob, users.findByUsername("bob"));
    }

    @Test
    @DisplayName("findByUsername ignores case and surrounding spaces")
    void findIgnoresCaseAndSpaces() throws UserNotFoundException {
        assertSame(seed.alice, users.findByUsername("ALICE"));
        assertSame(seed.alice, users.findByUsername("  Alice  "));
    }

    @Test
    @DisplayName("an unknown username throws UserNotFoundException with a readable message")
    void unknownUser() {
        UserNotFoundException e = assertThrows(UserNotFoundException.class, () -> users.findByUsername("nobody"));

        assertEquals("No user called @nobody exists.", e.getMessage());
    }

    @Test
    @DisplayName("a null or empty username is 'not found', not a crash")
    void nullAndEmptyUsername() {
        assertThrows(UserNotFoundException.class, () -> users.findByUsername(null));
        assertThrows(UserNotFoundException.class, () -> users.findByUsername(""));
        assertThrows(UserNotFoundException.class, () -> users.findByUsername("   "));
    }

    @Test
    @DisplayName("exists is true for seed users (any case) and false otherwise")
    void exists() {
        assertTrue(users.exists("alice"));
        assertTrue(users.exists(" ALICE "));
        assertFalse(users.exists("nobody"));
        assertFalse(users.exists(null));
        assertFalse(users.exists(""));
    }

    @Test
    @DisplayName("needs seed data")
    void rejectsNullSeed() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryUserRepository(null));
    }

    @Test
    @DisplayName("a user kept in the repository is the same user the seed holds")
    void keepsSeedUsers() throws UserNotFoundException {
        User found = users.findByUsername("carol");

        assertEquals(seed.carol, found);
    }
}
