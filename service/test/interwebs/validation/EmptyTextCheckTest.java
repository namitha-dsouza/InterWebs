package interwebs.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EmptyTextCheck (task B2)")
class EmptyTextCheckTest {

    private final PostCheck check = new EmptyTextCheck();

    @Test
    @DisplayName("rejects null, empty and whitespace-only text")
    void rejectsEmptyText() {
        for (String text : new String[] {null, "", " ", "     ", "\t", "\n", " \t\n "}) {
            InvalidPostException e = assertThrows(InvalidPostException.class, () -> check.check(text));
            assertEquals("Post text is empty.", e.getMessage());
        }
    }

    @Test
    @DisplayName("accepts text with at least one visible character")
    void acceptsRealText() {
        assertDoesNotThrow(() -> check.check("a"));
        assertDoesNotThrow(() -> check.check("  padded  "));
    }
}
