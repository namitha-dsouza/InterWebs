package interwebs.validation;

import java.util.List;

/**
 * The ONE place where post rules are checked (task B2).
 * The service calls validate() before it creates a Post, so the mobile and
 * web apps never need their own copy of these rules.
 *
 * Responsibility (SRP): decide which checks run and in what order.
 * Each individual rule lives in its own PostCheck subclass.
 */
public class PostValidator {

    /** The platform's post limit. Clients can use this for their character counter. */
    public static final int MAX_POST_LENGTH = 250;

    /** Starting list of banned words - edit freely, no other code needs to change. */
    private static final List<String> DEFAULT_BANNED_WORDS = List.of("spam", "scam");

    private final PostCheck firstCheck;

    /** Takes any chain of checks - useful for testing a single rule on its own. */
    public PostValidator(PostCheck firstCheck) {
        if (firstCheck == null) {
            throw new IllegalArgumentException("PostValidator.firstCheck cannot be null");
        }
        this.firstCheck = firstCheck;
    }

    /**
     * Builds the standard chain used by the service:
     * not empty -> 250 characters or fewer -> no banned words.
     * Order matters: the empty check must run first so later checks never get null.
     */
    public static PostValidator createDefault() {
        PostCheck first = new EmptyTextCheck();
        first.linkWith(new MaxLengthCheck(MAX_POST_LENGTH))
             .linkWith(new BannedWordsCheck(DEFAULT_BANNED_WORDS));
        return new PostValidator(first);
    }

    /** Passes silently if the text is fine; otherwise throws with the reason. */
    public void validate(String text) throws InvalidPostException {
        firstCheck.check(text);
    }
}
