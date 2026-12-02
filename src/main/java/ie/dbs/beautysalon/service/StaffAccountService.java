package ie.dbs.beautysalon.service;

import ie.dbs.beautysalon.model.Staff;
import ie.dbs.beautysalon.model.User;
import ie.dbs.beautysalon.repository.StaffRepository;
import ie.dbs.beautysalon.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class StaffAccountService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffAccountService(
            StaffRepository staffRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void createStaffAccount(
            int staffId,
            String password,
            String confirmPassword) {

        // Retrieves the existing employee profile
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Staff member not found."));

        // Restricts account creation to staff profiles
        if (!"Staff".equals(staff.getRole())) {

            throw new IllegalArgumentException(
                    "Only staff members can receive a staff account.");
        }

        // Prevents multiple accounts for the same employee
        if (userRepository.existsByStaff_Id(staffId)) {

            throw new IllegalArgumentException(
                    "This staff member already has an account.");
        }

        String email = staff.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Validates the employee email address
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "The staff member has an invalid email address.");
        }

        // Prevents duplicate login credentials
        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        // Validates password length
        if (password.isBlank()
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters and no more than 72 bytes.");
        }

        // Ensures both passwords match
        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }

        // Creates a secure account linked to the employee
        User user = new User();

        user.setName(staff.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("STAFF");
        user.setStaff(staff);

        userRepository.save(user);
    }
}