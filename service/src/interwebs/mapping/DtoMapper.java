package interwebs.mapping;

import interwebs.dto.FeedDto;
import interwebs.dto.PostDto;
import interwebs.dto.UserDto;
import interwebs.model.Post;
import interwebs.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns our model objects into DTOs before the service sends them to an app (task B7).
 *
 * Responsibility (SRP): only conversion. It does not look anything up or
 * decide what goes in a feed - the service does that and hands the result here.
 *
 * It lives in the service, not in the dto package, because it needs the model
 * classes. That keeps the dto package free of model code, so the apps can
 * share the DTOs without pulling in the whole service.
 *
 * Only static methods: the mapper has no state of its own (like Math.max).
 */
public class DtoMapper {

    private DtoMapper() {
        // No objects needed - use the static methods
    }

    public static UserDto toUserDto(User user) {
        return new UserDto(user.getUsername(), user.getDisplayName());
    }

    public static List<UserDto> toUserDtos(List<User> users) {
        List<UserDto> dtos = new ArrayList<UserDto>();
        for (User user : users) {
            dtos.add(toUserDto(user));
        }
        return dtos;
    }

    public static PostDto toPostDto(Post post) {
        User author = post.getAuthor();
        return new PostDto(post.getId(),
                           author.getUsername(),
                           author.getDisplayName(),
                           post.getText(),
                           post.getTimestamp().withNano(0).toString()); // e.g. 2026-12-08T11:55:00
    }

    public static List<PostDto> toPostDtos(List<Post> posts) {
        List<PostDto> dtos = new ArrayList<PostDto>();
        for (Post post : posts) {
            dtos.add(toPostDto(post));
        }
        return dtos;
    }

    /** posts should already be the right posts, newest first (the service's job). */
    public static FeedDto toFeedDto(User owner, List<Post> posts) {
        return new FeedDto(owner.getUsername(), toPostDtos(posts));
    }
}
