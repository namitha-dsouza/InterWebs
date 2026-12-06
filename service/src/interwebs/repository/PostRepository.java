package interwebs.repository;

import interwebs.model.Post;
import interwebs.model.User;

import java.util.List;

/**
 * Where posts are stored and looked up (task B4).
 *
 * The service depends on this interface, not on a concrete class
 * (Dependency Inversion, Lecture 07). See UserRepository for the full reasoning.
 *
 * Every list returned is sorted newest first (Post.NEWEST_FIRST), because that is
 * the order the feed shows. Lists are copies: changing them does not change storage.
 *
 * This interface does NOT check the 250-character rule. The service runs
 * PostValidator (task B2) before it saves, so the rule stays in one place.
 */
public interface PostRepository {

    /** Stores a new post. Saving the same post twice has no effect. */
    void save(Post post);

    /** Every post on the platform, newest first. */
    List<Post> findAll();

    /** Posts written by one user, newest first (a user's own page). */
    List<Post> findByAuthor(User author);

    /**
     * Posts written by any of the given users, newest first.
     * The service uses this for the feed: pass in the user's posters.
     */
    List<Post> findByAuthors(List<User> authors);
}
