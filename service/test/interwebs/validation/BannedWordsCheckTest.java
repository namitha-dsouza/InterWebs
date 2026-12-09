package interwebs.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

@DisplayName("BannedWordsCheck (task B2, bonus rule)")
class BannedWordsCheckTest {

    private final PostCheck check = new BannedWordsCheck(List.of("spam", "scam"));

    @Test
    @DisplayName("blocks a banned word with a clear message")
    void blocksBannedWord() {
        InvalidPostException e = assertThrows(InvalidPostException.class, () -> check.check("this is spam"));

        assertEquals("Post contains a word that is not allowed.", e.getMessage());
    }

    @Test
    @DisplayName("ignores upper/lower case")
    void ignoresCase() {
        assertThrows(InvalidPostException.class, () -> check.check("SPAM"));
        assertThrows(InvalidPostException.class, () -> check.check("SpAm"));
    }

    @Test
    @DisplayName("blocks every word in the list, wherever it appears in the text")
    void blocksAnyListedWord() {
        assertThrows(InvalidPostException.class, () -> check.check("what a scam"));
        assertThrows(InvalidPostException.class, () -> check.check("scam at the start"));
        assertThrows(InvalidPostException.class, () -> check.check("nice, but spam"));
    }

    @Test
    @DisplayName("blocks a banned word next to punctuation")
    void blocksWithPunctuation() {
        assertThrows(InvalidPostException.class, () -> check.check("Spam!"));
        assertThrows(InvalidPostException.class, () -> check.check("(scam)"));
    }

    @Test
    @DisplayName("only whole words are blocked: 'spammer' and 'Spamalot' are fine")
    void wholeWordsOnly() {
        assertDoesNotThrow(() -> check.check("spammer"));
        assertDoesNotThrow(() -> check.check("Spamalot is a great musical"));
        assertDoesNotThrow(() -> check.check("a scammer"));
    }

    @Test
    @DisplayName("normal text passes")
    void normalTextPasses() {
        assertDoesNotThrow(() -> check.check("Hello InterWebs!"));
    }

    @Test
    @DisplayName("an empty word list blocks nothing")
    void emptyListBlocksNothing() {
        assertDoesNotThrow(() -> new BannedWordsCheck(List.of()).check("spam scam"));
    }

    @Test
    @DisplayName("symbols in a banned word are matched literally, not as regex")
    void symbolsAreLiteral() {
        PostCheck dotCheck = new BannedWordsCheck(List.of("a.b"));

        assertThrows(InvalidPostException.class, () -> dotCheck.check("see a.b now"));
        assertDoesNotThrow(() -> dotCheck.check("see axb now")); // '.' must not mean "any character"
    }

    @Test
    @DisplayName("the word list cannot be null")
    void rejectsNullList() {
        assertThrows(IllegalArgumentException.class, () -> new BannedWordsCheck(null));
    }
}
