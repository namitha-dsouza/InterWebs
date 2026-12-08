package interwebs.repository;

import interwebs.model.Follow;
import interwebs.model.User;

import java.util.List;

/**
 * Where follow links are stored and looked up (task B4).
 *
 * Wording (same as the Follow class):
 *   - poster   = someone the user follows
 *   - follower = someone who follows the user
 *
 * The service depends on this interface, not on a concrete class
 * (Dependency Inversion, Lecture 07). See UserRepository for the full reasoning.
 *
 * This list of follows is also the subscription list for notifications (task B6):
 * following someone = subscribing to their posts, unfollowing = unsubscribing.
 * Keeping it in one place means the follow list and the alert list can never disagree.
 *
 * The repository only stores links. Checking that both users exist is the
 * service's job (it has the UserRepository). "Cannot follow yourself" is already
 * enforced by the Follow constructor.
 */
public interface FollowRepository {

    /**
     * Stores a new follow.
     *
     * @return true if it was added, false if the follower already follows that poster
     */
    boolean add(Follow follow);

    /**
     * Removes a follow (unfollow).
     *
     * @return true if it was removed, false if the follower was not following that poster
     */
    boolean remove(User follower, User poster);

    /** True if follower currently follows poster (muted or not). */
    boolean isFollowing(User follower, User poster);

    /**
     * Mutes or unmutes an existing follow. A muted follow still shows the
     * poster's posts in the feed but sends no alerts.
     * Always change mute through this method (not Follow.mute() directly),
     * so a file or database repository can save the change too.
     *
     * @return true if the follow exists and was updated, false if there is no such follow
     */
    boolean setMuted(User follower, User poster, boolean muted);

    /** Everyone this user follows (their posters), as Follow links. */
    List<Follow> findByFollower(User follower);

    /** Everyone who follows this user (their followers), as Follow links. */
    List<Follow> findByPoster(User poster);
}
