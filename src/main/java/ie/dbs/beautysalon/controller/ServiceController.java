package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.model.Service;
import ie.dbs.beautysalon.repository.ServiceRepository;
import ie.dbs.beautysalon.repository.AppointmentRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ServiceController {

    private final ServiceRepository serviceRepository;
    private final AppointmentRepository appointmentRepository;

    // Provides database access to services and their booking references
    public ServiceController(
            ServiceRepository serviceRepository,
            AppointmentRepository appointmentRepository) {

        this.serviceRepository = serviceRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/services")
    public String showServices(Model model) {

        model.addAttribute("services", serviceRepository.findAll());

        return "services";
    }

    @PostMapping("/services/add")
    public String addService(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam double price,
            @RequestParam int duration,
            RedirectAttributes redirectAttributes) {

        // Rejects invalid prices and service durations
        if (!Double.isFinite(price) || price < 0 || duration <= 0) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid price or service duration."
            );

            return "redirect:/services";
        }

        // Saves the service with an automatically generated ID
        Service service = new Service();

        service.setName(name);
        service.setDescription(description);
        service.setPrice(price);
        service.setDuration(duration);

        serviceRepository.save(service);

        redirectAttributes.addFlashAttribute(
                "success", "Service added successfully."
        );

        return "redirect:/services";
    }

    @GetMapping("/services/edit")
    public String editService(@RequestParam int id, Model model) {

        Service service = serviceRepository.findById(id).orElse(null);

        if (service == null) {
            return "redirect:/services";
        }

        model.addAttribute("service", service);

        return "edit-service";
    }

    @PostMapping("/services/update")
    public String updateService(
            @RequestParam int id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam double price,
            @RequestParam int duration,
            RedirectAttributes redirectAttributes) {

        // Rejects invalid prices and service durations
        if (!Double.isFinite(price) || price < 0 || duration <= 0) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid price or service duration."
            );

            return "redirect:/services/edit?id=" + id;
        }

        Service service = serviceRepository.findById(id).orElse(null);

        if (service == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Service not found."
            );

            return "redirect:/services";
        }

        // Protects active bookings from service duration changes
        if (service.getDuration() != duration &&
                appointmentRepository.existsByService_IdAndStatusNot(
                        id, "Cancelled")) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "The duration cannot be changed because this service has active appointments."
            );

            return "redirect:/services/edit?id=" + id;
        }

        service.setName(name);
        service.setDescription(description);
        service.setPrice(price);
        service.setDuration(duration);

        serviceRepository.save(service);

        redirectAttributes.addFlashAttribute(
                "success", "Service updated successfully."
        );

        return "redirect:/services";
    }

    @PostMapping("/services/delete")
    public String deleteService(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        // Preserves services linked to existing appointment records
        if (appointmentRepository.existsByService_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "This service cannot be deleted because it has registered appointments."
            );

            return "redirect:/services";
        }

        // Removes services only when no appointment references exist
        if (serviceRepository.existsById(id)) {

            serviceRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Service deleted successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "error", "Service not found."
            );
        }

        return "redirect:/services";
    }
}