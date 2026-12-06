package interwebs.repository.memory;

import interwebs.model.Follow;
import interwebs.model.User;
import interwebs.repository.FollowRepository;
import interwebs.seed.SeedData;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Keeps follow links in memory (task B5), starting with the follows from the seed data.
 *
 * Follows are kept in a Set. Follow.equals() treats two links with the same
 * follower and poster as equal, so the Set itself stops anyone following the
 * same person twice: Set.add() simply returns false. LinkedHashSet keeps the
 * order they were added, so lists come out the same every run.
 *
 * Methods are synchronized because the mobile and web apps can follow,
 * unfollow and post at the same time.
 */
public class InMemoryFollowRepository implements FollowRepository {

    private final Set<Follow> follows = new LinkedHashSet<Follow>();

    public InMemoryFollowRepository(SeedData seed) {
        if (seed == null) {
            throw new IllegalArgumentException("InMemoryFollowRepository.seed cannot be null");
        }
        follows.addAll(seed.getFollows());
    }

    @Override
    public synchronized boolean add(Follow follow) {
        if (follow == null) {
            throw new IllegalArgumentException("FollowRepository.add: follow cannot be null");
        }
        return follows.add(follow);
    }

    @Override
    public synchronized boolean remove(User follower, User poster) {
        Follow existing = find(follower, poster);
        if (existing == null) {
            return false;
        }
        return follows.remove(existing);
    }

    @Override
    public synchronized boolean isFollowing(User follower, User poster) {
        return find(follower, poster) != null;
    }

    @Override
    public synchronized boolean setMuted(User follower, User poster, boolean muted) {
        Follow existing = find(follower, poster);
        if (existing == null) {
            return false;
        }
        if (muted) {
            existing.mute();
        } else {
            existing.unmute();
        }
        return true;
    }

    @Override
    public synchronized List<Follow> findByFollower(User follower) {
        return follows.stream()
                      .filter(follow -> follow.getFollower().equals(follower))
                      .collect(Collectors.toList());
    }

    @Override
    public synchronized List<Follow> findByPoster(User poster) {
        return follows.stream()
                      .filter(follow -> follow.getPoster().equals(poster))
                      .collect(Collectors.toList());
    }

    /**
     * Finds the stored link from follower to poster, or null if there isn't one.
     * We search instead of building a new Follow to compare with, because the
     * Follow constructor throws if follower and poster are the same user.
     */
    private Follow find(User follower, User poster) {
        for (Follow follow : follows) {
            if (follow.getFollower().equals(follower) && follow.getPoster().equals(poster)) {
                return follow;
            }
        }
        return null;
    }
}
