package interwebs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@DisplayName("Post (task B1)")
class PostTest {

    private final User alice = new User("alice", "Alice Byrne");
    private final LocalDateTime noon = LocalDateTime.of(2026, 12, 1, 12, 0);

    @Test
    @DisplayName("holds author, text and timestamp")
    void storesValues() {
        Post post = new Post(alice, "hello", noon);

        assertSame(alice, post.getAuthor());
        assertEquals("hello", post.getText());
        assertEquals(noon, post.getTimestamp());
    }

    @Test
    @DisplayName("the short constructor stamps the post with the current time")
    void shortConstructorUsesNow() {
        LocalDateTime before = LocalDateTime.now();
        Post post = new Post(alice, "hello");
        LocalDateTime after = LocalDateTime.now();

        assertTrue(!post.getTimestamp().isBefore(before) && !post.getTimestamp().isAfter(after),
                "timestamp should be between the two clock readings");
    }

    @Test
    @DisplayName("rejects a null author, text or timestamp")
    void rejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> new Post(null, "hello", noon));
        assertThrows(IllegalArgumentException.class, () -> new Post(alice, null, noon));
        assertThrows(IllegalArgumentException.class, () -> new Post(alice, "hello", null));
    }

    @Test
    @DisplayName("does NOT enforce the 250 character limit - that is the validator's job (SRP)")
    void doesNotValidateLength() {
        String longText = "x".repeat(300);

        assertEquals(300, new Post(alice, longText, noon).getText().length());
    }

    @Test
    @DisplayName("every post gets a new, higher ID")
    void idsIncrease() {
        Post first = new Post(alice, "one", noon);
        Post second = new Post(alice, "two", noon);

        assertTrue(second.getId() > first.getId());
    }

    @Test
    @DisplayName("IDs stay unique when posts are created from several threads at once")
    void idsAreUniqueAcrossThreads() throws InterruptedException {
        int threadCount = 4;
        int postsPerThread = 250;
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < threadCount; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < postsPerThread; i++) {
                    ids.add(new Post(alice, "x", noon).getId());
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        assertEquals(threadCount * postsPerThread, ids.size());
    }

    @Test
    @DisplayName("two posts are equal only if they have the same ID, not the same text")
    void equalsUsesId() {
        Post first = new Post(alice, "same text", noon);
        Post second = new Post(alice, "same text", noon);

        assertNotEquals(first, second);
        assertEquals(first, first);
        assertEquals(first.hashCode(), first.hashCode());
        assertNotEquals(null, first);
    }

    @Test
    @DisplayName("NEWEST_FIRST sorts by time, newest first")
    void newestFirstSortsByTime() {
        Post oldest = new Post(alice, "oldest", noon);
        Post middle = new Post(alice, "middle", noon.plusHours(1));
        Post newest = new Post(alice, "newest", noon.plusHours(2));
        List<Post> posts = new ArrayList<>(List.of(middle, newest, oldest));

        posts.sort(Post.NEWEST_FIRST);

        assertEquals(List.of(newest, middle, oldest), posts);
    }

    @Test
    @DisplayName("NEWEST_FIRST breaks a time tie with the ID: the later-created post comes first")
    void newestFirstBreaksTiesById() {
        Post created1st = new Post(alice, "first", noon);
        Post created2nd = new Post(alice, "second", noon);
        List<Post> posts = new ArrayList<>(List.of(created1st, created2nd));

        posts.sort(Post.NEWEST_FIRST);
        assertEquals(List.of(created2nd, created1st), posts);

        Collections.reverse(posts);
        posts.sort(Post.NEWEST_FIRST);
        assertEquals(List.of(created2nd, created1st), posts, "result must not depend on the starting order");
    }

    @Test
    @DisplayName("toString shows the time, the author and the text")
    void toStringFormat() {
        String text = new Post(alice, "hello there", noon).toString();

        assertTrue(text.startsWith("["), text);
        assertTrue(text.contains("12:00"), text);
        assertTrue(text.endsWith("Alice Byrne (@alice): hello there"), text);
    }
}
