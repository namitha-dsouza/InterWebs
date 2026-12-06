package interwebs.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Rule: a post cannot contain any banned word (bonus feature).
 *
 * Matching ignores upper/lower case and only matches whole words,
 * so banning "spam" blocks "SPAM" but not "spammer" or "Spamalot".
 */
public class BannedWordsCheck extends PostCheck {

    private final List<Pattern> bannedPatterns = new ArrayList<>();

    public BannedWordsCheck(List<String> bannedWords) {
        if (bannedWords == null) {
            throw new IllegalArgumentException("BannedWordsCheck.bannedWords cannot be null");
        }
        for (String word : bannedWords) {
            // \b = word boundary, Pattern.quote stops symbols in a word being read as regex
            bannedPatterns.add(Pattern.compile("\\b" + Pattern.quote(word) + "\\b",
                    Pattern.CASE_INSENSITIVE));
        }
    }

    @Override
    protected void checkRule(String text) throws InvalidPostException {
        for (Pattern pattern : bannedPatterns) {
            if (pattern.matcher(text).find()) {
                throw new InvalidPostException("Post contains a word that is not allowed.");
            }
        }
    }
}
