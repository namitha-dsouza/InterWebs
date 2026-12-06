package interwebs;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;
import interwebs.seed.HardCodedSeedData;
import interwebs.seed.SeedData;
import interwebs.validation.InvalidPostException;
import interwebs.validation.PostValidator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Checks the starting data against the brief's rules (task B3) and prints it.
 * Not part of the final service - delete once the real service and tests exist.
 */
public class SeedDataRunner {

    public static void main(String[] args) {
        SeedData seed = new HardCodedSeedData();
        List<User> users = seed.getUsers();
        List<Follow> follows = seed.getFollows();
        List<Post> posts = seed.getPosts();
        boolean allGood = true;

        // Rule: fewer than 10 users
        System.out.println("Users: " + users.size());
        if (users.size() >= 10) {
            System.out.println("  PROBLEM: the brief allows fewer than 10 users");
            allGood = false;
        }

        // Rule: no duplicate follows (Follow.equals ignores the muted flag)
        if (new HashSet<>(follows).size() != follows.size()) {
            System.out.println("  PROBLEM: someone follows the same person twice");
            allGood = false;
        }

        // Rule: every user follows at least two others
        for (User user : users) {
            int posterCount = 0;
            int followerCount = 0;
            for (Follow follow : follows) {
                if (follow.getFollower().equals(user)) {
                    posterCount++;
                }
                if (follow.getPoster().equals(user)) {
                    followerCount++;
                }
            }
            System.out.println("  " + user + " follows " + posterCount
                    + ", followed by " + followerCount);
            if (posterCount < 2) {
                System.out.println("    PROBLEM: must follow at least 2 users");
                allGood = false;
            }
        }

        // Rule: every follow and post uses a user that exists
        Set<User> knownUsers = new HashSet<>(users);
        for (Follow follow : follows) {
            if (!knownUsers.contains(follow.getFollower()) || !knownUsers.contains(follow.getPoster())) {
                System.out.println("  PROBLEM: unknown user in " + follow);
                allGood = false;
            }
        }

        // Rule: every starting post passes the same checks as a new post
        PostValidator validator = PostValidator.createDefault();
        System.out.println("\nPosts: " + posts.size());
        for (Post post : posts) {
            if (!knownUsers.contains(post.getAuthor())) {
                System.out.println("  PROBLEM: unknown author in " + post);
                allGood = false;
            }
            try {
                validator.validate(post.getText());
            } catch (InvalidPostException e) {
                System.out.println("  PROBLEM: " + post + " -> " + e.getMessage());
                allGood = false;
            }
        }

        System.out.println("\nMuted follows:");
        for (Follow follow : follows) {
            if (follow.isMuted()) {
                System.out.println("  " + follow);
            }
        }

        System.out.println(allGood ? "\nSeed data OK" : "\nSeed data has problems - see above");
    }
}
