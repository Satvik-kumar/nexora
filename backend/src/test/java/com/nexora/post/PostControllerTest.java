package com.nexora.post;

import com.nexora.lobby.MembershipRepository;
import com.nexora.lobby.LobbyRepository;
import com.nexora.user.UserRepository;
import com.nexora.user.UserProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PostControllerTest {

    @Test
    void feedOnlyQueriesPostsFromJoinedLobbies() {
        UUID userId = UUID.randomUUID();
        PostRepository posts = mock(PostRepository.class);
        MembershipRepository memberships = mock(MembershipRepository.class);
        Authentication auth = authenticationFor(userId);
        when(memberships.findByUserId(userId)).thenReturn(List.of());

        var response = new PostController(
            posts,
            mock(CommentRepository.class),
            mock(UserProfileRepository.class),
            memberships,
            mock(UserRepository.class),
            mock(LobbyRepository.class)
        ).listPosts(auth, null, null);

        assertEquals(List.of(), response.data());
        verify(posts, never()).findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Test
    void lobbyPostsAreUnavailableToNonMembers() {
        UUID userId = UUID.randomUUID();
        UUID lobbyId = UUID.randomUUID();
        PostRepository posts = mock(PostRepository.class);
        MembershipRepository memberships = mock(MembershipRepository.class);
        when(memberships.existsByUserIdAndLobbyId(userId, lobbyId)).thenReturn(false);

        PostController controller = new PostController(
            posts,
            mock(CommentRepository.class),
            mock(UserProfileRepository.class),
            memberships,
            mock(UserRepository.class),
            mock(LobbyRepository.class)
        );

        assertThrows(SecurityException.class, () -> controller.listPosts(authenticationFor(userId), lobbyId, null));
        verify(posts, never()).findByLobbyIdAndDeletedFalseOrderByCreatedAtDesc(lobbyId);
    }

    private Authentication authenticationFor(UUID userId) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(userId.toString());
        return auth;
    }
}
