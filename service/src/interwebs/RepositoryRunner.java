package interwebs;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;
import interwebs.repository.FollowRepository;
import interwebs.repository.PostRepository;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;
import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.seed.HardCodedSeedData;
import interwebs.seed.SeedData;

import java.util.ArrayList;
import java.util.List;

/**
 * Quick check that the repositories work (tasks B4 and B5).
 * Not part of the final service - delete once the real service and tests exist.
 *
 * Notice the variables are typed as the interfaces (UserRepository etc.).
 * Only these three "new InMemory..." lines know which storage we use -
 * this is the one place we would change to swap in file storage (task B9).
 */
public class RepositoryRunner {

    public static void main(String[] args) {
        SeedData seed = new HardCodedSeedData();
        UserRepository users = new InMemoryUserRepository(seed);
        PostRepository posts = new InMemoryPostRepository(seed);
        FollowRepository follows = new InMemoryFollowRepository(seed);

        System.out.println("All users: " + users.findAll());

        try {
            User aoife = users.findByUsername("Aoife"); // case is ignored
            User grace = users.findByUsername("grace");

            System.out.println("\n" + aoife + " follows: " + postersOf(aoife, follows));
            System.out.println(aoife + " is followed by: " + followersOf(aoife, follows));

            // Feed = posts from everyone Aoife follows, newest first
            System.out.println("\nAoife's feed:");
            for (Post post : posts.findByAuthors(postersOf(aoife, follows))) {
                System.out.println("  " + post);
            }

            // Follow, follow twice, unfollow, unfollow twice
            System.out.println("\nAoife follows Grace: " + follows.add(new Follow(aoife, grace)));
            System.out.println("Aoife follows Grace again: " + follows.add(new Follow(aoife, grace))
                    + " (false = already following)");
            System.out.println("Is Aoife following Grace? " + follows.isFollowing(aoife, grace));
            System.out.println("Aoife unfollows Grace: " + follows.remove(aoife, grace));
            System.out.println("Aoife unfollows Grace again: " + follows.remove(aoife, grace)
                    + " (false = was not following)");

            // Following yourself is refused by the Follow class (task B1)
            try {
                follows.add(new Follow(aoife, aoife));
            } catch (IllegalArgumentException e) {
                System.out.println("Blocked: " + e.getMessage());
            }

            // A new post shows up first in the author's posts
            posts.save(new Post(grace, "Testing the post repository!"));
            System.out.println("\nGrace's posts: ");
            for (Post post : posts.findByAuthor(grace)) {
                System.out.println("  " + post);
            }

            // Mute: still following, but muted
            User ben = users.findByUsername("ben");
            System.out.println("\nMuted in the seed data: " + followOf(grace, ben, follows));
            follows.setMuted(grace, ben, false);
            System.out.println("After unmute: " + followOf(grace, ben, follows));

            // Unknown user: the checked exception must be handled
            users.findByUsername("nobody");
        } catch (UserNotFoundException e) {
            System.out.println("\nNot found: " + e.getMessage());
        }
    }

    private static List<User> postersOf(User user, FollowRepository follows) {
        List<User> posters = new ArrayList<User>();
        for (Follow follow : follows.findByFollower(user)) {
            posters.add(follow.getPoster());
        }
        return posters;
    }

    private static List<User> followersOf(User user, FollowRepository follows) {
        List<User> followers = new ArrayList<User>();
        for (Follow follow : follows.findByPoster(user)) {
            followers.add(follow.getFollower());
        }
        return followers;
    }

    private static Follow followOf(User follower, User poster, FollowRepository follows) {
        for (Follow follow : follows.findByFollower(follower)) {
            if (follow.getPoster().equals(poster)) {
                return follow;
            }
        }
        return null;
    }
}
