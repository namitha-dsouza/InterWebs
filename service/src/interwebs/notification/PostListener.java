package interwebs.notification;

import interwebs.model.Post;

/**
 * Something that wants to hear about new posts (task B6).
 *
 * This is the Observer in the Observer pattern (Lecture 06 - it plays the same
 * part as the Observer interface in 03_WeatherService). Each open mobile or web
 * app gets its own PostListener, just like PhoneDisplay and TVDisplay each
 * receive weather updates.
 *
 * One listener belongs to one user's app. The publisher only calls update()
 * for posts from people that user follows.
 */
public interface PostListener {

    /** Called once for every new post the listener's user should see. */
    void update(Post post);
}
