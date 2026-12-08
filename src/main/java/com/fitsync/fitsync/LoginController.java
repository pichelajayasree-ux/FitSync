
package com.fitsync.fitsync;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Controller
public class LoginController {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {

        // Clear the previous user's login session
        session.removeAttribute("userId");

        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        // Clear any previous login before checking credentials
        session.removeAttribute("userId");

        String cleanEmail = email.trim();

        List<User> users =
                userRepository.findAllByEmailIgnoreCaseOrderByIdDesc(cleanEmail);

        for (User user : users) {

            if (user.getPassword() != null &&
                    passwordEncoder.matches(password, user.getPassword())) {

                // Store the ID of the account whose password matches
                session.setAttribute("userId", user.getId());

                return "redirect:/";
            }
        }

        model.addAttribute("error",
                "Invalid email or password. Please try again.");

        return "login";
    }
}
