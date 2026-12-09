package interwebs.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MaxLengthCheck (task B2)")
class MaxLengthCheckTest {

    /** One emoji: 2 Java chars (a surrogate pair) but 1 character to a person. */
    private static final String EMOJI = "\uD83D\uDE00";

    private final PostCheck check = new MaxLengthCheck(250);

    @Test
    @DisplayName("accepts 1 character, 249 and exactly 250")
    void acceptsUpToTheLimit() {
        assertDoesNotThrow(() -> check.check("x"));
        assertDoesNotThrow(() -> check.check("x".repeat(249)));
        assertDoesNotThrow(() -> check.check("x".repeat(250)));
    }

    @Test
    @DisplayName("rejects 251 characters with a message showing the count and the limit")
    void rejectsOneOverTheLimit() {
        InvalidPostException e = assertThrows(InvalidPostException.class,
                () -> check.check("x".repeat(251)));

        assertEquals("Post is 251/250 characters, which exceeds the 250 character limit.", e.getMessage());
    }

    @Test
    @DisplayName("rejects a very long post")
    void rejectsVeryLongPost() {
        assertThrows(InvalidPostException.class, () -> check.check("x".repeat(5000)));
    }

    @Test
    @DisplayName("an emoji counts as ONE character, so 250 emojis are allowed and 251 are not")
    void countsEmojiAsOneCharacter() {
        assertDoesNotThrow(() -> check.check(EMOJI.repeat(250)));
        assertThrows(InvalidPostException.class, () -> check.check(EMOJI.repeat(251)));
    }

    @Test
    @DisplayName("spaces and new lines count towards the limit")
    void whitespaceCounts() {
        assertThrows(InvalidPostException.class, () -> check.check("a" + " ".repeat(250)));
    }

    @Test
    @DisplayName("works with any limit, not only 250")
    void customLimit() {
        PostCheck short5 = new MaxLengthCheck(5);

        assertDoesNotThrow(() -> short5.check("12345"));
        assertThrows(InvalidPostException.class, () -> short5.check("123456"));
    }

    @Test
    @DisplayName("the limit must be above 0")
    void rejectsBadLimit() {
        assertThrows(IllegalArgumentException.class, () -> new MaxLengthCheck(0));
        assertThrows(IllegalArgumentException.class, () -> new MaxLengthCheck(-1));
    }
}
