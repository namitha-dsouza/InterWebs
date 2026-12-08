package interwebs.repository.memory;

import interwebs.model.User;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;
import interwebs.seed.SeedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps users in memory (task B5), loaded from the seed data at start-up.
 *
 * Users are stored in a map keyed by username (HashMap from Lecture 05),
 * so finding a user is a direct lookup instead of a loop. LinkedHashMap is a
 * HashMap that also remembers insertion order, so findAll() always lists users
 * in the same order as the seed data.
 *
 * The constructor takes the SeedData interface, not HardCodedSeedData
 * (Dependency Inversion), so this class works with any source of starting users.
 *
 * Methods are synchronized because the mobile and web apps can call the
 * service at the same time.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersByUsername = new LinkedHashMap<String, User>();

    public InMemoryUserRepository(SeedData seed) {
        if (seed == null) {
            throw new IllegalArgumentException("InMemoryUserRepository.seed cannot be null");
        }
        for (User user : seed.getUsers()) {
            usersByUsername.put(user.getUsername(), user);
        }
    }

    @Override
    public synchronized List<User> findAll() {
        return new ArrayList<User>(usersByUsername.values());
    }

    @Override
    public synchronized User findByUsername(String username) throws UserNotFoundException {
        User user = usersByUsername.get(normalise(username));
        if (user == null) {
            throw new UserNotFoundException(username);
        }
        return user;
    }

    @Override
    public synchronized boolean exists(String username) {
        return usersByUsername.containsKey(normalise(username));
    }

    /** Same clean-up User does to usernames, so " Aoife " finds "aoife". */
    private String normalise(String username) {
        if (username == null) {
            return "";
        }
        return username.trim().toLowerCase();
    }
}
