package interwebs.dto;

import java.io.Serializable;

/**
 * What the mobile and web apps are told about one post (task B7).
 *
 * The author is sent as plain text (username and display name) rather than a
 * UserDto, so an app can show "Aoife Kelly (@aoife)" and her initials without
 * a second lookup.
 *
 * The timestamp is text in ISO-8601 format, e.g. "2026-12-08T11:55:00".
 * Plain text travels safely whatever way we connect the apps to the service,
 * and sorts correctly as text. An app turns it back into a date with
 * LocalDateTime.parse(post.getTimestamp()).
 */
public class PostDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long id;
    private final String authorUsername;
    private final String authorDisplayName;
    private final String text;
    private final String timestamp;

    public PostDto(long id, String authorUsername, String authorDisplayName,
                   String text, String timestamp) {
        this.id = id;
        this.authorUsername = authorUsername;
        this.authorDisplayName = authorDisplayName;
        this.text = text;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public String getAuthorDisplayName() {
        return authorDisplayName;
    }

    public String getText() {
        return text;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + authorDisplayName + " (@" + authorUsername + "): " + text;
    }
}
