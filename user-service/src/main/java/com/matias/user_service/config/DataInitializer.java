
package com.matias.user_service.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.matias.user_service.entity.User;
import com.matias.user_service.repository.UserRepository;

import com.matias.user_service.security.Role;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String email = "matias@test.com";

        if (userRepository.findByEmail(email).isEmpty()) {

            User user = new User();

            user.setName("Matias");
            user.setEmail(email);
            user.setPassword(
                passwordEncoder.encode("Test1234!")
            );
            user.setRole(Role.USER);
            userRepository.save(user);

            System.out.println(
                "Usuario de prueba creado: " + email
            );
        }

        String adminEmail = "admin@test.com";

        if (userRepository.findByEmail(adminEmail).isEmpty()) {

            User admin = new User();

            admin.setName("Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(
                passwordEncoder.encode("Admin1234!")
            );
            admin.setRole(Role.ADMIN);

            userRepository.save(admin);

            System.out.println(
                "Administrador de prueba creado: " + adminEmail
            );
        }
    }
}
