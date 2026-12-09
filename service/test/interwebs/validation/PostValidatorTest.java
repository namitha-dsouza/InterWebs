package interwebs.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

@DisplayName("PostValidator and the check chain (task B2)")
class PostValidatorTest {

    /** A test double: records that it ran, and can be told to fail. */
    private static class RecordingCheck extends PostCheck {
        private final String name;
        private final List<String> log;
        private final boolean fails;

        RecordingCheck(String name, List<String> log, boolean fails) {
            this.name = name;
            this.log = log;
            this.fails = fails;
        }

        @Override
        protected void checkRule(String text) throws InvalidPostException {
            log.add(name);
            if (fails) {
                throw new InvalidPostException(name + " failed");
            }
        }
    }

    // ---- The standard chain (what the service uses) ---------------------

    private final PostValidator validator = PostValidator.createDefault();

    @Test
    @DisplayName("the platform limit is 250")
    void limitIs250() {
        assertEquals(250, PostValidator.MAX_POST_LENGTH);
    }

    @Test
    @DisplayName("accepts a normal post")
    void acceptsNormalPost() {
        assertDoesNotThrow(() -> validator.validate("Hello InterWebs!"));
    }

    @Test
    @DisplayName("accepts a post of exactly 250 characters")
    void acceptsExactly250() {
        assertDoesNotThrow(() -> validator.validate("x".repeat(250)));
    }

    @Test
    @DisplayName("rejects a post of 251 characters")
    void rejects251() {
        InvalidPostException e = assertThrows(InvalidPostException.class,
                () -> validator.validate("x".repeat(251)));

        assertTrue(e.getMessage().contains("251/250"), e.getMessage());
    }

    @Test
    @DisplayName("rejects empty, blank and null posts with a rule message (never a NullPointerException)")
    void rejectsEmptyPosts() {
        for (String text : new String[] {"", "   ", null}) {
            InvalidPostException e = assertThrows(InvalidPostException.class, () -> validator.validate(text));
            assertEquals("Post text is empty.", e.getMessage());
        }
    }

    @Test
    @DisplayName("rejects the default banned words")
    void rejectsBannedWords() {
        assertThrows(InvalidPostException.class, () -> validator.validate("free SPAM here"));
        assertThrows(InvalidPostException.class, () -> validator.validate("total scam"));
    }

    @Test
    @DisplayName("rules run in order: a long post containing a banned word reports the length first")
    void rulesRunInOrder() {
        InvalidPostException e = assertThrows(InvalidPostException.class,
                () -> validator.validate("spam " + "x".repeat(300)));

        assertTrue(e.getMessage().contains("exceeds"), e.getMessage());
    }

    // ---- The chain mechanics (Chain of Responsibility) ------------------

    @Test
    @DisplayName("linkWith returns the check it was given, so a chain can be built in one line")
    void linkWithReturnsNext() {
        PostCheck first = new EmptyTextCheck();
        PostCheck second = new MaxLengthCheck(10);

        assertSame(second, first.linkWith(second));
    }

    @Test
    @DisplayName("every check in the chain runs, in the order they were linked")
    void chainRunsInOrder() throws InvalidPostException {
        List<String> log = new ArrayList<>();
        PostCheck first = new RecordingCheck("A", log, false);
        first.linkWith(new RecordingCheck("B", log, false)).linkWith(new RecordingCheck("C", log, false));

        first.check("text");

        assertEquals(List.of("A", "B", "C"), log);
    }

    @Test
    @DisplayName("a failing check stops the chain: later checks never run")
    void failureStopsChain() {
        List<String> log = new ArrayList<>();
        PostCheck first = new RecordingCheck("A", log, false);
        first.linkWith(new RecordingCheck("B", log, true)).linkWith(new RecordingCheck("C", log, false));

        InvalidPostException e = assertThrows(InvalidPostException.class, () -> first.check("text"));

        assertEquals("B failed", e.getMessage());
        assertEquals(List.of("A", "B"), log);
    }

    @Test
    @DisplayName("a validator can be built from any chain (Open/Closed): a new rule needs no change to PostValidator")
    void validatorAcceptsCustomChain() {
        PostValidator onlyLength = new PostValidator(new MaxLengthCheck(3));

        assertDoesNotThrow(() -> onlyLength.validate("abc"));
        assertThrows(InvalidPostException.class, () -> onlyLength.validate("abcd"));
        // this chain has no EmptyTextCheck, so an empty string is allowed here
        assertDoesNotThrow(() -> onlyLength.validate(""));
    }

    @Test
    @DisplayName("the validator needs a chain to run")
    void rejectsNullChain() {
        assertThrows(IllegalArgumentException.class, () -> new PostValidator(null));
    }

    @Test
    @DisplayName("InvalidPostException carries its message")
    void exceptionMessage() {
        assertEquals("nope", new InvalidPostException("nope").getMessage());
    }
}
