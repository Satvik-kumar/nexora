package com.nexora.post;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "posts")
public class Post {
    @Id
    private UUID id;
    @Column(name = "author_id", nullable = false)
    private UUID authorId;
    @Column(name = "lobby_id", nullable = false)
    private UUID lobbyId;
    @Column(name = "channel_id")
    private UUID channelId;
    @Column(name = "post_type", nullable = false)
    private String postType; // DISCUSSION, DOUBT, OPPORTUNITY, LISTING, EVENT, ANNOUNCEMENT
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String content;
    private String tags;
    @Column(name = "helpful_count", nullable = false)
    private int helpfulCount = 0;
    @Column(name = "accepted_comment_id")
    private UUID acceptedCommentId;
    @Column(nullable = false)
    private boolean deleted = false;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getAuthorId() { return authorId; }
    public void setAuthorId(UUID authorId) { this.authorId = authorId; }
    public UUID getLobbyId() { return lobbyId; }
    public void setLobbyId(UUID lobbyId) { this.lobbyId = lobbyId; }
    public UUID getChannelId() { return channelId; }
    public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public String getPostType() { return postType; }
    public void setPostType(String postType) { this.postType = postType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public int getHelpfulCount() { return helpfulCount; }
    public void setHelpfulCount(int helpfulCount) { this.helpfulCount = helpfulCount; }
    public UUID getAcceptedCommentId() { return acceptedCommentId; }
    public void setAcceptedCommentId(UUID acceptedCommentId) { this.acceptedCommentId = acceptedCommentId; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public Instant getCreatedAt() { return createdAt; }
}
