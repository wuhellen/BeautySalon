package ie.dbs.beautysalon.repository;

import ie.dbs.beautysalon.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;

// Provides database operations for salon services
public interface ServiceRepository extends JpaRepository<Service, Integer> {
}