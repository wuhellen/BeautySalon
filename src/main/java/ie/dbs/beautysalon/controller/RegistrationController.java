package ie.dbs.beautysalon.controller;

import ie.dbs.beautysalon.service.RegistrationService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(
            RegistrationService registrationService) {

        this.registrationService = registrationService;
    }

    // Displays the customer registration page
    @GetMapping("/register")
    public String register() {

        return "register";
    }

    // Processes new customer registrations
    @PostMapping("/register")
    public String registerCustomer(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        try {

            registrationService.registerCustomer(
                    name,
                    email,
                    phone,
                    password,
                    confirmPassword
            );

            // Redirects successful registrations to the login page
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Account created successfully. Please log in."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            // Displays registration validation errors
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            // Handles database constraint violations
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to create the account. Please check your details."
            );
        }

        // Preserves non-sensitive information after validation failure
        redirectAttributes.addFlashAttribute("name", name);
        redirectAttributes.addFlashAttribute("email", email);
        redirectAttributes.addFlashAttribute("phone", phone);

        return "redirect:/register";
    }
}