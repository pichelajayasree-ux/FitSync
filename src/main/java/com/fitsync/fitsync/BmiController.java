
package com.fitsync.fitsync;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BmiController {

    private final UserRepository userRepository;

    public BmiController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/bmi")
    public String calculateBMI(HttpSession session, Model model) {

        // Get the ID of the currently registered user
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/register";
        }

        // Retrieve that user's details from MySQL
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.removeAttribute("userId");
            return "redirect:/register";
        }

        double weight = user.getWeight();
        double height = user.getHeight();

        if (weight <= 0 || height <= 0) {
            model.addAttribute("error",
                    "Please enter valid height and weight in your profile.");
            model.addAttribute("user", user);
            return "bmi";
        }

        double heightInMeters = height / 100.0;
        double bmi = weight / (heightInMeters * heightInMeters);

        String category;

        if (bmi < 18.5) {
            category = "Underweight";
        } else if (bmi < 25) {
            category = "Normal Weight";
        } else if (bmi < 30) {
            category = "Overweight";
        } else {
            category = "Obese";
        }

        model.addAttribute("bmi", String.format("%.2f", bmi));
        model.addAttribute("category", category);
        model.addAttribute("weight", weight);
        model.addAttribute("height", height);
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("user", user);

        return "bmi";
    }
}
