package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.model.Staff;
import ie.dbs.beautysalon.repository.StaffRepository;
import ie.dbs.beautysalon.repository.AppointmentRepository;
import ie.dbs.beautysalon.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StaffController {

    private final StaffRepository staffRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public StaffController(
            StaffRepository staffRepository,
            AppointmentRepository appointmentRepository,
            UserRepository userRepository) {

        this.staffRepository = staffRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/staff")
    public String staff(Model model) {

        model.addAttribute("staffMembers", staffRepository.findAll());

        return "staff";
    }

    @PostMapping("/staff/add")
    public String addStaff(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String role,
            RedirectAttributes redirectAttributes) {

        // Validates required staff information
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", "All fields are required.");

            return "redirect:/staff";
        }

        // Restricts staff profiles to valid roles
        if (!"Manager".equals(role) && !"Staff".equals(role)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid staff role.");

            return "redirect:/staff";
        }

        Staff staff = new Staff();

        staff.setName(name.trim());
        staff.setEmail(email.trim());
        staff.setPhone(phone.trim());
        staff.setRole(role);

        staffRepository.save(staff);

        redirectAttributes.addFlashAttribute(
                "success", "Staff member added successfully.");

        return "redirect:/staff";
    }

    @GetMapping("/staff/edit")
    public String editStaff(@RequestParam int id, Model model) {

        Staff staff = staffRepository.findById(id).orElse(null);

        if (staff == null) {
            return "redirect:/staff";
        }

        model.addAttribute("staff", staff);

        return "edit-staff";
    }

    @PostMapping("/staff/update")
    public String updateStaff(
            @RequestParam int id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String role,
            RedirectAttributes redirectAttributes) {

        Staff staff = staffRepository.findById(id).orElse(null);

        if (staff == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Staff member not found.");

            return "redirect:/staff";
        }

        // Validates updated staff information
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", "All fields are required.");

            return "redirect:/staff/edit?id=" + id;
        }

        if (!"Manager".equals(role) && !"Staff".equals(role)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid staff role.");

            return "redirect:/staff/edit?id=" + id;
        }

        // Protects account information linked to the staff profile
        if (userRepository.existsByStaff_Id(id)) {

            if (!staff.getEmail().equals(email.trim())) {

                redirectAttributes.addFlashAttribute(
                        "error", "Cannot change the email of a linked staff account.");

                return "redirect:/staff/edit?id=" + id;
            }

            if (!staff.getRole().equals(role)) {

                redirectAttributes.addFlashAttribute(
                        "error", "Cannot change the role of a linked staff account.");

                return "redirect:/staff/edit?id=" + id;
            }
        }

        staff.setName(name.trim());
        staff.setEmail(email.trim());
        staff.setPhone(phone.trim());
        staff.setRole(role);

        staffRepository.save(staff);

        redirectAttributes.addFlashAttribute(
                "success", "Staff member updated successfully.");

        return "redirect:/staff";
    }

    @PostMapping("/staff/delete")
    public String deleteStaff(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        // Protects staff members with registered accounts
        if (userRepository.existsByStaff_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cannot delete a staff member linked to a user account.");

            return "redirect:/staff";
        }

        // Preserves existing appointment records
        if (appointmentRepository.existsByStaff_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Cannot delete a staff member with existing appointments.");

            return "redirect:/staff";
        }

        if (staffRepository.existsById(id)) {

            staffRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Staff member deleted successfully.");
        }

        return "redirect:/staff";
    }
}