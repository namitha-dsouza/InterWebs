package interwebs.validation;

/**
 * Thrown when a post breaks one of the posting rules.
 *
 * Our own strongly typed exception (Lecture 06). It is a checked exception
 * (extends Exception), so the compiler forces whoever creates a post to
 * handle the "bad post" path, not just the happy path.
 *
 * getMessage() is written for the user, e.g.
 * "Post is 260/250 characters, which exceeds the 250 character limit."
 * so the service can send it straight back to the mobile/web app.
 */
public class InvalidPostException extends Exception {

    private static final long serialVersionUID = 1L; // required by Java for Exception subclasses

    public InvalidPostException(String message) {
        super(message);
    }
}
