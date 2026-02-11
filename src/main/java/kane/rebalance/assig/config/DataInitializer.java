package kane.rebalance.assig.config;

import java.time.LocalDateTime;
import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import kane.rebalance.assig.entity.User;
import kane.rebalance.assig.enums.UserStatus;
import kane.rebalance.assig.repository.UserRepository;

 @Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        createUserIfNotExists(
                "superadmin@system.com",
                "Super@123",
                "SUPER_ADMIN"
        );

        createUserIfNotExists(
                "admin@system.com",
                "Admin@123",
                "ADMIN"
        );

        createUserIfNotExists(
                "user@system.com",
                "User@123",
                "USER"
        );
    }

    private void createUserIfNotExists(String email,
                                       String rawPassword,
                                       String role) {

        if (userRepository.findByEmail(email).isEmpty()) {

            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(role);
            user.setStatus(UserStatus.ACTIVE);
            user.setCreatedBy(0L);
            user.setCreatedAt(LocalDateTime.now());

            userRepository.save(user);

            System.out.println(role + " created: " + email);
        }
    }
}
