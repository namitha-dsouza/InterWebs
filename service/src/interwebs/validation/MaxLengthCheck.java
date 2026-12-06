package interwebs.validation;

/**
 * Rule: a post can be at most maxLength characters (250 on our platform).
 *
 * Characters are counted with codePointCount, not length(), so an emoji
 * counts as 1 character - the same way a user would count it.
 */
public class MaxLengthCheck extends PostCheck {

    private final int maxLength;

    public MaxLengthCheck(int maxLength) {
        if (maxLength <= 0) {
            throw new IllegalArgumentException("MaxLengthCheck.maxLength must be above 0");
        }
        this.maxLength = maxLength;
    }

    @Override
    protected void checkRule(String text) throws InvalidPostException {
        int characterCount = text.codePointCount(0, text.length());
        if (characterCount > maxLength) {
            throw new InvalidPostException("Post is " + characterCount + "/" + maxLength
                    + " characters, which exceeds the " + maxLength + " character limit.");
        }
    }
}
