package ie.dbs.beautysalon.service;

import ie.dbs.beautysalon.model.Client;
import ie.dbs.beautysalon.model.User;
import ie.dbs.beautysalon.repository.ClientRepository;
import ie.dbs.beautysalon.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            ClientRepository clientRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Ensures both records are created within the same transaction
    @Transactional
    public void registerCustomer(
            String name,
            String email,
            String phone,
            String password,
            String confirmPassword) {

        // Validates required registration fields
        if (name.isBlank() || email.isBlank()
                || phone.isBlank() || password.isBlank()
                || confirmPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "All fields are required.");
        }

        // Normalises customer information
        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        phone = phone.trim();

        // Validates the email format
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        // Enforces password length requirements
        if (password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters and no more than 72 bytes.");
        }

        // Ensures both passwords match
        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }

        // Prevents duplicate user accounts
        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        // Prevents unauthorised access to existing client profiles
        if (clientRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "Please contact the salon to register your existing profile.");
        }

        // Creates the customer profile
        Client client = new Client();

        client.setName(name);
        client.setEmail(email);
        client.setPhone(phone);

        clientRepository.save(client);

        // Creates a secure account linked to the client profile
        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("CUSTOMER");
        user.setClient(client);

        userRepository.save(user);
    }
}