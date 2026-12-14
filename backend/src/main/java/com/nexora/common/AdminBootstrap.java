package com.nexora.common;

import com.nexora.user.User;
import com.nexora.user.UserProfile;
import com.nexora.user.UserProfileRepository;
import com.nexora.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Component
@Order(2)
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final String name;
    private final String email;
    private final String mobile;
    private final String password;

    public AdminBootstrap(
        UserRepository userRepository,
        UserProfileRepository profileRepository,
        PasswordEncoder passwordEncoder,
        @Value("${nexora.admin.bootstrap.name:}") String name,
        @Value("${nexora.admin.bootstrap.email:}") String email,
        @Value("${nexora.admin.bootstrap.mobile:}") String mobile,
        @Value("${nexora.admin.bootstrap.password:}") String password
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (name.isBlank() && email.isBlank() && mobile.isBlank() && password.isBlank()) return;
        if (name.isBlank() || email.isBlank() || mobile.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Admin bootstrap requires name, email, mobile, and password.");
        }
        if (password.length() < 16) {
            throw new IllegalStateException("Admin bootstrap password must be at least 16 characters.");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        var existing = userRepository.findByEmail(normalizedEmail);
        if (existing.isPresent()) {
            if ("ADMIN".equals(existing.get().getRole())) return;
            throw new IllegalStateException("Admin bootstrap email is already used by a non-admin account.");
        }
        String normalizedMobile = mobile.trim();
        if (userRepository.existsByMobile(normalizedMobile)) {
            throw new IllegalStateException("Admin bootstrap mobile number is already in use.");
        }

        User admin = new User();
        admin.setId(UUID.randomUUID());
        admin.setFullName(name.trim());
        admin.setEmail(normalizedEmail);
        admin.setMobile(normalizedMobile);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole("ADMIN");
        admin.setOtpVerified(true);
        admin.setVerificationStatus("VERIFIED");
        userRepository.save(admin);

        UserProfile profile = new UserProfile();
        profile.setId(UUID.randomUUID());
        profile.setUserId(admin.getId());
        profile.setHeadline("Nexora Administrator");
        profileRepository.save(profile);
        log.info("Privately bootstrapped the Nexora admin account.");
    }
}
