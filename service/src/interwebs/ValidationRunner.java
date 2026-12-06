package interwebs;

import interwebs.model.Post;
import interwebs.model.User;
import interwebs.validation.InvalidPostException;
import interwebs.validation.PostValidator;

import java.util.List;

/**
 * Quick check that the post validation chain works (task B2).
 * Not part of the final service - delete once the real service and tests exist.
 */
public class ValidationRunner {

    public static void main(String[] args) {
        PostValidator validator = PostValidator.createDefault();
        User alice = new User("alice", "Alice Byrne");

        List<String> attempts = List.of(
                "Hello InterWebs!",
                "",
                "     ",
                "a".repeat(250),
                "a".repeat(260),
                "Buy now, this is not a SCAM",
                "I'm a spammer but that's a different word");

        for (String text : attempts) {
            String preview = text.length() > 30 ? text.substring(0, 30) + "..." : text;
            try {
                validator.validate(text);
                Post post = new Post(alice, text);
                System.out.println("ACCEPTED  \"" + preview + "\" -> post id " + post.getId());
            } catch (InvalidPostException e) {
                System.out.println("REJECTED  \"" + preview + "\" -> " + e.getMessage());
            }
        }
    }
}
