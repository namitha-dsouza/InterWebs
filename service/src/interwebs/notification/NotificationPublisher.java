package interwebs.notification;

import interwebs.model.Post;
import interwebs.model.User;

/**
 * Sends new posts to the people who should see them (task B6).
 *
 * This is the Subject in the Observer pattern (Lecture 06 - it plays the same
 * part as the Subject interface in 03_WeatherService, with add, remove and notify).
 *
 * How this maps to InterWebs:
 *   - addListener / removeListener: a user's app connects or disconnects
 *     (a user can have more than one app open, e.g. mobile and web)
 *   - follow   = subscribe:   once A follows B, A's listeners get B's posts
 *   - unfollow = unsubscribe: once A unfollows B, A's listeners stop getting them
 *   - notifyListeners: called by the service after a new post is saved,
 *     the same way WeatherStation.setWeather() calls notifyObservers()
 *
 * Follow and unfollow are not methods here: the publisher reads who follows whom
 * from the FollowRepository, so following IS subscribing. This avoids keeping
 * a second copy of the follow list that could get out of step with the first.
 */
public interface NotificationPublisher {

    /** Starts sending this user's listener the posts from everyone they follow. */
    void addListener(User user, PostListener listener);

    /** Stops sending posts to this listener (e.g. the app was closed). */
    void removeListener(User user, PostListener listener);

    /**
     * Sends the post to every listener of every current, un-muted follower
     * of the post's author.
     */
    void notifyListeners(Post post);
}
