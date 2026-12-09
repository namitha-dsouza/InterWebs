package interwebs.seed;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;
import interwebs.validation.PostValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Checks the real seed data against the brief's rules (task B3 / acceptance criteria). */
@DisplayName("HardCodedSeedData (task B3)")
class HardCodedSeedDataTest {

    private SeedData seed;

    @BeforeEach
    void setUp() {
        seed = new HardCodedSeedData();
    }

    @Test
    @DisplayName("has fewer than 10 users, as the brief allows")
    void fewerThanTenUsers() {
        assertTrue(seed.getUsers().size() >= 3 && seed.getUsers().size() < 10,
                "user count was " + seed.getUsers().size());
    }

    @Test
    @DisplayName("usernames are unique")
    void usernamesUnique() {
        Set<String> names = new HashSet<>();
        for (User user : seed.getUsers()) {
            assertTrue(names.add(user.getUsername()), "duplicate username " + user.getUsername());
        }
    }

    @Test
    @DisplayName("every user follows at least two other users (acceptance criterion B)")
    void everyoneFollowsAtLeastTwo() {
        for (User user : seed.getUsers()) {
            long count = seed.getFollows().stream().filter(f -> f.getFollower().equals(user)).count();
            assertTrue(count >= 2, user + " follows only " + count);
        }
    }

    @Test
    @DisplayName("follows only link users that exist, and nobody follows themselves")
    void followsAreConsistent() {
        List<User> users = seed.getUsers();
        Set<Follow> seen = new HashSet<>();
        for (Follow follow : seed.getFollows()) {
            assertTrue(users.contains(follow.getFollower()), "unknown follower " + follow);
            assertTrue(users.contains(follow.getPoster()), "unknown poster " + follow);
            assertFalse(follow.getFollower().equals(follow.getPoster()), "self follow " + follow);
            assertTrue(seen.add(follow), "duplicate follow " + follow);
        }
    }

    @Test
    @DisplayName("every user has at least one post, written by a user that exists")
    void everyoneHasPosts() {
        for (User user : seed.getUsers()) {
            assertTrue(seed.getPosts().stream().anyMatch(p -> p.getAuthor().equals(user)),
                    user + " has no posts");
        }
        for (Post post : seed.getPosts()) {
            assertTrue(seed.getUsers().contains(post.getAuthor()), "unknown author " + post);
        }
    }

    @Test
    @DisplayName("every seed post passes the post rules (250 characters, no banned words)")
    void seedPostsAreValid() {
        PostValidator validator = PostValidator.createDefault();
        for (Post post : seed.getPosts()) {
            assertDoesNotThrow(() -> validator.validate(post.getText()), post.getText());
        }
    }

    @Test
    @DisplayName("the lists cannot be changed by callers")
    void listsAreReadOnly() {
        boolean threw = false;
        try {
            seed.getUsers().clear();
        } catch (UnsupportedOperationException e) {
            threw = true;
        }
        assertTrue(threw, "getUsers() should be unmodifiable");
        assertEquals(seed.getUsers().size(), new HardCodedSeedData().getUsers().size());
    }
}
