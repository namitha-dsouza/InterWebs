package interwebs.seed;

import interwebs.model.Follow;
import interwebs.model.Post;
import interwebs.model.User;

import java.util.List;

/**
 * The starting data the service loads when it starts up.
 *
 * This is an interface (Dependency Inversion, Lecture 07): the service asks
 * for "some starting data", not for our hard-coded class. If we later load
 * users from a file instead, we write a new class that implements this
 * interface and the service does not change.
 */
public interface SeedData {

    List<User> getUsers();

    List<Follow> getFollows();

    List<Post> getPosts();
}
