package com.nexora.post;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Collection;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
    List<Post> findByDeletedFalseOrderByCreatedAtDesc();
    List<Post> findByLobbyIdAndDeletedFalseOrderByCreatedAtDesc(UUID lobbyId);
    List<Post> findByPostTypeAndDeletedFalseOrderByCreatedAtDesc(String postType);
    List<Post> findByLobbyIdInAndDeletedFalseOrderByCreatedAtDesc(Collection<UUID> lobbyIds);
    List<Post> findByLobbyIdInAndPostTypeAndDeletedFalseOrderByCreatedAtDesc(
        Collection<UUID> lobbyIds,
        String postType
    );
}
