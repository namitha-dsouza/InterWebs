package interwebs.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interwebs.model.Follow;
import interwebs.model.User;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.seed.SeedData;
import interwebs.testsupport.TestSeedData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The tests EVERY FollowRepository must pass, whatever the storage behind it.
 * See PostRepositoryContractTest for why this is a contract test (Liskov).
 *
 * Seed follows: alice->bob, alice->carol, bob->alice, carol->bob (muted).
 */
public abstract class FollowRepositoryContractTest {

    protected TestSeedData seed;
    protected UserRepository users;
    protected FollowRepository follows;

    /** The one thing a subclass must provide: the repository under test, loaded with the seed. */
    protected abstract FollowRepository createFollowRepository(SeedData seed, UserRepository users);

    @BeforeEach
    void createRepositories() {
        seed = new TestSeedData();
        users = new InMemoryUserRepository(seed);
        follows = createFollowRepository(seed, users);
    }

    protected static List<String> posterNames(List<Follow> list) {
        return list.stream().map(f -> f.getPoster().getUsername()).collect(Collectors.toList());
    }

    protected static List<String> followerNames(List<Follow> list) {
        return list.stream().map(f -> f.getFollower().getUsername()).collect(Collectors.toList());
    }

    /** The stored Follow from follower to poster, or null. */
    protected Follow find(User follower, User poster) {
        for (Follow follow : follows.findByFollower(follower)) {
            if (follow.getPoster().equals(poster)) {
                return follow;
            }
        }
        return null;
    }

    @Test
    @DisplayName("starts with the seed follows")
    void seedFollowsLoaded() {
        assertEquals(List.of("bob", "carol"), posterNames(follows.findByFollower(seed.alice)));
        assertEquals(List.of("alice"), posterNames(follows.findByFollower(seed.bob)));
        assertEquals(List.of("bob"), posterNames(follows.findByFollower(seed.carol)));
    }

    @Test
    @DisplayName("findByPoster lists a user's followers")
    void findFollowers() {
        assertEquals(List.of("bob"), followerNames(follows.findByPoster(seed.alice)));
        assertEquals(List.of("alice", "carol"), followerNames(follows.findByPoster(seed.bob)));
    }

    @Test
    @DisplayName("a user with no follows has empty lists, not an error")
    void emptyLists() {
        assertTrue(follows.findByFollower(seed.dave).isEmpty());
        assertTrue(follows.findByPoster(seed.dave).isEmpty());
    }

    @Test
    @DisplayName("add stores a new follow and returns true")
    void addNewFollow() {
        assertTrue(follows.add(new Follow(seed.dave, seed.alice)));

        assertTrue(follows.isFollowing(seed.dave, seed.alice));
        assertEquals(List.of("bob", "dave"), followerNames(follows.findByPoster(seed.alice)));
    }

    @Test
    @DisplayName("following the same person twice returns false and stores nothing new")
    void addDuplicate() {
        assertFalse(follows.add(new Follow(seed.alice, seed.bob)));

        assertEquals(2, follows.findByFollower(seed.alice).size());
    }

    @Test
    @DisplayName("re-adding a muted follow does not un-mute it")
    void addDuplicateKeepsMute() {
        assertFalse(follows.add(new Follow(seed.carol, seed.bob)));

        assertTrue(find(seed.carol, seed.bob).isMuted());
    }

    @Test
    @DisplayName("adding null is refused")
    void addNullRefused() {
        assertThrows(IllegalArgumentException.class, () -> follows.add(null));
    }

    @Test
    @DisplayName("remove (unfollow) deletes only that link and returns true")
    void removeExisting() {
        assertTrue(follows.remove(seed.alice, seed.bob));

        assertFalse(follows.isFollowing(seed.alice, seed.bob));
        assertTrue(follows.isFollowing(seed.alice, seed.carol), "other follows must stay");
        assertTrue(follows.isFollowing(seed.bob, seed.alice), "the opposite direction must stay");
    }

    @Test
    @DisplayName("unfollowing someone you do not follow returns false")
    void removeMissing() {
        assertFalse(follows.remove(seed.dave, seed.alice));
        assertFalse(follows.remove(seed.alice, seed.dave));
    }

    @Test
    @DisplayName("unfollowing twice: the second time returns false")
    void removeTwice() {
        assertTrue(follows.remove(seed.alice, seed.bob));
        assertFalse(follows.remove(seed.alice, seed.bob));
    }

    @Test
    @DisplayName("isFollowing is one-directional")
    void isFollowingDirection() {
        assertTrue(follows.isFollowing(seed.alice, seed.carol));
        assertFalse(follows.isFollowing(seed.carol, seed.alice));
    }

    @Test
    @DisplayName("mute: the follow stays, but is flagged as muted")
    void mute() {
        assertTrue(follows.setMuted(seed.alice, seed.bob, true));

        assertTrue(follows.isFollowing(seed.alice, seed.bob), "a muted follow is still a follow");
        assertTrue(find(seed.alice, seed.bob).isMuted());
    }

    @Test
    @DisplayName("unmute clears the flag")
    void unmute() {
        assertTrue(find(seed.carol, seed.bob).isMuted(), "seed starts with carol->bob muted");

        assertTrue(follows.setMuted(seed.carol, seed.bob, false));

        assertFalse(find(seed.carol, seed.bob).isMuted());
    }

    @Test
    @DisplayName("muting or unmuting a follow that does not exist returns false")
    void muteMissingFollow() {
        assertFalse(follows.setMuted(seed.dave, seed.alice, true));
        assertFalse(follows.setMuted(seed.alice, seed.dave, false));
    }

    @Test
    @DisplayName("unfollow then follow again gives a fresh, un-muted follow")
    void refollowIsNotMuted() {
        follows.remove(seed.carol, seed.bob);
        follows.add(new Follow(seed.carol, seed.bob));

        Follow again = find(seed.carol, seed.bob);
        assertNotNull(again);
        assertFalse(again.isMuted());
    }

    @Test
    @DisplayName("returned lists are copies: changing one does not change storage")
    void returnedListsAreCopies() {
        follows.findByFollower(seed.alice).clear();
        follows.findByPoster(seed.bob).clear();

        assertEquals(2, follows.findByFollower(seed.alice).size());
        assertEquals(2, follows.findByPoster(seed.bob).size());
    }
}
