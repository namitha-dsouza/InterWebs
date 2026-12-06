package interwebs;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Quick check that the domain model works (task B1).
 * Not part of the final service - delete or replace once the real service exists.
 */
public class ModelRunner {

    public static void main(String[] args) {
        User alice = new User("alice", "Alice Byrne");
        User bob = new User("bob", "Bob Murphy");
        User carol = new User("carol", "Carol Walsh");

        // Follows: a Set stops duplicates because Follow overrides equals/hashCode
        Set<Follow> follows = new HashSet<>();
        follows.add(new Follow(alice, bob));
        follows.add(new Follow(alice, carol));
        boolean addedTwice = follows.add(new Follow(alice, bob));
        System.out.println("Follows: " + follows);
        System.out.println("Could alice follow bob twice? " + addedTwice);

        try {
            new Follow(alice, alice);
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        // Posts: one older hard-coded post and two new ones
        List<Post> posts = new ArrayList<>();
        posts.add(new Post(bob, "Morning all!", LocalDateTime.now().minusHours(3)));
        posts.add(new Post(carol, "Anyone at the lab today?"));
        posts.add(new Post(bob, "@carol yes, I will be there at 2"));

        posts.sort(Post.NEWEST_FIRST);
        System.out.println("\nFeed (newest first):");
        for (Post post : posts) {
            System.out.println(post);
        }
    }
}
