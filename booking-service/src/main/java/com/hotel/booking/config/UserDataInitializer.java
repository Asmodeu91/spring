package com.hotel.booking.config;

import com.hotel.booking.entity.User;
import com.hotel.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * User data initializer for demo and testing purposes.
 *
 * Preloads database with:
 * - Test users with different roles (USER, ADMIN)
 * - Sample passwords for testing
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UserDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            log.info("Initializing user data...");
            initializeUsers();
        } else {
            log.info("Database already contains users, skipping initialization");
        }
    }

    private void initializeUsers() {
        // Create regular user 1
        User user1 = new User();
        user1.setUsername("john_doe");
        user1.setPassword(passwordEncoder.encode("password123"));
        user1.setEmail("john@example.com");
        user1.setRole("USER");
        userRepository.save(user1);
        log.info("Created user: {} with role USER", user1.getUsername());

        // Create regular user 2
        User user2 = new User();
        user2.setUsername("jane_smith");
        user2.setPassword(passwordEncoder.encode("password123"));
        user2.setEmail("jane@example.com");
        user2.setRole("USER");
        userRepository.save(user2);
        log.info("Created user: {} with role USER", user2.getUsername());

        // Create regular user 3
        User user3 = new User();
        user3.setUsername("bob_jones");
        user3.setPassword(passwordEncoder.encode("password123"));
        user3.setEmail("bob@example.com");
        user3.setRole("USER");
        userRepository.save(user3);
        log.info("Created user: {} with role USER", user3.getUsername());

        // Create admin user
        User admin = new User();
        admin.setUsername("admin_user");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@example.com");
        admin.setRole("ADMIN");
        userRepository.save(admin);
        log.info("Created user: {} with role ADMIN", admin.getUsername());

        // Create test user for concurrent booking tests
        User testUser = new User();
        testUser.setUsername("test_user");
        testUser.setPassword(passwordEncoder.encode("testpass123"));
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");
        userRepository.save(testUser);
        log.info("Created user: {} with role USER (for testing)", testUser.getUsername());

        log.info("User data initialization completed - {} users created", userRepository.count());
    }
}