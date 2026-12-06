package interwebs;

import interwebs.model.Post;
import interwebs.model.User;
import interwebs.notification.ConsolePostListener;
import interwebs.notification.FollowerNotificationPublisher;
import interwebs.notification.NotificationPublisher;
import interwebs.repository.FollowRepository;
import interwebs.repository.PostRepository;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;
import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.seed.HardCodedSeedData;
import interwebs.seed.SeedData;
import interwebs.validation.InvalidPostException;
import interwebs.validation.PostValidator;

/**
 * Quick check that the Observer pattern works (task B6), set up like
 * WeatherApp in 03_WeatherService.
 * Not part of the final service - delete once the real service and tests exist.
 *
 * Who follows Ben in the seed data: Aoife, Dev, Grace (muted) and the bot.
 */
public class NotificationRunner {

    public static void main(String[] args) throws UserNotFoundException {
        SeedData seed = new HardCodedSeedData();
        UserRepository users = new InMemoryUserRepository(seed);
        PostRepository posts = new InMemoryPostRepository(seed);
        FollowRepository follows = new InMemoryFollowRepository(seed);
        PostValidator validator = PostValidator.createDefault();

        // Create the Concrete Subject
        NotificationPublisher publisher = new FollowerNotificationPublisher(follows);

        User aoife = users.findByUsername("aoife");
        User ben = users.findByUsername("ben");
        User chloe = users.findByUsername("chloe");
        User grace = users.findByUsername("grace");

        // Connect Concrete Observers (each user's open apps)
        publisher.addListener(aoife, new ConsolePostListener("Aoife's phone"));
        publisher.addListener(aoife, new ConsolePostListener("Aoife's web app"));
        publisher.addListener(chloe, new ConsolePostListener("Chloe's phone"));
        publisher.addListener(grace, new ConsolePostListener("Grace's phone"));

        System.out.println("1) Ben posts. Aoife follows Ben (both her apps alert).");
        System.out.println("   Grace follows Ben but has him muted. Chloe does not follow Ben.");
        createPost(ben, "Anyone want to study for the exam together?", validator, posts, publisher);

        System.out.println("\n2) Aoife unfollows Ben, then Ben posts again. Nobody should get an alert.");
        follows.remove(aoife, ben);
        createPost(ben, "Never mind, found a group!", validator, posts, publisher);

        System.out.println("\n3) Grace unmutes Ben, then Ben posts. Only Grace should get an alert.");
        follows.setMuted(grace, ben, false);
        createPost(ben, "Thanks everyone", validator, posts, publisher);

        System.out.println("\n4) Ben tries an empty post. It is rejected and nobody is alerted.");
        createPost(ben, "   ", validator, posts, publisher);
    }

    /**
     * What the service's "create post" will do (tasks S6 and S8):
     * check the rules, save the post, then notify followers -
     * just as WeatherStation.setWeather() saves the weather and then notifies.
     */
    private static void createPost(User author, String text, PostValidator validator,
                                   PostRepository posts, NotificationPublisher publisher) {
        try {
            validator.validate(text);
            Post post = new Post(author, text);
            posts.save(post);
            publisher.notifyListeners(post);
        } catch (InvalidPostException e) {
            System.out.println("  Rejected: " + e.getMessage());
        }
    }
}
