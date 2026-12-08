
package com.fitsync.fitsync;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Controller
public class WorkoutController {

    private final UserRepository userRepository;

    public WorkoutController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/workout")
    public String showWorkoutPage(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/register";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.removeAttribute("userId");
            return "redirect:/register";
        }

        LocalDate registrationDate = user.getRegistrationDate();

        if (registrationDate == null) {
            registrationDate = LocalDate.now();
            user.setRegistrationDate(registrationDate);
            userRepository.save(user);
        }

        long daysPassed = ChronoUnit.DAYS.between(
                registrationDate, LocalDate.now());

        int currentWeek = (int) (daysPassed / 7) + 1;

        if (currentWeek > 4) {
            currentWeek = 4;
        }

        model.addAttribute("gender", user.getGender());
        model.addAttribute("fitnessGoal", user.getFitnessGoal());
        model.addAttribute("pcosSupport",
                "true".equalsIgnoreCase(user.getPcosSupport()));
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("currentWeek", currentWeek);

        return "workout";
    }
}
