package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.model.Appointment;
import ie.dbs.beautysalon.model.Client;
import ie.dbs.beautysalon.model.Service;
import ie.dbs.beautysalon.model.Staff;
import ie.dbs.beautysalon.model.User;

import ie.dbs.beautysalon.repository.AppointmentRepository;
import ie.dbs.beautysalon.repository.ServiceRepository;
import ie.dbs.beautysalon.repository.StaffRepository;
import ie.dbs.beautysalon.repository.UserRepository;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Controller
public class CustomerController {

    private final AppointmentRepository appointmentRepository;
    private final ServiceRepository serviceRepository;
    private final StaffRepository staffRepository;
    private final UserRepository userRepository;

    public CustomerController(
            AppointmentRepository appointmentRepository,
            ServiceRepository serviceRepository,
            StaffRepository staffRepository,
            UserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
    }

    // Displays the public service catalogue
    @GetMapping("/catalogue")
    public String catalogue(Authentication authentication, Model model) {

        model.addAttribute("services", serviceRepository.findAll());

        // Identifies authenticated users and their account permissions
        boolean loggedIn = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        model.addAttribute("loggedIn", loggedIn);

        model.addAttribute("isCustomer", loggedIn
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CUSTOMER")));

        model.addAttribute("isStaff", loggedIn
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STAFF")));

        model.addAttribute("isManager", loggedIn
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER")));

        return "catalogue";
    }

    // Displays the customer booking form
    @GetMapping("/customer/book")
    public String bookAppointment(Model model) {

        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("staffMembers", staffRepository.findAll());
        model.addAttribute("today", LocalDate.now());

        return "book-appointment";
    }

    // Creates an appointment for the authenticated customer
    @PostMapping("/customer/book")
    public String createAppointment(
            @RequestParam int serviceId,
            @RequestParam int staffId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime time,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Client client = getAuthenticatedClient(authentication);

        Service service = serviceRepository.findById(serviceId)
                .orElse(null);

        Staff staff = staffRepository.findById(staffId)
                .orElse(null);

        // Validates the selected booking information
        if (client == null || service == null || staff == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid booking information.");

            return "redirect:/customer/book";
        }

        // Prevents appointments from being booked in the past
        if (!LocalDateTime.of(date, time).isAfter(LocalDateTime.now())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Please select a future date and time.");

            return "redirect:/customer/book";
        }

        // Prevents overlapping appointments for the selected professional
        if (hasConflict(staffId, date, time, service.getDuration())) {

            redirectAttributes.addFlashAttribute(
                    "error", "The selected professional is unavailable at this time.");

            return "redirect:/customer/book";
        }

        Appointment appointment = new Appointment();

        appointment.setClient(client);
        appointment.setService(service);
        appointment.setStaff(staff);
        appointment.setDate(date);
        appointment.setTime(time);
        appointment.setStatus("Pending");

        appointmentRepository.save(appointment);

        redirectAttributes.addFlashAttribute(
                "success", "Appointment booked successfully.");

        return "redirect:/customer/appointments";
    }

    // Displays only appointments belonging to the authenticated customer
    @GetMapping("/customer/appointments")
    public String myAppointments(
            Authentication authentication,
            Model model) {

        Client client = getAuthenticatedClient(authentication);

        if (client == null) {
            return "redirect:/";
        }

        model.addAttribute("appointments",
                appointmentRepository
                        .findByClient_IdOrderByDateAscTimeAsc(client.getId()));

        return "my-appointments";
    }

    // Allows customers to cancel their own future appointments
    @PostMapping("/customer/appointments/cancel")
    public String cancelAppointment(
            @RequestParam int id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Client client = getAuthenticatedClient(authentication);

        Appointment appointment = appointmentRepository.findById(id)
                .orElse(null);

        // Prevents customers from modifying another customer's booking
        if (client == null || appointment == null
                || appointment.getClient().getId() != client.getId()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Appointment not found.");

            return "redirect:/customer/appointments";
        }

        // Prevents repeated cancellation
        if ("Cancelled".equals(appointment.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "error", "This appointment is already cancelled.");

            return "redirect:/customer/appointments";
        }

        // Prevents cancellation of past appointments
        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getDate(), appointment.getTime());

        if (!appointmentDateTime.isAfter(LocalDateTime.now())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Past appointments cannot be cancelled.");

            return "redirect:/customer/appointments";
        }

        appointment.setStatus("Cancelled");

        appointmentRepository.save(appointment);

        redirectAttributes.addFlashAttribute(
                "success", "Appointment cancelled successfully.");

        return "redirect:/customer/appointments";
    }

    // Identifies the client linked to the authenticated account
    private Client getAuthenticatedClient(Authentication authentication) {

        if (authentication == null) {
            return null;
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        return user != null ? user.getClient() : null;
    }

    // Checks whether the requested time overlaps an existing booking
    private boolean hasConflict(
            int staffId,
            LocalDate date,
            LocalTime time,
            int duration) {

        LocalDateTime newStart = LocalDateTime.of(date, time);
        LocalDateTime newEnd = newStart.plusMinutes(duration);

        for (Appointment existing : appointmentRepository.findAll()) {

            if ("Cancelled".equals(existing.getStatus())) {
                continue;
            }

            if (existing.getStaff().getId() != staffId) {
                continue;
            }

            LocalDateTime existingStart = LocalDateTime.of(
                    existing.getDate(), existing.getTime());

            LocalDateTime existingEnd = existingStart.plusMinutes(
                    existing.getService().getDuration());

            if (newStart.isBefore(existingEnd)
                    && newEnd.isAfter(existingStart)) {

                return true;
            }
        }

        return false;
    }
}