package interwebs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

@DisplayName("Follow (task B1)")
class FollowTest {

    private final User alice = new User("alice", "Alice Byrne");
    private final User bob = new User("bob", "Bob Walsh");

    @Test
    @DisplayName("links a follower to a poster and starts un-muted")
    void storesLinkAndStartsUnmuted() {
        Follow follow = new Follow(alice, bob);

        assertSame(alice, follow.getFollower());
        assertSame(bob, follow.getPoster());
        assertFalse(follow.isMuted());
    }

    @Test
    @DisplayName("rejects a null follower or poster")
    void rejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> new Follow(null, bob));
        assertThrows(IllegalArgumentException.class, () -> new Follow(alice, null));
    }

    @Test
    @DisplayName("a user cannot follow themselves (even through a different User object)")
    void rejectsSelfFollow() {
        assertThrows(IllegalArgumentException.class, () -> new Follow(alice, alice));
        assertThrows(IllegalArgumentException.class, () -> new Follow(alice, new User("ALICE", "Alice Again")));
    }

    @Test
    @DisplayName("mute and unmute change the muted flag")
    void muteAndUnmute() {
        Follow follow = new Follow(alice, bob);

        follow.mute();
        assertTrue(follow.isMuted());

        follow.unmute();
        assertFalse(follow.isMuted());
    }

    @Test
    @DisplayName("equality is follower + poster only: the muted flag is ignored")
    void equalsIgnoresMuted() {
        Follow plain = new Follow(alice, bob);
        Follow muted = new Follow(alice, bob);
        muted.mute();

        assertEquals(plain, muted);
        assertEquals(plain.hashCode(), muted.hashCode());
    }

    @Test
    @DisplayName("alice->bob is not the same follow as bob->alice")
    void directionMatters() {
        assertNotEquals(new Follow(alice, bob), new Follow(bob, alice));
    }

    @Test
    @DisplayName("a Set stops the same follow being stored twice")
    void setRemovesDuplicates() {
        Set<Follow> follows = new HashSet<>();

        assertTrue(follows.add(new Follow(alice, bob)));
        assertFalse(follows.add(new Follow(alice, bob)));
        assertEquals(1, follows.size());
    }

    @Test
    @DisplayName("toString reads 'alice follows bob' and adds (muted) when muted")
    void toStringFormat() {
        Follow follow = new Follow(alice, bob);
        assertEquals("alice follows bob", follow.toString());

        follow.mute();
        assertEquals("alice follows bob (muted)", follow.toString());
    }
}
