package interwebs.repository.memory;

import interwebs.model.Post;
import interwebs.model.User;
import interwebs.repository.PostRepository;
import interwebs.seed.SeedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Keeps posts in memory (task B5), starting with the posts from the seed data.
 *
 * Posts live in an ArrayList (Lecture 05). Searching uses lambda expressions
 * to filter the list and Post.NEWEST_FIRST (a Comparator, Lecture 05) to sort it,
 * like a SQL "select ... where ... order by" on a collection.
 *
 * Every method returns a new list, so the service can never change storage by
 * accident. Methods are synchronized because several apps can post at once.
 */
public class InMemoryPostRepository implements PostRepository {

    private final List<Post> posts = new ArrayList<Post>();

    public InMemoryPostRepository(SeedData seed) {
        if (seed == null) {
            throw new IllegalArgumentException("InMemoryPostRepository.seed cannot be null");
        }
        posts.addAll(seed.getPosts());
    }

    @Override
    public synchronized void save(Post post) {
        if (post == null) {
            throw new IllegalArgumentException("PostRepository.save: post cannot be null");
        }
        if (!posts.contains(post)) { // Post.equals compares IDs
            posts.add(post);
        }
    }

    @Override
    public synchronized List<Post> findAll() {
        List<Post> copy = new ArrayList<Post>(posts);
        copy.sort(Post.NEWEST_FIRST);
        return copy;
    }

    @Override
    public synchronized List<Post> findByAuthor(User author) {
        return posts.stream()
                    .filter(post -> post.getAuthor().equals(author))
                    .sorted(Post.NEWEST_FIRST)
                    .collect(Collectors.toList());
    }

    @Override
    public synchronized List<Post> findByAuthors(List<User> authors) {
        if (authors == null || authors.isEmpty()) {
            return new ArrayList<Post>();
        }
        // A Set makes "is this author in the list?" a quick lookup
        Set<User> authorSet = new HashSet<User>(authors);
        return posts.stream()
                    .filter(post -> authorSet.contains(post.getAuthor()))
                    .sorted(Post.NEWEST_FIRST)
                    .collect(Collectors.toList());
    }
}
