package interwebs.repository.file;

import interwebs.model.Post;
import interwebs.model.User;
import interwebs.repository.PostRepository;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Keeps new posts in a text file, so they are still there after the service
 * restarts (task B9, bonus).
 *
 * How it works: this class WRAPS another PostRepository (normally the
 * in-memory one from task B5) instead of re-writing it. Every method is passed
 * on to the wrapped repository; save() also adds the post to the file.
 * This is the Decorator pattern: it adds a feature to an object without
 * changing that object's class (Open/Closed Principle).
 *
 * Only posts made while the service runs go in the file. The starting posts
 * already come from the seed data, so saving them too would load them twice.
 *
 * File format - one post per line, three parts separated by a TAB:
 *     2026-12-08T12:30:00   aoife   Hello from the file!
 * Tabs, new lines and backslashes inside the text are written as \t, \n and \\
 * so one post always stays on one line.
 */
public class FilePostRepository implements PostRepository {

    private static final String SEPARATOR = "\t";

    private final PostRepository memory;
    private final UserRepository users;
    private final Path file;

    /**
     * @param memory where posts are kept while running (already holds the seed posts)
     * @param users  used to turn the usernames in the file back into User objects
     * @param file   e.g. data/posts.txt - created on the first new post
     */
    public FilePostRepository(PostRepository memory, UserRepository users, Path file) {
        if (memory == null || users == null || file == null) {
            throw new IllegalArgumentException("FilePostRepository: memory, users and file cannot be null");
        }
        this.memory = memory;
        this.users = users;
        this.file = file;
        loadFromFile();
    }

    @Override
    public synchronized void save(Post post) {
        if (post == null) {
            throw new IllegalArgumentException("PostRepository.save: post cannot be null");
        }
        boolean alreadySaved = memory.findByAuthor(post.getAuthor()).contains(post);
        memory.save(post);
        if (!alreadySaved) {
            appendToFile(post);
        }
    }

    // Reading never touches the file: memory already holds everything.

    @Override
    public List<Post> findAll() {
        return memory.findAll();
    }

    @Override
    public List<Post> findByAuthor(User author) {
        return memory.findByAuthor(author);
    }

    @Override
    public List<Post> findByAuthors(List<User> authors) {
        return memory.findByAuthors(authors);
    }

    // ---- File reading and writing ---------------------------------------

    /** Reads every saved post into memory. A damaged line is skipped, not fatal. */
    private void loadFromFile() {
        if (!Files.exists(file)) {
            return; // first run: nothing saved yet
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not read " + file + " - starting without saved posts. " + e.getMessage());
            return;
        }
        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }
            try {
                memory.save(parse(line));
            } catch (IllegalArgumentException | DateTimeParseException | UserNotFoundException e) {
                System.err.println("Skipped line " + lineNumber + " of " + file + ": " + e.getMessage());
            }
        }
    }

    private Post parse(String line) throws UserNotFoundException {
        String[] parts = line.split(SEPARATOR, 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("expected timestamp, username and text");
        }
        LocalDateTime timestamp = LocalDateTime.parse(parts[0]);
        User author = users.findByUsername(parts[1]);
        return new Post(author, unescape(parts[2]), timestamp);
    }

    private void appendToFile(Post post) {
        String line = post.getTimestamp().withNano(0) + SEPARATOR
                    + post.getAuthor().getUsername() + SEPARATOR
                    + escape(post.getText()) + System.lineSeparator();
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            // CREATE = make the file if it is missing, APPEND = add to the end
            Files.writeString(file, line, StandardCharsets.UTF_8,
                              StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // The post is still in memory, so the app keeps working until a restart
            System.err.println("Could not save post to " + file + ": " + e.getMessage());
        }
    }

    /** Backslash first, so the backslashes we add are not escaped again. */
    private static String escape(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\t", "\\t")
                   .replace("\r", "\\r")
                   .replace("\n", "\\n");
    }

    /** Reverses escape(), reading one character at a time so "\\n" is not mistaken for "\n". */
    private static String unescape(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                switch (next) {
                    case 't':
                        result.append('\t');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 'n':
                        result.append('\n');
                        break;
                    default:
                        result.append(next); // covers "\\" -> "\"
                }
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
