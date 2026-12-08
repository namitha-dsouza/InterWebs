package interwebs.notification;

import interwebs.model.Post;

/**
 * A Concrete Observer that prints alerts to the console (Lecture 06 - plays the
 * part of PhoneDisplay / TVDisplay in 03_WeatherService).
 *
 * Used by NotificationRunner to show the pattern working before the real
 * mobile and web apps exist. Those apps will have their own PostListener
 * that pushes the post to the screen instead (tasks S9, M8).
 */
public class ConsolePostListener implements PostListener {

    private final String label; // e.g. "Aoife's phone"
    private Post latestPost;

    public ConsolePostListener(String label) {
        this.label = label;
    }

    @Override
    public void update(Post post) {
        this.latestPost = post;
        display();
    }

    private void display() {
        System.out.println("  " + label + " ALERT => " + latestPost);
    }
}
