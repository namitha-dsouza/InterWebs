package interwebs.notification;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;
import interwebs.repository.FollowRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Concrete Subject (Lecture 06 - plays the part of WeatherStation in
 * 03_WeatherService). Sends each new post only to the author's followers.
 *
 * It is given a FollowRepository through its constructor (Dependency Inversion,
 * Lecture 07), so it always uses the current follow list:
 *   - someone who unfollows stops getting alerts straight away
 *   - a muted follow gets no alerts (the posts still appear in the feed)
 *   - nobody gets alerts for their own posts (you cannot follow yourself)
 *
 * Listeners are kept in a HashMap (Lecture 05): user -> that user's open apps.
 */
public class FollowerNotificationPublisher implements NotificationPublisher {

    private final FollowRepository followRepository;
    private final Map<User, List<PostListener>> listenersByUser = new HashMap<User, List<PostListener>>();

    public FollowerNotificationPublisher(FollowRepository followRepository) {
        if (followRepository == null) {
            throw new IllegalArgumentException("FollowerNotificationPublisher.followRepository cannot be null");
        }
        this.followRepository = followRepository;
    }

    @Override
    public synchronized void addListener(User user, PostListener listener) {
        if (user == null || listener == null) {
            throw new IllegalArgumentException("addListener: user and listener cannot be null");
        }
        List<PostListener> listeners = listenersByUser.get(user);
        if (listeners == null) {
            listeners = new ArrayList<PostListener>();
            listenersByUser.put(user, listeners);
        }
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public synchronized void removeListener(User user, PostListener listener) {
        List<PostListener> listeners = listenersByUser.get(user);
        if (listeners == null) {
            return;
        }
        listeners.remove(listener);
        if (listeners.isEmpty()) {
            listenersByUser.remove(user);
        }
    }

    @Override
    public void notifyListeners(Post post) {
        if (post == null) {
            throw new IllegalArgumentException("notifyListeners: post cannot be null");
        }
        List<PostListener> toNotify = collectListenersFor(post);

        // Called outside the synchronized block, so a slow app cannot hold up
        // other users following, unfollowing or posting.
        toNotify.stream().forEach(listener -> listener.update(post));
    }

    /** Listeners of every un-muted follower of the post's author. */
    private synchronized List<PostListener> collectListenersFor(Post post) {
        List<PostListener> toNotify = new ArrayList<PostListener>();
        for (Follow follow : followRepository.findByPoster(post.getAuthor())) {
            if (follow.isMuted()) {
                continue;
            }
            List<PostListener> listeners = listenersByUser.get(follow.getFollower());
            if (listeners != null) {
                toNotify.addAll(listeners);
            }
        }
        return toNotify;
    }
}
