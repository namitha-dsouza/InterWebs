package interwebs.model;

import java.util.Objects;

/**
 * One "follows" link between two users: follower -> poster.
 *
 * Wording used across the project (from our feature list):
 *   - poster   = someone the user follows
 *   - follower = someone who follows the user
 *
 * Responsibility (SRP): hold one follow link and whether it is muted.
 * Keeping follows as their own objects (instead of a list inside User) means
 * User stays simple, and the storage layer can look follows up either way:
 * "who does Alice follow?" and "who follows Alice?".
 *
 * Unfollow = the Follow object is removed from storage.
 * Mute     = the Follow stays (posts still show in the feed) but no alerts are sent.
 */
public class Follow {

    private final User follower;
    private final User poster;
    private boolean muted;

    public Follow(User follower, User poster) {
        if (follower == null || poster == null) {
            throw new IllegalArgumentException("Follow.follower and Follow.poster cannot be null");
        }
        if (follower.equals(poster)) {
            throw new IllegalArgumentException("A user cannot follow themselves: " + follower);
        }
        this.follower = follower;
        this.poster = poster;
        this.muted = false;
    }

    public User getFollower() {
        return follower;
    }

    public User getPoster() {
        return poster;
    }

    public boolean isMuted() {
        return muted;
    }

    public void mute() {
        this.muted = true;
    }

    public void unmute() {
        this.muted = false;
    }

    /**
     * Two follows are the same if they link the same follower to the same poster.
     * The muted flag is ignored on purpose, so storing follows in a Set
     * automatically stops someone following the same person twice.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Follow)) {
            return false;
        }
        Follow otherFollow = (Follow) other;
        return follower.equals(otherFollow.follower) && poster.equals(otherFollow.poster);
    }

    @Override
    public int hashCode() {
        return Objects.hash(follower, poster);
    }

    @Override
    public String toString() {
        String muteLabel = muted ? " (muted)" : "";
        return follower.getUsername() + " follows " + poster.getUsername() + muteLabel;
    }
}
