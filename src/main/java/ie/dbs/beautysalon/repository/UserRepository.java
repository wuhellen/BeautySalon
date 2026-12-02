package ie.dbs.beautysalon.repository;

import ie.dbs.beautysalon.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Provides database operations for user accounts
public interface UserRepository extends JpaRepository<User, Integer> {

    // Retrieves the user account during authentication
    Optional<User> findByEmail(String email);

    // Prevents duplicate accounts during registration
    boolean existsByEmail(String email);

    // Checks for duplicate emails regardless of letter case
    boolean existsByEmailIgnoreCase(String email);

    // Identifies client profiles linked to user accounts
    boolean existsByClient_Id(int clientId);

    // Identifies staff profiles linked to user accounts
    boolean existsByStaff_Id(int staffId);
}