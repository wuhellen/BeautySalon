package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.repository.StaffRepository;
import ie.dbs.beautysalon.repository.UserRepository;
import ie.dbs.beautysalon.service.StaffAccountService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StaffAccountController {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final StaffAccountService staffAccountService;

    public StaffAccountController(
            StaffRepository staffRepository,
            UserRepository userRepository,
            StaffAccountService staffAccountService) {

        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.staffAccountService = staffAccountService;
    }

    // Displays employees eligible for account creation
    @GetMapping("/staff/accounts")
    public String staffAccounts(Model model) {

        model.addAttribute("staffMembers",
                staffRepository.findAll()
                        .stream()
                        .filter(staff -> "Staff".equals(staff.getRole()))
                        .filter(staff -> !userRepository
                                .existsByStaff_Id(staff.getId()))
                        .toList());

        return "staff-accounts";
    }

    // Processes staff account creation requests
    @PostMapping("/staff/accounts/create")
    public String createAccount(
            @RequestParam int staffId,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        try {

            staffAccountService.createStaffAccount(
                    staffId,
                    password,
                    confirmPassword
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Staff account created successfully.");

        } catch (IllegalArgumentException e) {

            // Displays account validation errors
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            // Handles database constraint violations
            redirectAttributes.addFlashAttribute(
                    "error", "Unable to create the staff account.");
        }

        return "redirect:/staff/accounts";
    }
}