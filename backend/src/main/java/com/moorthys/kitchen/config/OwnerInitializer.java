
package com.moorthys.kitchen.config;

import com.moorthys.kitchen.entity.AdminUser;
import com.moorthys.kitchen.repository.AdminUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class OwnerInitializer {

    @Bean
    public CommandLineRunner createOwner(
            AdminUserRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.owner.name:}") String name,
            @Value("${app.owner.email:}") String email,
            @Value("${app.owner.password:}") String password) {

        return args -> {

            if (email.isBlank() || password.isBlank() || name.isBlank()) {
                System.out.println("OWNER setup skipped: configure app.owner properties.");
                return;
            }

            if (repository.existsByEmail(email)) {
                System.out.println("OWNER account already exists.");
                return;
            }

            AdminUser owner = new AdminUser();
            owner.setName(name);
            owner.setEmail(email);
            owner.setPassword(passwordEncoder.encode(password));
            owner.setRole("OWNER");
            owner.setActive(true);

            repository.save(owner);

            System.out.println("Initial OWNER account created successfully.");
        };
    }
}
