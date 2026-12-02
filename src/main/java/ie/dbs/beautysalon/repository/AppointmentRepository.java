package ie.dbs.beautysalon.repository;

import ie.dbs.beautysalon.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Provides database operations for salon appointments
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    // Checks whether existing bookings reference a client
    boolean existsByClient_Id(int clientId);

    // Checks whether existing bookings reference a service
    boolean existsByService_Id(int serviceId);

    // Checks whether existing bookings reference a staff member
    boolean existsByStaff_Id(int staffId);

    // Identifies services linked to non-cancelled appointments
    boolean existsByService_IdAndStatusNot(int serviceId, String status);

    // Counts appointments by their current status
    long countByStatus(String status);

    // Retrieves appointments belonging to a specific customer
    List<Appointment> findByClient_IdOrderByDateAscTimeAsc(int clientId);
}