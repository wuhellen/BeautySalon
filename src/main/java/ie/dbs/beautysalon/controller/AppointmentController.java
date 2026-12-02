package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.model.Appointment;
import ie.dbs.beautysalon.model.Client;
import ie.dbs.beautysalon.model.Service;
import ie.dbs.beautysalon.model.Staff;

import ie.dbs.beautysalon.repository.AppointmentRepository;
import ie.dbs.beautysalon.repository.ClientRepository;
import ie.dbs.beautysalon.repository.ServiceRepository;
import ie.dbs.beautysalon.repository.StaffRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Controller
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final ClientRepository clientRepository;
    private final ServiceRepository serviceRepository;
    private final StaffRepository staffRepository;

    // Provides database access to appointments and booking references
    public AppointmentController(
            AppointmentRepository appointmentRepository,
            ClientRepository clientRepository,
            ServiceRepository serviceRepository,
            StaffRepository staffRepository) {

        this.appointmentRepository = appointmentRepository;
        this.clientRepository = clientRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
    }

    @GetMapping("/appointments")
    public String showAppointments(Model model) {

        addBookingOptions(model);

        model.addAttribute(
                "appointments", appointmentRepository.findAll()
        );

        return "appointments";
    }

    @PostMapping("/appointments/add")
    public String addAppointment(
            @RequestParam int clientId,
            @RequestParam int serviceId,
            @RequestParam int staffId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime time,
            RedirectAttributes redirectAttributes) {

        Client client = findClient(clientId);
        Service service = findService(serviceId);
        Staff staff = findStaff(staffId);

        // Prevents bookings with invalid references
        if (client == null || service == null || staff == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid booking details."
            );

            return "redirect:/appointments";
        }

        // Prevents appointments in the past
        if (isPastAppointment(date, time)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Appointments cannot be booked in the past."
            );

            return "redirect:/appointments";
        }

        // Checks staff availability before creating the booking
        if (hasConflict(staffId, date, time, service.getDuration(), -1)) {

            redirectAttributes.addFlashAttribute(
                    "error", "The selected staff member is unavailable at this time."
            );

            return "redirect:/appointments";
        }

        // Creates a pending booking with an automatically generated ID
        Appointment appointment = new Appointment();

        appointment.setClient(client);
        appointment.setService(service);
        appointment.setStaff(staff);
        appointment.setDate(date);
        appointment.setTime(time);
        appointment.setStatus("Pending");

        appointmentRepository.save(appointment);

        redirectAttributes.addFlashAttribute(
                "success", "Appointment booked successfully."
        );

        return "redirect:/appointments";
    }

    @GetMapping("/appointments/edit")
    public String editAppointment(@RequestParam int id, Model model) {

        Appointment appointment = findAppointment(id);

        // Prevents editing cancelled appointments
        if (appointment == null ||
                "Cancelled".equals(appointment.getStatus())) {

            return "redirect:/appointments";
        }

        addBookingOptions(model);
        model.addAttribute("appointment", appointment);

        return "edit-appointment";
    }

    @PostMapping("/appointments/update")
    public String updateAppointment(
            @RequestParam int id,
            @RequestParam int clientId,
            @RequestParam int serviceId,
            @RequestParam int staffId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime time,
            RedirectAttributes redirectAttributes) {

        Appointment appointment = findAppointment(id);

        if (appointment == null ||
                "Cancelled".equals(appointment.getStatus())) {

            return "redirect:/appointments";
        }

        Client client = findClient(clientId);
        Service service = findService(serviceId);
        Staff staff = findStaff(staffId);

        // Validates the updated booking references
        if (client == null || service == null || staff == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid booking details."
            );

            return "redirect:/appointments/edit?id=" + id;
        }

        // Prevents rescheduling appointments to past dates
        if (isPastAppointment(date, time)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Appointments cannot be booked in the past."
            );

            return "redirect:/appointments/edit?id=" + id;
        }

        // Excludes the current appointment from conflict checks
        if (hasConflict(staffId, date, time, service.getDuration(), id)) {

            redirectAttributes.addFlashAttribute(
                    "error", "The selected staff member is unavailable at this time."
            );

            return "redirect:/appointments/edit?id=" + id;
        }

        appointment.setClient(client);
        appointment.setService(service);
        appointment.setStaff(staff);
        appointment.setDate(date);
        appointment.setTime(time);

        // Requires confirmation after rescheduling
        appointment.setStatus("Pending");

        appointmentRepository.save(appointment);

        redirectAttributes.addFlashAttribute(
                "success", "Appointment updated successfully."
        );

        return "redirect:/appointments";
    }

    @PostMapping("/appointments/confirm")
    public String confirmAppointment(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        Appointment appointment = findAppointment(id);

        if (appointment != null &&
                "Pending".equals(appointment.getStatus())) {

            // Prevents confirmation of expired appointments
            if (isPastAppointment(
                    appointment.getDate(), appointment.getTime())) {

                redirectAttributes.addFlashAttribute(
                        "error", "Past appointments cannot be confirmed."
                );

                return "redirect:/appointments";
            }

            // Rechecks availability before confirmation
            if (hasConflict(
                    appointment.getStaff().getId(),
                    appointment.getDate(),
                    appointment.getTime(),
                    appointment.getService().getDuration(),
                    id)) {

                redirectAttributes.addFlashAttribute(
                        "error", "The selected staff member is unavailable."
                );

                return "redirect:/appointments";
            }

            appointment.setStatus("Confirmed");

            appointmentRepository.save(appointment);

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment confirmed successfully."
            );
        }

        return "redirect:/appointments";
    }

    @PostMapping("/appointments/cancel")
    public String cancelAppointment(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        Appointment appointment = findAppointment(id);

        // Releases the time slot while preserving booking history
        if (appointment != null &&
                !"Cancelled".equals(appointment.getStatus())) {

            appointment.setStatus("Cancelled");

            appointmentRepository.save(appointment);

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment cancelled successfully."
            );
        }

        return "redirect:/appointments";
    }

    // Compares the requested booking time with the current time
    private boolean isPastAppointment(LocalDate date, LocalTime time) {

        LocalDateTime appointmentDateTime = LocalDateTime.of(date, time);

        return appointmentDateTime.isBefore(LocalDateTime.now());
    }

    // Checks whether the requested time overlaps an active booking
    private boolean hasConflict(
            int staffId,
            LocalDate date,
            LocalTime time,
            int duration,
            int excludedId) {

        LocalDateTime newStart = LocalDateTime.of(date, time);
        LocalDateTime newEnd = newStart.plusMinutes(duration);

        for (Appointment appointment : appointmentRepository.findAll()) {

            // Ignores cancelled bookings and the appointment being edited
            if ("Cancelled".equals(appointment.getStatus()) ||
                    appointment.getId() == excludedId) {

                continue;
            }

            // Only checks bookings assigned to the same staff member
            if (appointment.getStaff().getId() != staffId) {
                continue;
            }

            LocalDateTime existingStart = LocalDateTime.of(
                    appointment.getDate(),
                    appointment.getTime()
            );

            LocalDateTime existingEnd = existingStart.plusMinutes(
                    appointment.getService().getDuration()
            );

            // Detects overlapping booking intervals
            if (newStart.isBefore(existingEnd) &&
                    newEnd.isAfter(existingStart)) {

                return true;
            }
        }

        return false;
    }

    // Loads booking options directly from the database
    private void addBookingOptions(Model model) {

        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("staffMembers", staffRepository.findAll());
    }

    private Client findClient(int id) {
        return clientRepository.findById(id).orElse(null);
    }

    private Service findService(int id) {
        return serviceRepository.findById(id).orElse(null);
    }

    private Staff findStaff(int id) {
        return staffRepository.findById(id).orElse(null);
    }

    private Appointment findAppointment(int id) {
        return appointmentRepository.findById(id).orElse(null);
    }
}