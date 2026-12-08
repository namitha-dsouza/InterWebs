package interwebs.repository.file;

import interwebs.model.Follow;
import interwebs.model.User;
import interwebs.repository.FollowRepository;
import interwebs.repository.UserNotFoundException;
import interwebs.repository.UserRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps follow links in a text file, so follows, unfollows and mutes are still
 * there after the service restarts (task B9, bonus).
 *
 * Like FilePostRepository, this WRAPS another FollowRepository (normally the
 * in-memory one from task B5) - the Decorator pattern. Reads are passed straight
 * on; every change is passed on and then the whole follow list is written out.
 *
 * Why the whole list and not just the change? Unfollow and mute change links
 * that already exist, so a list of changes would get complicated. The full list
 * is only a few dozen short lines, so writing it each time is cheap.
 *
 * Start-up:
 *   - no file yet  -> keep the seed follows and write them to the file
 *   - file exists  -> the file replaces the seed follows (it has the latest state)
 *
 * File format - one follow per line, separated by a TAB:
 *     grace   ben   muted
 *     aoife   chloe
 */
public class FileFollowRepository implements FollowRepository {

    private static final String SEPARATOR = "\t";
    private static final String MUTED = "muted";

    private final FollowRepository memory;
    private final UserRepository users;
    private final Path file;

    /**
     * @param memory where follows are kept while running (already holds the seed follows)
     * @param users  used to turn usernames in the file back into User objects
     * @param file   e.g. data/follows.txt
     */
    public FileFollowRepository(FollowRepository memory, UserRepository users, Path file) {
        if (memory == null || users == null || file == null) {
            throw new IllegalArgumentException("FileFollowRepository: memory, users and file cannot be null");
        }
        this.memory = memory;
        this.users = users;
        this.file = file;

        if (Files.exists(file)) {
            loadFromFile();
        } else {
            saveToFile();
        }
    }

    // ---- Changes: pass on, then save ------------------------------------

    @Override
    public synchronized boolean add(Follow follow) {
        boolean changed = memory.add(follow);
        if (changed) {
            saveToFile();
        }
        return changed;
    }

    @Override
    public synchronized boolean remove(User follower, User poster) {
        boolean changed = memory.remove(follower, poster);
        if (changed) {
            saveToFile();
        }
        return changed;
    }

    @Override
    public synchronized boolean setMuted(User follower, User poster, boolean muted) {
        boolean changed = memory.setMuted(follower, poster, muted);
        if (changed) {
            saveToFile();
        }
        return changed;
    }

    // ---- Reads: memory already has everything ---------------------------

    @Override
    public boolean isFollowing(User follower, User poster) {
        return memory.isFollowing(follower, poster);
    }

    @Override
    public List<Follow> findByFollower(User follower) {
        return memory.findByFollower(follower);
    }

    @Override
    public List<Follow> findByPoster(User poster) {
        return memory.findByPoster(poster);
    }

    // ---- File reading and writing ---------------------------------------

    /** Every follow currently stored, found by asking for each user's posters. */
    private List<Follow> allFollows() {
        List<Follow> all = new ArrayList<Follow>();
        for (User user : users.findAll()) {
            all.addAll(memory.findByFollower(user));
        }
        return all;
    }

    private void loadFromFile() {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not read " + file + " - keeping the starting follows. " + e.getMessage());
            return;
        }

        // The file has the latest state, so clear the seed follows first
        for (Follow follow : allFollows()) {
            memory.remove(follow.getFollower(), follow.getPoster());
        }

        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }
            try {
                String[] parts = line.split(SEPARATOR);
                if (parts.length < 2) {
                    throw new IllegalArgumentException("expected follower and poster");
                }
                User follower = users.findByUsername(parts[0]);
                User poster = users.findByUsername(parts[1]);
                memory.add(new Follow(follower, poster)); // Follow refuses following yourself
                if (parts.length > 2 && parts[2].equals(MUTED)) {
                    memory.setMuted(follower, poster, true);
                }
            } catch (IllegalArgumentException | UserNotFoundException e) {
                System.err.println("Skipped line " + lineNumber + " of " + file + ": " + e.getMessage());
            }
        }
    }

    /**
     * Writes the full list to a temporary file first, then swaps it in.
     * If the computer stopped half-way through writing, the old file would
     * still be whole, instead of a half-written one.
     */
    private void saveToFile() {
        List<String> lines = new ArrayList<String>();
        for (Follow follow : allFollows()) {
            String line = follow.getFollower().getUsername() + SEPARATOR + follow.getPoster().getUsername();
            if (follow.isMuted()) {
                line += SEPARATOR + MUTED;
            }
            lines.add(line);
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // The change is still in memory, so the app keeps working until a restart
            System.err.println("Could not save follows to " + file + ": " + e.getMessage());
        }
    }
}
