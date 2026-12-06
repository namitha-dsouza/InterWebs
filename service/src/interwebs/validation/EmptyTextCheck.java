package interwebs.validation;

/** Rule: a post must have some text (not null, not only spaces). */
public class EmptyTextCheck extends PostCheck {

    @Override
    protected void checkRule(String text) throws InvalidPostException {
        if (text == null || text.isBlank()) {
            throw new InvalidPostException("Post text is empty.");
        }
    }
}
