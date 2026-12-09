package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.Post;
import interwebs.model.User;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.seed.SeedData;
import interwebs.testsupport.TestSeedData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The tests EVERY PostRepository must pass, whatever the storage behind it.
 *
 * Subclasses only say which implementation to create; all the tests below are
 * inherited and run once per implementation. This is the Liskov Substitution
 * Principle (Lecture 07) written as a test: if the file repository passes the
 * same tests as the in-memory one, the service can swap them without noticing.
 */
public abstract class PostRepositoryContractTest {

    protected TestSeedData seed;
    protected UserRepository users;
    protected PostRepository posts;

    /** The one thing a subclass must provide: the repository under test, loaded with the seed. */
    protected abstract PostRepository createPostRepository(SeedData seed, UserRepository users);

    @BeforeEach
    void createRepositories() {
        seed = new TestSeedData();
        users = new InMemoryUserRepository(seed);
        posts = createPostRepository(seed, users);
    }

    protected static List<String> texts(List<Post> list) {
        return list.stream().map(Post::getText).collect(Collectors.toList());
    }

    @Test
    @DisplayName("starts with the seed posts, newest first")
    void findAllReturnsSeedPostsNewestFirst() {
        assertEquals(List.of("bob 2", "carol 1", "alice 2", "bob 1", "alice 1"), texts(posts.findAll()));
    }

    @Test
    @DisplayName("findByAuthor returns only that author's posts, newest first")
    void findByAuthor() {
        assertEquals(List.of("alice 2", "alice 1"), texts(posts.findByAuthor(seed.alice)));
        assertEquals(List.of("carol 1"), texts(posts.findByAuthor(seed.carol)));
    }

    @Test
    @DisplayName("findByAuthor is empty for a user with no posts")
    void findByAuthorWithNoPosts() {
        assertTrue(posts.findByAuthor(seed.dave).isEmpty());
    }

    @Test
    @DisplayName("findByAuthors combines several authors into one newest-first list (the feed)")
    void findByAuthors() {
        List<Post> feed = posts.findByAuthors(List.of(seed.alice, seed.carol));

        assertEquals(List.of("carol 1", "alice 2", "alice 1"), texts(feed));
    }

    @Test
    @DisplayName("findByAuthors with no authors gives an empty feed, not an error")
    void findByAuthorsWithNoAuthors() {
        assertTrue(posts.findByAuthors(new ArrayList<User>()).isEmpty());
        assertTrue(posts.findByAuthors(null).isEmpty());
    }

    @Test
    @DisplayName("findByAuthors does not repeat posts if an author is listed twice")
    void findByAuthorsIgnoresDuplicates() {
        assertEquals(List.of("bob 2", "bob 1"), texts(posts.findByAuthors(List.of(seed.bob, seed.bob))));
    }

    @Test
    @DisplayName("findByAuthors ignores authors who have no posts")
    void findByAuthorsWithQuietAuthor() {
        assertEquals(List.of("bob 2", "bob 1"), texts(posts.findByAuthors(List.of(seed.bob, seed.dave))));
    }

    @Test
    @DisplayName("a saved post is stored and shown first")
    void saveAddsPost() {
        posts.save(new Post(seed.dave, "dave 1", TestSeedData.BASE_TIME.plusDays(1)));

        assertEquals("dave 1", posts.findAll().get(0).getText());
        assertEquals(6, posts.findAll().size());
        assertEquals(List.of("dave 1"), texts(posts.findByAuthor(seed.dave)));
    }

    @Test
    @DisplayName("saving the same post twice stores it once")
    void saveTwiceStoresOnce() {
        Post post = new Post(seed.dave, "dave 1", TestSeedData.BASE_TIME.plusDays(1));

        posts.save(post);
        posts.save(post);

        assertEquals(6, posts.findAll().size());
    }

    @Test
    @DisplayName("saving null is refused")
    void saveNullRefused() {
        assertThrows(IllegalArgumentException.class, () -> posts.save(null));
    }

    @Test
    @DisplayName("posts with the same time are ordered by ID: the later-created post is first")
    void sameTimestampOrderedById() {
        LocalDateTime sameTime = TestSeedData.BASE_TIME.plusDays(2);
        Post created1st = new Post(seed.dave, "created first", sameTime);
        Post created2nd = new Post(seed.dave, "created second", sameTime);
        posts.save(created1st);
        posts.save(created2nd);

        assertEquals(List.of("created second", "created first"), texts(posts.findByAuthor(seed.dave)));
    }

    @Test
    @DisplayName("a post made right now is newer than all the seed posts")
    void postMadeNowIsNewest() {
        posts.save(new Post(seed.dave, "just now"));

        assertEquals("just now", posts.findAll().get(0).getText());
    }

    @Test
    @DisplayName("returned lists are copies: changing one does not change storage")
    void returnedListsAreCopies() {
        posts.findAll().clear();
        posts.findByAuthor(seed.alice).clear();
        posts.findByAuthors(List.of(seed.alice)).clear();

        assertEquals(5, posts.findAll().size());
        assertEquals(2, posts.findByAuthor(seed.alice).size());
    }
}
