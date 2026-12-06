package interwebs.validation;

/**
 * One link in the post validation chain (Chain of Responsibility pattern).
 *
 * Each subclass checks ONE rule (Single Responsibility). If the rule passes,
 * the text is handed to the next check in the chain. If it fails, an
 * InvalidPostException stops the chain with a clear reason.
 *
 * Adding a new rule = writing a new subclass and linking it in.
 * No existing check has to change (Open/Closed Principle).
 */
public abstract class PostCheck {

    private PostCheck next;

    /**
     * Links the next check after this one and returns it,
     * so a chain can be built in one line:
     * first.linkWith(second).linkWith(third);
     */
    public PostCheck linkWith(PostCheck next) {
        this.next = next;
        return next;
    }

    /** Runs this check, then (if it passed) every check after it. */
    public void check(String text) throws InvalidPostException {
        checkRule(text);
        if (next != null) {
            next.check(text);
        }
    }

    /** The one rule this check is responsible for. Must be written by each subclass. */
    protected abstract void checkRule(String text) throws InvalidPostException;
}
