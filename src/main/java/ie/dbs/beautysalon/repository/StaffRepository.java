package ie.dbs.beautysalon.repository;

import ie.dbs.beautysalon.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

// Provides database operations for staff members
public interface StaffRepository extends JpaRepository<Staff, Integer> {
}