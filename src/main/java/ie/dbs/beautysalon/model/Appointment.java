package ie.dbs.beautysalon.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    // Generates a unique ID for each appointment
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Links the appointment to an existing client
    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    // Links the appointment to the selected service
    @ManyToOne(optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    // Links the appointment to the assigned staff member
    @ManyToOne(optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private String status;

    // Required by JPA to load appointments from the database
    public Appointment() {
    }

    public Appointment(int id, Client client, Service service,
                       Staff staff, LocalDate date,
                       LocalTime time, String status) {
        this.id = id;
        this.client = client;
        this.service = service;
        this.staff = staff;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public Service getService() {
        return service;
    }

    public Staff getStaff() {
        return staff;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}