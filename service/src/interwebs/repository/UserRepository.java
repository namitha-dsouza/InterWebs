package interwebs.repository;

import interwebs.model.User;

import java.util.List;

/**
 * Where users are stored and looked up (task B4).
 *
 * This is an interface on purpose (Dependency Inversion, Lecture 07 -
 * see 05_MovieBooking_Pass2): the service is given "some UserRepository"
 * through its constructor and never creates a concrete storage class itself.
 * Today that is InMemoryUserRepository; if we later store users in a file or
 * database (task B9) we write a new class that implements this interface and
 * the service does not change (Open/Closed Principle).
 *
 * Users are hard-coded (no sign-up), so there is no save or delete here.
 * Interface Segregation (Lecture 07 - see 04_Robots_Pass2): users, posts and
 * follows each get their own small interface, so a class only depends on the
 * storage it actually uses.
 */
public interface UserRepository {

    /** Every user on the platform, in the order they were loaded. */
    List<User> findAll();

    /**
     * Finds one user by username. Upper/lower case and spaces around the name
     * are ignored, the same way User stores usernames.
     *
     * @throws UserNotFoundException if no user has that username
     */
    User findByUsername(String username) throws UserNotFoundException;

    /** True if a user with this username exists. */
    boolean exists(String username);
}
