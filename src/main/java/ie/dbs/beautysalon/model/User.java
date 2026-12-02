package ie.dbs.beautysalon.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String name;

    // Ensures each account has a unique login email
    @Column(nullable = false, unique = true)
    private String email;

    // Stores the BCrypt password hash
    @Column(nullable = false)
    private String password;

    // Defines the account access level
    @Column(nullable = false)
    private String role;

    // Links a customer account to its client profile
    @OneToOne
    @JoinColumn(name = "client_id", unique = true)
    private Client client;

    // Links a staff account to its employee profile
    @OneToOne
    @JoinColumn(name = "staff_id", unique = true)
    private Staff staff;

    public User() {
    }

    public User(String name, String email,
                String password, String role) {

        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public Client getClient() {
        return client;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }
}