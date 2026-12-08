package interwebs.repository;

/**
 * Thrown when a username does not match any user.
 *
 * Our own strongly typed exception (Lecture 06), written the same way as
 * InvalidPostException. It is checked (extends Exception), so the compiler makes
 * the service handle the "unknown user" path. The service can turn it into a
 * 404 response (task S10), and getMessage() is ready to show to the user.
 */
public class UserNotFoundException extends Exception {

    private static final long serialVersionUID = 1L; // required by Java for Exception subclasses

    public UserNotFoundException(String username) {
        super("No user called @" + username + " exists.");
    }
}
