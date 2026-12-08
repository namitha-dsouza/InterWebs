package interwebs;

import interwebs.dto.FeedDto;
import interwebs.dto.PostDto;
import interwebs.dto.UserDto;
import interwebs.mapping.DtoMapper;
import interwebs.model.Follow;
import interwebs.model.User;
import interwebs.repository.FollowRepository;
import interwebs.repository.PostRepository;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;
import interwebs.repository.memory.InMemoryFollowRepository;
import interwebs.repository.memory.InMemoryPostRepository;
import interwebs.repository.memory.InMemoryUserRepository;
import interwebs.seed.HardCodedSeedData;
import interwebs.seed.SeedData;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Quick check that the DTOs work with our hard-coded data (task B7).
 * Not part of the final service - delete once the real service and tests exist.
 *
 * It also sends a FeedDto through Java's built-in serialization and back,
 * the same trip it will make from the service to an app.
 */
public class DtoRunner {

    public static void main(String[] args) {
        SeedData seed = new HardCodedSeedData();
        UserRepository users = new InMemoryUserRepository(seed);
        PostRepository posts = new InMemoryPostRepository(seed);
        FollowRepository follows = new InMemoryFollowRepository(seed);

        try {
            User aoife = users.findByUsername("aoife");

            // Every user, as the "choose who you are" screen will get them
            System.out.println("Users for the user picker:");
            for (UserDto dto : DtoMapper.toUserDtos(users.findAll())) {
                System.out.println("  " + dto);
            }

            // Aoife's feed: posts from everyone she follows, newest first
            List<User> posters = new ArrayList<User>();
            for (Follow follow : follows.findByFollower(aoife)) {
                posters.add(follow.getPoster());
            }
            FeedDto feed = DtoMapper.toFeedDto(aoife, posts.findByAuthors(posters));

            System.out.println("\n" + feed);
            for (PostDto post : feed.getPosts()) {
                System.out.println("  " + post);
            }

            // The trip to an app: DTO -> bytes -> DTO
            FeedDto received = sendAndReceive(feed);
            boolean sameSize = received.getPosts().size() == feed.getPosts().size();
            boolean sameFirst = received.getPosts().get(0).getText()
                                        .equals(feed.getPosts().get(0).getText());
            System.out.println("\nAfter serialization: " + received
                    + (sameSize && sameFirst ? " - matches the original" : " - DOES NOT MATCH"));

        } catch (UserNotFoundException e) {
            System.out.println("Problem: " + e.getMessage());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Serialization problem: " + e.getMessage());
        }
    }

    /** Writes the feed to bytes and reads it back, like sending it over a connection. */
    private static FeedDto sendAndReceive(FeedDto feed) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(feed);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (FeedDto) in.readObject();
        }
    }
}
