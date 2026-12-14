package com.nexora.auth;

import com.nexora.user.User;
import com.nexora.user.UserProfileRepository;
import com.nexora.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Test
    void registrationCannotAssignAdminRole() {
        AuthController controller = new AuthController(
            mock(UserRepository.class),
            mock(UserProfileRepository.class),
            mock(PasswordEncoder.class),
            mock(JwtService.class),
            true,
            "123456",
            false
        );

        assertThrows(IllegalArgumentException.class, () -> controller.register(
            new AuthController.RegisterRequest(
                "Demo User",
                "demo@example.com",
                "9000000000",
                "password",
                "ADMIN"
            )
        ));
    }

    @Test
    void developmentRegistrationCreatesUnverifiedProfileForOtpFlow() {
        UserRepository users = mock(UserRepository.class);
        UserProfileRepository profiles = mock(UserProfileRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode("password")).thenReturn("password-hash");
        AuthController controller = new AuthController(
            users,
            profiles,
            encoder,
            mock(JwtService.class),
            true,
            "123456",
            false
        );

        controller.register(
            new AuthController.RegisterRequest(
                "Demo User",
                "DEMO@example.com",
                "9000000000",
                "password",
                "STUDENT"
            ));

        verify(users).save(argThat(user ->
            "demo@example.com".equals(user.getEmail()) && !user.isOtpVerified()
        ));
        verify(profiles).save(any());
    }

    @Test
    void otpBypassCreatesProfileAndSignsInImmediately() {
        UserRepository users = mock(UserRepository.class);
        UserProfileRepository profiles = mock(UserProfileRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);
        when(encoder.encode("password")).thenReturn("password-hash");
        when(jwtService.generateAccessToken(any(), anyString(), anyString())).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");
        AuthController controller = new AuthController(
            users, profiles, encoder, jwtService, false, "123456", true
        );

        var response = controller.register(new AuthController.RegisterRequest(
            "Demo User", "demo@example.com", "9000000000", "password", "STUDENT"
        ));
        Map<String, Object> data = response.data();

        assertEquals(false, data.get("otpRequired"));
        assertEquals("access-token", data.get("accessToken"));
        assertEquals("refresh-token", data.get("refreshToken"));
        verify(users).save(argThat(user ->
            "demo@example.com".equals(user.getEmail()) && user.isOtpVerified()
        ));
        verify(profiles).save(any());
    }

    @Test
    void productionRegistrationRemainsDisabledUnlessBypassIsExplicitlyEnabled() {
        UserRepository users = mock(UserRepository.class);
        AuthController controller = new AuthController(
            users, mock(UserProfileRepository.class), mock(PasswordEncoder.class),
            mock(JwtService.class), false, "123456", false
        );

        assertThrows(OtpDeliveryUnavailableException.class, () -> controller.register(
            new AuthController.RegisterRequest(
                "Demo User", "demo@example.com", "9000000000", "password", "STUDENT"
            )
        ));
        verifyNoInteractions(users);
    }

    @Test
    void unverifiedUserCannotLogInEvenWithCorrectPassword() {
        User user = new User();
        user.setEmail("demo@example.com");
        user.setPasswordHash("password-hash");
        user.setOtpVerified(false);
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(users.findByEmail("demo@example.com")).thenReturn(Optional.of(user));
        when(encoder.matches("password", "password-hash")).thenReturn(true);
        AuthController controller = new AuthController(
            users,
            mock(UserProfileRepository.class),
            encoder,
            mock(JwtService.class),
            false,
            "123456",
            false
        );

        assertThrows(IllegalArgumentException.class, () -> controller.login(
            new AuthController.LoginRequest("demo@example.com", "password")
        ));
    }
}
