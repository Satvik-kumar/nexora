package com.nexora.auth;

import com.nexora.user.UserProfileRepository;
import com.nexora.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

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
            "123456"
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
    void registrationDoesNotCreateAnAccountWithoutOtpDelivery() {
        UserRepository users = mock(UserRepository.class);
        AuthController controller = new AuthController(
            users,
            mock(UserProfileRepository.class),
            mock(PasswordEncoder.class),
            mock(JwtService.class),
            false,
            "123456"
        );

        assertThrows(OtpDeliveryUnavailableException.class, () -> controller.register(
            new AuthController.RegisterRequest(
                "Demo User",
                "demo@example.com",
                "9000000000",
                "password",
                "STUDENT"
            )
        ));
        verifyNoInteractions(users);
    }
}
