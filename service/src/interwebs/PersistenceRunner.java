package interwebs;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;
import interwebs.repository.FollowRepository;
import interwebs.repository.PostRepository;
import interwebs.repository.RepositoryFactory;
import interwebs.repository.StorageMode;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;
import interwebs.seed.HardCodedSeedData;
import interwebs.seed.SeedData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Quick check that file storage works (task B9).
 * Not part of the final service - delete once the real service and tests exist.
 *
 * It uses its own folder (data-test) so it never touches the service's real data.
 * Run it twice: the second run finds the post from the first run in the file.
 */
public class PersistenceRunner {

    private static final Path TEST_FOLDER = Path.of("data-test");

    public static void main(String[] args) throws IOException {
        SeedData seed = new HardCodedSeedData();

        // ---- "Service start" no. 1 ----
        RepositoryFactory first = new RepositoryFactory(seed, StorageMode.FILE, TEST_FOLDER);
        UserRepository users = first.getUserRepository();
        PostRepository posts = first.getPostRepository();
        FollowRepository follows = first.getFollowRepository();

        try {
            User aoife = users.findByUsername("aoife");
            User grace = users.findByUsername("grace");
            User ben = users.findByUsername("ben");

            System.out.println("Start no. 1: " + posts.findAll().size() + " posts in storage");

            // Text with a tab, a new line and a backslash - the hard cases for a text file
            String tricky = "Saved to a file!\tTab, then a new line\nand a backslash \\ at the end";
            posts.save(new Post(aoife, tricky));

            boolean nowFollowing = !follows.isFollowing(aoife, grace);
            if (nowFollowing) {
                follows.add(new Follow(aoife, grace));
            } else {
                follows.remove(aoife, grace);
            }
            follows.setMuted(grace, ben, false); // seed data has Grace muting Ben
            System.out.println("Added a post, Aoife " + (nowFollowing ? "followed" : "unfollowed")
                    + " Grace, Grace unmuted Ben");

            // ---- "Service start" no. 2: brand new objects, only the files are shared ----
            RepositoryFactory second = new RepositoryFactory(seed, StorageMode.FILE, TEST_FOLDER);
            PostRepository postsAfter = second.getPostRepository();
            FollowRepository followsAfter = second.getFollowRepository();
            User aoifeAfter = second.getUserRepository().findByUsername("aoife");
            User graceAfter = second.getUserRepository().findByUsername("grace");
            User benAfter = second.getUserRepository().findByUsername("ben");

            List<Post> aoifePosts = postsAfter.findByAuthor(aoifeAfter);
            boolean postKept = aoifePosts.get(0).getText().equals(tricky);
            boolean followKept = followsAfter.isFollowing(aoifeAfter, graceAfter) == nowFollowing;
            boolean muteKept = false;
            for (Follow follow : followsAfter.findByFollower(graceAfter)) {
                if (follow.getPoster().equals(benAfter)) {
                    muteKept = !follow.isMuted();
                }
            }

            System.out.println("\nStart no. 2: " + postsAfter.findAll().size() + " posts in storage");
            System.out.println("  Newest post kept exactly (tab, new line, backslash): " + postKept);
            System.out.println("  Aoife/Grace follow kept: " + followKept);
            System.out.println("  Grace's unmute of Ben kept: " + muteKept);
            System.out.println(postKept && followKept && muteKept ? "\nFile storage OK" : "\nFile storage has problems");
            System.out.println("Look inside " + TEST_FOLDER.toAbsolutePath() + " to see the files.");

        } catch (UserNotFoundException e) {
            System.out.println("Problem: " + e.getMessage());
        }

        if (args.length > 0 && args[0].equals("--reset")) {
            deleteTestFolder();
            System.out.println("Deleted " + TEST_FOLDER + " (--reset)");
        }
    }

    private static void deleteTestFolder() throws IOException {
        Files.deleteIfExists(TEST_FOLDER.resolve("posts.txt"));
        Files.deleteIfExists(TEST_FOLDER.resolve("follows.txt"));
        Files.deleteIfExists(TEST_FOLDER);
    }
}
