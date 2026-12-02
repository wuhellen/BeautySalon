package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.repository.AppointmentRepository;
import ie.dbs.beautysalon.repository.ClientRepository;
import ie.dbs.beautysalon.repository.ServiceRepository;
import ie.dbs.beautysalon.repository.StaffRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ClientRepository clientRepository;
    private final ServiceRepository serviceRepository;
    private final StaffRepository staffRepository;
    private final AppointmentRepository appointmentRepository;

    public DashboardController(
            ClientRepository clientRepository,
            ServiceRepository serviceRepository,
            StaffRepository staffRepository,
            AppointmentRepository appointmentRepository) {

        this.clientRepository = clientRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // Retrieves the total number of salon records
        model.addAttribute("totalClients", clientRepository.count());
        model.addAttribute("totalServices", serviceRepository.count());
        model.addAttribute("totalStaff", staffRepository.count());
        model.addAttribute("totalAppointments", appointmentRepository.count());

        // Counts appointments according to their current status
        model.addAttribute("pendingAppointments",
                appointmentRepository.countByStatus("Pending"));

        model.addAttribute("confirmedAppointments",
                appointmentRepository.countByStatus("Confirmed"));

        model.addAttribute("cancelledAppointments",
                appointmentRepository.countByStatus("Cancelled"));

        return "dashboard";
    }
}