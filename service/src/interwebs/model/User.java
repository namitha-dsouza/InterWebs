package interwebs.model;

import java.util.Objects;

/**
 * A user of the InterWebs platform.
 *
 * Responsibility (SRP): hold who a user is. It does NOT know who they follow
 * or what they have posted - that is stored separately (see Follow and Post),
 * so this class only changes if what we store about a person changes.
 *
 * Users are hard-coded (no login), so a User never changes after it is created.
 */
public class User {

    private final String username;    // unique, e.g. "alice" - also used for @mentions
    private final String displayName; // shown in the apps, e.g. "Alice Byrne"

    public User(String username, String displayName) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("User.username cannot be null or empty");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("User.displayName cannot be null or empty");
        }
        this.username = username.trim().toLowerCase();
        this.displayName = displayName.trim();
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Two User objects are the same user if they have the same username.
     * We need this (not ==) because different parts of the app may hold
     * different User objects for the same person.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User)) {
            return false;
        }
        User otherUser = (User) other;
        return username.equals(otherUser.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return displayName + " (@" + username + ")";
    }
}
