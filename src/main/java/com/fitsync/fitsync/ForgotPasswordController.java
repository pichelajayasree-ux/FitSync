
package com.fitsync.fitsync;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Controller
public class ForgotPasswordController {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public ForgotPasswordController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String resetPassword(
            @RequestParam String email,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Model model) {

        // Check whether passwords match
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error",
                    "Passwords do not match. Please try again.");
            return "forgot-password";
        }

        // Check password length
        if (newPassword.length() < 8) {
            model.addAttribute("error",
                    "Password must contain at least 8 characters.");
            return "forgot-password";
        }

        // Find registered users with this email
        List<User> users =
                userRepository.findAllByEmailIgnoreCaseOrderByIdDesc(email);

        if (users.isEmpty()) {
            model.addAttribute("error",
                    "Email not found. Please register first.");
            return "forgot-password";
        }

        // Update the latest matching account
        User user = users.get(0);

        // Encrypt the new password
        user.setPassword(passwordEncoder.encode(newPassword));

        // Save updated password
        userRepository.save(user);

        return "redirect:/login?resetSuccess";
    }
}
