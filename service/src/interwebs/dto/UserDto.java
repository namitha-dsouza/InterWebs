package interwebs.dto;

import java.io.Serializable;

/**
 * What the mobile and web apps are told about a user (task B7).
 *
 * DTO = Data Transfer Object: a plain box of values that travels between the
 * service and the apps. It has no rules and no links to other objects, so the
 * apps never need our model, repositories or validation classes.
 *
 * This package (interwebs.dto) only uses java.* classes on purpose, so the
 * mobile and web apps can compile these exact files - shared code, not copies.
 *
 * Serializable means Java can turn it into bytes and back without any extra
 * library, which works whichever way we connect the apps to the service (task S1).
 */
public class UserDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String username;
    private final String displayName;

    public UserDto(String username, String displayName) {
        this.username = username;
        this.displayName = displayName;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName + " (@" + username + ")";
    }
}
