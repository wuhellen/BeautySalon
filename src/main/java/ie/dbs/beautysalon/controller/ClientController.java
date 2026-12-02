package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.model.Client;
import ie.dbs.beautysalon.repository.ClientRepository;
import ie.dbs.beautysalon.repository.AppointmentRepository;
import ie.dbs.beautysalon.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClientController {

    private final ClientRepository clientRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public ClientController(
            ClientRepository clientRepository,
            AppointmentRepository appointmentRepository,
            UserRepository userRepository) {

        this.clientRepository = clientRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/clients")
    public String clients(Model model) {

        model.addAttribute("clients", clientRepository.findAll());

        return "clients";
    }

    @PostMapping("/clients/add")
    public String addClient(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            RedirectAttributes redirectAttributes) {

        // Validates required client information
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", "All fields are required.");

            return "redirect:/clients";
        }

        Client client = new Client();

        client.setName(name.trim());
        client.setEmail(email.trim());
        client.setPhone(phone.trim());

        clientRepository.save(client);

        redirectAttributes.addFlashAttribute(
                "success", "Client added successfully.");

        return "redirect:/clients";
    }

    @GetMapping("/clients/edit")
    public String editClient(@RequestParam int id, Model model) {

        Client client = clientRepository.findById(id).orElse(null);

        if (client == null) {
            return "redirect:/clients";
        }

        model.addAttribute("client", client);

        return "edit-client";
    }

    @PostMapping("/clients/update")
    public String updateClient(
            @RequestParam int id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            RedirectAttributes redirectAttributes) {

        Client client = clientRepository.findById(id).orElse(null);

        if (client == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Client not found.");

            return "redirect:/clients";
        }

        // Validates updated client information
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", "All fields are required.");

            return "redirect:/clients/edit?id=" + id;
        }

        // Protects the email associated with a registered account
        if (userRepository.existsByClient_Id(id)
                && !client.getEmail().equals(email.trim())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cannot change the email of a linked customer account.");

            return "redirect:/clients/edit?id=" + id;
        }

        client.setName(name.trim());
        client.setEmail(email.trim());
        client.setPhone(phone.trim());

        clientRepository.save(client);

        redirectAttributes.addFlashAttribute(
                "success", "Client updated successfully.");

        return "redirect:/clients";
    }

    @PostMapping("/clients/delete")
    public String deleteClient(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        // Protects clients with registered user accounts
        if (userRepository.existsByClient_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cannot delete a client linked to a user account.");

            return "redirect:/clients";
        }

        // Preserves existing appointment records
        if (appointmentRepository.existsByClient_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cannot delete a client with existing appointments.");

            return "redirect:/clients";
        }

        if (clientRepository.existsById(id)) {

            clientRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Client deleted successfully.");
        }

        return "redirect:/clients";
    }
}