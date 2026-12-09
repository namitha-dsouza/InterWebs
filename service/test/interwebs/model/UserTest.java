package interwebs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("User (task B1)")
class UserTest {

    @Test
    @DisplayName("stores the username and display name")
    void storesValues() {
        User user = new User("aoife", "Aoife Kelly");

        assertEquals("aoife", user.getUsername());
        assertEquals("Aoife Kelly", user.getDisplayName());
    }

    @Test
    @DisplayName("username is trimmed and lower-cased, display name is trimmed")
    void cleansInput() {
        User user = new User("  AoIfE ", "  Aoife Kelly  ");

        assertEquals("aoife", user.getUsername());
        assertEquals("Aoife Kelly", user.getDisplayName());
    }

    @Test
    @DisplayName("rejects a null, empty or blank username")
    void rejectsBadUsername() {
        assertThrows(IllegalArgumentException.class, () -> new User(null, "Name"));
        assertThrows(IllegalArgumentException.class, () -> new User("", "Name"));
        assertThrows(IllegalArgumentException.class, () -> new User("   ", "Name"));
    }

    @Test
    @DisplayName("rejects a null, empty or blank display name")
    void rejectsBadDisplayName() {
        assertThrows(IllegalArgumentException.class, () -> new User("aoife", null));
        assertThrows(IllegalArgumentException.class, () -> new User("aoife", ""));
        assertThrows(IllegalArgumentException.class, () -> new User("aoife", "   "));
    }

    @Test
    @DisplayName("users with the same username are equal, whatever the case or display name")
    void equalsUsesUsername() {
        User first = new User("aoife", "Aoife Kelly");
        User second = new User("AOIFE", "A. Kelly");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    @DisplayName("users with different usernames are not equal")
    void differentUsersNotEqual() {
        assertNotEquals(new User("aoife", "Aoife Kelly"), new User("ben", "Aoife Kelly"));
    }

    @Test
    @DisplayName("a user is not equal to null or to another type")
    void notEqualToOtherTypes() {
        User user = new User("aoife", "Aoife Kelly");

        assertNotEquals(null, user);
        assertNotEquals("aoife", user);
    }

    @Test
    @DisplayName("toString shows display name and @username")
    void toStringFormat() {
        assertEquals("Aoife Kelly (@aoife)", new User("aoife", "Aoife Kelly").toString());
    }
}
