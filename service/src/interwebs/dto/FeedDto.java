package interwebs.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One user's feed, as sent to the mobile and web apps (task B7):
 * the posts from everyone they follow, newest first.
 *
 * The service decides which posts go in and in what order (task S7);
 * this class only carries the result.
 */
public class FeedDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String username;      // whose feed this is
    // ArrayList (not List) because Java can only serialize fields of a Serializable type
    private final ArrayList<PostDto> posts;  // newest first

    public FeedDto(String username, List<PostDto> posts) {
        this.username = username;
        this.posts = new ArrayList<PostDto>(posts); // our own copy
    }

    public String getUsername() {
        return username;
    }

    /** Read-only: nobody can change the feed after it is built. */
    public List<PostDto> getPosts() {
        return Collections.unmodifiableList(posts);
    }

    @Override
    public String toString() {
        return "Feed for @" + username + " (" + posts.size() + " posts)";
    }
}
