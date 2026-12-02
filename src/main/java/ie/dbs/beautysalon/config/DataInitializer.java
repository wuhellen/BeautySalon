package ie.dbs.beautysalon.config;

import ie.dbs.beautysalon.model.User;
import ie.dbs.beautysalon.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = "manager@beautysalon.com";

            // Prevents duplicate manager accounts on application restart
            if (!userRepository.existsByEmail(email)) {

                String password = System.getenv("MANAGER_PASSWORD");

                // Prevents account creation without a configured password
                if (password == null || password.isBlank()) {
                    return;
                }

                User manager = new User();

                manager.setName("Salon Manager");
                manager.setEmail(email);

                // Hashes the password before storing the account
                manager.setPassword(passwordEncoder.encode(password));

                manager.setRole("MANAGER");

                userRepository.save(manager);

                System.out.println("Manager account created successfully.");
            }
        };
    }
}