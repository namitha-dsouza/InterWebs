package interwebs.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A text-only message posted by a user.
 *
 * Responsibility (SRP): hold one post's data - who wrote it, what it says and when.
 *
 * Note: this class does NOT check the 250-character limit. That rule lives in
 * the post validation chain (task B2), so new rules (e.g. banned words) can be
 * added without changing this class (Open/Closed Principle).
 *
 * A Post never changes after it is created (no editing in our app).
 */
public class Post {

    /**
     * Global ID generator (a use of static from Lecture 04).
     * AtomicLong instead of a plain long so IDs stay unique when the mobile
     * and web apps post at the same time.
     */
    private static final AtomicLong nextId = new AtomicLong(1);

    /** Sorts a list of posts newest first - this is the order the feed shows. */
    public static final Comparator<Post> NEWEST_FIRST =
            Comparator.comparing(Post::getTimestamp)
                      .thenComparing(Post::getId)
                      .reversed();

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM HH:mm");

    private final long id;
    private final User author;
    private final String text;
    private final LocalDateTime timestamp;

    /** Use this for new posts: the timestamp is set to now. */
    public Post(User author, String text) {
        this(author, text, LocalDateTime.now());
    }

    /**
     * Use this for hard-coded starting posts that need an older timestamp,
     * so the feed has some history when the service starts.
     * (Constructor overloading from Lecture 02 - the short constructor reuses this one.)
     */
    public Post(User author, String text, LocalDateTime timestamp) {
        if (author == null) {
            throw new IllegalArgumentException("Post.author cannot be null");
        }
        if (text == null) {
            throw new IllegalArgumentException("Post.text cannot be null");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Post.timestamp cannot be null");
        }
        this.id = nextId.getAndIncrement();
        this.author = author;
        this.text = text;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public User getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /** Two posts are the same post if they have the same ID. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Post)) {
            return false;
        }
        Post otherPost = (Post) other;
        return id == otherPost.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "[" + timestamp.format(TIME_FORMAT) + "] " + author + ": " + text;
    }
}
