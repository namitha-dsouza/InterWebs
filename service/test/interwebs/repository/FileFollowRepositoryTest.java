package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.Follow;
import interwebs.repository.file.FileFollowRepository;
import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.seed.SeedData;
import interwebs.testsupport.TestSeedData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * FileFollowRepository (task B9) must pass every test in FollowRepositoryContractTest
 * (inherited), plus the tests below that are only about the file.
 */
@DisplayName("FileFollowRepository (task B9)")
class FileFollowRepositoryTest extends FollowRepositoryContractTest {

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("follows.txt");
    }

    @Override
    protected FollowRepository createFollowRepository(SeedData seed, UserRepository users) {
        return new FileFollowRepository(new InMemoryFollowRepository(seed), users, file());
    }

    /** Simulates a restart: a brand-new repository reading the same file. */
    private FollowRepository restart() {
        TestSeedData freshSeed = new TestSeedData();
        return new FileFollowRepository(new InMemoryFollowRepository(freshSeed), users, file());
    }

    @Test
    @DisplayName("with no file yet, the seed follows are kept and written to a new file")
    void createsFileFromSeed() throws IOException {
        Set<String> lines = new HashSet<>(Files.readAllLines(file(), StandardCharsets.UTF_8));

        assertEquals(Set.of("alice\tbob", "alice\tcarol", "bob\talice", "carol\tbob\tmuted"), lines);
    }

    @Test
    @DisplayName("a new follow survives a restart")
    void followSurvivesRestart() {
        follows.add(new Follow(seed.dave, seed.alice));

        assertTrue(restart().isFollowing(seed.dave, seed.alice));
    }

    @Test
    @DisplayName("an unfollow survives a restart")
    void unfollowSurvivesRestart() {
        follows.remove(seed.alice, seed.bob);

        FollowRepository afterRestart = restart();

        assertFalse(afterRestart.isFollowing(seed.alice, seed.bob));
        assertTrue(afterRestart.isFollowing(seed.alice, seed.carol));
    }

    @Test
    @DisplayName("mute and unmute survive a restart")
    void muteSurvivesRestart() {
        follows.setMuted(seed.alice, seed.bob, true);
        follows.setMuted(seed.carol, seed.bob, false);

        FollowRepository afterRestart = restart();

        assertTrue(muted(afterRestart, seed.alice, seed.bob));
        assertFalse(muted(afterRestart, seed.carol, seed.bob));
    }

    @Test
    @DisplayName("unfollowing everyone leaves an empty file, and the seed follows do not come back")
    void emptyFileMeansNoFollows() {
        for (Follow follow : seed.getFollows()) {
            follows.remove(follow.getFollower(), follow.getPoster());
        }

        FollowRepository afterRestart = restart();

        for (Follow follow : seed.getFollows()) {
            assertFalse(afterRestart.isFollowing(follow.getFollower(), follow.getPoster()));
        }
    }

    @Test
    @DisplayName("an existing file replaces the seed follows")
    void existingFileReplacesSeed() throws IOException {
        Files.write(file(), List.of("dave\talice"), StandardCharsets.UTF_8);

        FollowRepository loaded = restart();

        assertTrue(loaded.isFollowing(seed.dave, seed.alice));
        assertFalse(loaded.isFollowing(seed.alice, seed.bob), "seed follows must be gone");
        assertTrue(loaded.findByFollower(seed.alice).isEmpty());
    }

    @Test
    @DisplayName("bad lines are skipped; good lines are still loaded")
    void badLinesSkipped() throws IOException {
        Files.write(file(), List.of(
                "justonename",
                "alice\tnobody",
                "alice\talice",
                "",
                "alice\tdave"), StandardCharsets.UTF_8);

        FollowRepository loaded = restart();

        assertEquals(List.of("dave"), posterNames(loaded.findByFollower(seed.alice)));
        assertTrue(loaded.findByFollower(seed.bob).isEmpty());
    }

    @Test
    @DisplayName("needs a repository to wrap, a user repository and a file")
    void rejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> new FileFollowRepository(null, users, file()));
        assertThrows(IllegalArgumentException.class,
                () -> new FileFollowRepository(new InMemoryFollowRepository(seed), null, file()));
        assertThrows(IllegalArgumentException.class,
                () -> new FileFollowRepository(new InMemoryFollowRepository(seed), users, null));
    }

    private static boolean muted(FollowRepository repository, interwebs.model.User follower,
                                 interwebs.model.User poster) {
        for (Follow follow : repository.findByFollower(follower)) {
            if (follow.getPoster().equals(poster)) {
                return follow.isMuted();
            }
        }
        throw new AssertionError("follow not found: " + follower + " -> " + poster);
    }
}
