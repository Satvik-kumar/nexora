package com.nexora.post;

import com.nexora.common.ApiResponse;
import com.nexora.lobby.Membership;
import com.nexora.lobby.MembershipRepository;
import com.nexora.lobby.Lobby;
import com.nexora.lobby.LobbyRepository;
import com.nexora.user.User;
import com.nexora.user.UserRepository;
import com.nexora.user.UserProfileRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserProfileRepository profileRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final LobbyRepository lobbyRepository;

    public PostController(
        PostRepository postRepository,
        CommentRepository commentRepository,
        UserProfileRepository profileRepository,
        MembershipRepository membershipRepository,
        UserRepository userRepository,
        LobbyRepository lobbyRepository
    ) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.profileRepository = profileRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.lobbyRepository = lobbyRepository;
    }

    public record CreatePostRequest(
        @NotNull UUID lobbyId,
        UUID channelId,
        @NotBlank String postType,
        @NotBlank String title,
        @NotBlank String content,
        String tags
    ) {}

    public record CreateCommentRequest(@NotBlank String content, UUID parentId) {}
    public record PostView(
        UUID id,
        UUID authorId,
        UUID lobbyId,
        UUID channelId,
        String postType,
        String title,
        String content,
        String tags,
        int helpfulCount,
        UUID acceptedCommentId,
        java.time.Instant createdAt,
        String authorName,
        String authorVerificationStatus,
        String lobbyName
    ) {}
    public record CommentView(
        UUID id,
        UUID authorId,
        UUID parentId,
        String content,
        boolean accepted,
        java.time.Instant createdAt,
        String authorName,
        String authorVerificationStatus
    ) {}

    @GetMapping
    public ApiResponse<List<PostView>> listPosts(
        Authentication auth,
        @RequestParam(required = false) UUID lobbyId,
        @RequestParam(required = false) String type
    ) {
        UUID userId = UUID.fromString(auth.getName());
        if (lobbyId != null) {
            requireMembership(userId, lobbyId);
            return ApiResponse.ok(toPostViews(postRepository.findByLobbyIdAndDeletedFalseOrderByCreatedAtDesc(lobbyId)));
        }
        List<UUID> lobbyIds = membershipRepository.findByUserId(userId).stream()
            .map(Membership::getLobbyId)
            .toList();
        if (lobbyIds.isEmpty()) return ApiResponse.ok(List.of());
        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
            return ApiResponse.ok(toPostViews(postRepository.findByLobbyIdInAndPostTypeAndDeletedFalseOrderByCreatedAtDesc(
                lobbyIds,
                type.toUpperCase(Locale.ROOT)
            )));
        }
        return ApiResponse.ok(toPostViews(postRepository.findByLobbyIdInAndDeletedFalseOrderByCreatedAtDesc(lobbyIds)));
    }

    @PostMapping
    public ApiResponse<Post> createPost(Authentication auth, @Valid @RequestBody CreatePostRequest req) {
        UUID userId = UUID.fromString(auth.getName());
        requireMembership(userId, req.lobbyId());
        Post post = new Post();
        post.setId(UUID.randomUUID());
        post.setAuthorId(userId);
        post.setLobbyId(req.lobbyId());
        post.setChannelId(req.channelId());
        post.setPostType(req.postType().toUpperCase());
        post.setTitle(req.title());
        post.setContent(req.content());
        post.setTags(req.tags());
        return ApiResponse.ok("Post created", postRepository.save(post));
    }

    @PostMapping("/{id}/helpful")
    public ApiResponse<Post> markHelpful(@PathVariable UUID id, Authentication auth) {
        Post post = postRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        requireMembership(UUID.fromString(auth.getName()), post.getLobbyId());
        post.setHelpfulCount(post.getHelpfulCount() + 1);
        return ApiResponse.ok(postRepository.save(post));
    }

    @GetMapping("/{id}/comments")
    public ApiResponse<List<CommentView>> getComments(@PathVariable UUID id, Authentication auth) {
        Post post = postRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        requireMembership(UUID.fromString(auth.getName()), post.getLobbyId());
        return ApiResponse.ok(toCommentViews(commentRepository.findByPostIdOrderByCreatedAtAsc(id)));
    }

    @PostMapping("/{id}/comments")
    public ApiResponse<Comment> addComment(
        @PathVariable UUID id,
        Authentication auth,
        @Valid @RequestBody CreateCommentRequest req
    ) {
        Post post = postRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        requireMembership(UUID.fromString(auth.getName()), post.getLobbyId());
        if (req.parentId() != null) {
            Comment parent = commentRepository.findById(req.parentId())
                .orElseThrow(() -> new IllegalArgumentException("Reply target not found"));
            if (!parent.getPostId().equals(id) || parent.getParentId() != null) {
                throw new IllegalArgumentException("Replies must be attached to a top-level comment on this post");
            }
        }
        Comment c = new Comment();
        c.setId(UUID.randomUUID());
        c.setPostId(id);
        c.setAuthorId(UUID.fromString(auth.getName()));
        c.setParentId(req.parentId());
        c.setContent(req.content());
        return ApiResponse.ok("Comment added", commentRepository.save(c));
    }

    @PostMapping("/{postId}/comments/{commentId}/accept")
    public ApiResponse<Comment> acceptAnswer(
        @PathVariable UUID postId,
        @PathVariable UUID commentId,
        Authentication auth
    ) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        if (!post.getAuthorId().equals(UUID.fromString(auth.getName()))) {
            throw new SecurityException("Only the post author can accept an answer");
        }
        if (!"DOUBT".equals(post.getPostType())) {
            throw new IllegalArgumentException("Only doubt posts can have accepted answers");
        }
        if (post.getAcceptedCommentId() != null) {
            throw new IllegalArgumentException("This doubt already has an accepted answer");
        }
        requireMembership(UUID.fromString(auth.getName()), post.getLobbyId());
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (!comment.getPostId().equals(postId)) {
            throw new IllegalArgumentException("Answer does not belong to this post");
        }
        if (comment.getAuthorId().equals(post.getAuthorId())) {
            throw new IllegalArgumentException("You cannot accept your own answer");
        }
        comment.setAccepted(true);
        commentRepository.save(comment);

        post.setAcceptedCommentId(commentId);
        postRepository.save(post);

        profileRepository.findByUserId(comment.getAuthorId()).ifPresent(p -> {
            p.setReputationScore(p.getReputationScore() + 15);
            profileRepository.save(p);
        });
        return ApiResponse.ok("Answer accepted", comment);
    }

    private void requireMembership(UUID userId, UUID lobbyId) {
        if (!membershipRepository.existsByUserIdAndLobbyId(userId, lobbyId)) {
            throw new SecurityException("Join this lobby to access its posts");
        }
    }

    private List<PostView> toPostViews(List<Post> posts) {
        Set<UUID> authorIds = posts.stream().map(Post::getAuthorId).collect(Collectors.toSet());
        Set<UUID> lobbyIds = posts.stream().map(Post::getLobbyId).collect(Collectors.toSet());
        Map<UUID, User> authors = userRepository.findAllById(authorIds).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<UUID, Lobby> lobbies = lobbyRepository.findAllById(lobbyIds).stream()
            .collect(Collectors.toMap(Lobby::getId, Function.identity()));

        return posts.stream().map(post -> {
            User author = authors.get(post.getAuthorId());
            Lobby lobby = lobbies.get(post.getLobbyId());
            return new PostView(
                post.getId(),
                post.getAuthorId(),
                post.getLobbyId(),
                post.getChannelId(),
                post.getPostType(),
                post.getTitle(),
                post.getContent(),
                post.getTags(),
                post.getHelpfulCount(),
                post.getAcceptedCommentId(),
                post.getCreatedAt(),
                author == null ? "Nexora member" : author.getFullName(),
                author == null ? "NOT_SUBMITTED" : author.getVerificationStatus(),
                lobby == null ? "Lobby" : lobby.getName()
            );
        }).toList();
    }

    private List<CommentView> toCommentViews(List<Comment> comments) {
        Set<UUID> authorIds = comments.stream().map(Comment::getAuthorId).collect(Collectors.toSet());
        Map<UUID, User> authors = userRepository.findAllById(authorIds).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        return comments.stream().map(comment -> {
            User author = authors.get(comment.getAuthorId());
            return new CommentView(
                comment.getId(),
                comment.getAuthorId(),
                comment.getParentId(),
                comment.getContent(),
                comment.isAccepted(),
                comment.getCreatedAt(),
                author == null ? "Nexora member" : author.getFullName(),
                author == null ? "NOT_SUBMITTED" : author.getVerificationStatus()
            );
        }).toList();
    }
}
