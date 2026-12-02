package ie.dbs.beautysalon.repository;

import ie.dbs.beautysalon.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

// Provides database operations for client profiles
public interface ClientRepository extends JpaRepository<Client, Integer> {

    // Checks whether a client profile already uses the email
    boolean existsByEmailIgnoreCase(String email);
}