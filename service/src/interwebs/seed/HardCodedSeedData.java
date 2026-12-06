package interwebs.seed;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Hard-coded starting data (task B3). The brief allows hard-coded users
 * (fewer than 10) and no login.
 *
 * Responsibility (SRP): only to describe who exists, who follows whom and
 * the posts already on the platform. It does not store or change anything -
 * the storage classes (task B5) load this data once at start-up.
 *
 * Rules this data follows:
 *   - 8 users (under the limit of 10), including the demo bot
 *   - every user follows at least 2 others
 *   - every user has a few posts, all 250 characters or fewer
 *   - post times are "X hours ago" so the feed looks fresh whenever we run it
 */
public class HardCodedSeedData implements SeedData {

    // ---- Users ----------------------------------------------------------
    private final User aoife = new User("aoife", "Aoife Kelly");
    private final User ben = new User("ben", "Ben Okafor");
    private final User chloe = new User("chloe", "Chloe Martin");
    private final User dev = new User("dev", "Dev Sharma");
    private final User emma = new User("emma", "Emma Novak");
    private final User finn = new User("finn", "Finn Doyle");
    private final User grace = new User("grace", "Grace Li");
    /** Posts automatically during the demo (bonus feature, built later). */
    private final User bot = new User("interwebsbot", "InterWebs Bot");

    private final List<User> users = List.of(aoife, ben, chloe, dev, emma, finn, grace, bot);
    private final List<Follow> follows = createFollows();
    private final List<Post> posts = createPosts();

    @Override
    public List<User> getUsers() {
        return users;
    }

    @Override
    public List<Follow> getFollows() {
        return follows;
    }

    @Override
    public List<Post> getPosts() {
        return posts;
    }

    // ---- Follows --------------------------------------------------------
    // A mix of two-way and one-way follows, so followers and posters lists differ.
    private List<Follow> createFollows() {
        List<Follow> list = new ArrayList<>();

        list.add(new Follow(aoife, ben));
        list.add(new Follow(aoife, chloe));
        list.add(new Follow(aoife, bot));

        list.add(new Follow(ben, aoife));
        list.add(new Follow(ben, dev));

        list.add(new Follow(chloe, aoife));
        list.add(new Follow(chloe, emma));
        list.add(new Follow(chloe, grace));

        list.add(new Follow(dev, ben));
        list.add(new Follow(dev, finn));
        list.add(new Follow(dev, bot));

        list.add(new Follow(emma, chloe));
        list.add(new Follow(emma, grace));

        list.add(new Follow(finn, dev));
        list.add(new Follow(finn, aoife));

        list.add(new Follow(grace, emma));
        list.add(new Follow(grace, finn));
        // One muted follow, so mute can be shown in the demo straight away:
        // Grace still sees Ben's posts in her feed but gets no alerts from him.
        Follow graceFollowsBen = new Follow(grace, ben);
        graceFollowsBen.mute();
        list.add(graceFollowsBen);

        list.add(new Follow(bot, aoife));
        list.add(new Follow(bot, ben));

        return List.copyOf(list);
    }

    // ---- Posts ----------------------------------------------------------
    private List<Post> createPosts() {
        List<Post> list = new ArrayList<>();

        list.add(new Post(aoife, "First post on InterWebs! Hello everyone", hoursAgo(30)));
        list.add(new Post(aoife, "Library is packed today. Anyone know a quiet spot on campus?", hoursAgo(6)));
        list.add(new Post(aoife, "@ben thanks for the notes from Tuesday, lifesaver", hoursAgo(2)));

        list.add(new Post(ben, "Coffee number three. Send help.", hoursAgo(26)));
        list.add(new Post(ben, "Just finished the Observer pattern lab. It finally clicked.", hoursAgo(5)));

        list.add(new Post(chloe, "Who else is doing the group project this weekend?", hoursAgo(20)));
        list.add(new Post(chloe, "Rain again. Classic.", hoursAgo(3)));

        list.add(new Post(dev, "Tip: git status before every commit. Trust me.", hoursAgo(28)));
        list.add(new Post(dev, "@finn are we still on for five-a-side on Thursday?", hoursAgo(4)));

        list.add(new Post(emma, "Started reading Head First Java. The pictures help a lot!", hoursAgo(22)));
        list.add(new Post(emma, "@chloe count me in for the weekend session", hoursAgo(7)));

        list.add(new Post(finn, "Five-a-side is on, bring water", hoursAgo(3)));
        list.add(new Post(finn, "Does anyone have a spare laptop charger in the lab?", hoursAgo(1)));

        list.add(new Post(grace, "Made dumplings for the whole flat tonight", hoursAgo(24)));
        list.add(new Post(grace, "SOLID principles in one sentence: keep classes small and honest.", hoursAgo(8)));

        list.add(new Post(bot, "Welcome to InterWebs! I post every so often so you can see live updates.", hoursAgo(12)));

        return List.copyOf(list);
    }

    private static LocalDateTime hoursAgo(int hours) {
        return LocalDateTime.now().minusHours(hours);
    }
}
