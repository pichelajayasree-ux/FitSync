
package com.fitsync.fitsync;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DietController {

    private final UserRepository userRepository;

    public DietController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/diet")
    public String showDietPage(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/register";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.removeAttribute("userId");
            return "redirect:/register";
        }

        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("fitnessGoal", user.getFitnessGoal());
        model.addAttribute("foodPreference", user.getFoodPreference());

        model.addAttribute("pcosSupport",
                "true".equalsIgnoreCase(user.getPcosSupport())
                        || "yes".equalsIgnoreCase(user.getPcosSupport()));

        return "diet";
    }
}
