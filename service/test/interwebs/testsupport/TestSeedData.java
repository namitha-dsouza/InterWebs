package interwebs.testsupport;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;
import interwebs.seed.SeedData;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A small, predictable data set used only by the unit tests.
 *
 * Why not use HardCodedSeedData? Its post times are "hours ago" (they change on
 * every run) and it has 8 users, which makes expected values hard to read.
 * Tests are easier to trust when the data is tiny and fixed. Because the
 * repositories only depend on the SeedData interface (Dependency Inversion),
 * this class can be plugged in without changing any production code.
 *
 * Users:   alice, bob, carol, dave (dave follows nobody and has no posts)
 * Follows: alice->bob, alice->carol, bob->alice, carol->bob (muted)
 * Posts:   oldest to newest = "alice 1", "bob 1", "alice 2", "carol 1", "bob 2"
 *
 * Create a NEW TestSeedData in every test: Follow objects are mutable (mute),
 * so sharing one between tests could let one test affect another.
 */
public class TestSeedData implements SeedData {

    /** A fixed time in the past, so "a post made now" is always newer than the seed posts. */
    public static final LocalDateTime BASE_TIME = LocalDateTime.of(2020, 1, 1, 12, 0, 0);

    public final User alice = new User("alice", "Alice Byrne");
    public final User bob = new User("bob", "Bob Walsh");
    public final User carol = new User("carol", "Carol Nolan");
    public final User dave = new User("dave", "Dave Ryan");

    private final List<User> users = List.of(alice, bob, carol, dave);
    private final List<Follow> follows;
    private final List<Post> posts;

    public TestSeedData() {
        Follow carolFollowsBob = new Follow(carol, bob);
        carolFollowsBob.mute();
        follows = List.of(new Follow(alice, bob), new Follow(alice, carol),
                          new Follow(bob, alice), carolFollowsBob);

        posts = List.of(new Post(alice, "alice 1", BASE_TIME),
                        new Post(bob, "bob 1", BASE_TIME.plusHours(1)),
                        new Post(alice, "alice 2", BASE_TIME.plusHours(2)),
                        new Post(carol, "carol 1", BASE_TIME.plusHours(3)),
                        new Post(bob, "bob 2", BASE_TIME.plusHours(4)));
    }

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
}
