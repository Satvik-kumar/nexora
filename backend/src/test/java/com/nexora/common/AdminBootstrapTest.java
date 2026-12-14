package com.nexora.common;

import com.nexora.user.User;
import com.nexora.user.UserProfileRepository;
import com.nexora.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AdminBootstrapTest {
    @Test
    void adminIsCreatedOnlyWhenPrivateBootstrapValuesAreConfigured() {
        UserRepository users = mock(UserRepository.class);
        UserProfileRepository profiles = mock(UserProfileRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(users.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(users.existsByMobile("9000000099")).thenReturn(false);
        when(encoder.encode("a-long-private-password")).thenReturn("password-hash");
        AdminBootstrap bootstrap = new AdminBootstrap(
            users, profiles, encoder, "Nexora Admin", "ADMIN@example.com",
            "9000000099", "a-long-private-password"
        );

        bootstrap.run();

        verify(users).save(argThat(user ->
            "admin@example.com".equals(user.getEmail())
                && "ADMIN".equals(user.getRole())
                && user.isOtpVerified()
                && "password-hash".equals(user.getPasswordHash())
        ));
        verify(profiles).save(any());
    }

    @Test
    void noAdminIsCreatedWithoutBootstrapValues() {
        UserRepository users = mock(UserRepository.class);
        AdminBootstrap bootstrap = new AdminBootstrap(
            users, mock(UserProfileRepository.class), mock(PasswordEncoder.class), "", "", "", ""
        );

        bootstrap.run();

        verifyNoInteractions(users);
    }
}
