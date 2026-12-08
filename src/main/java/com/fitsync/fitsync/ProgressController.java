
package com.fitsync.fitsync;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class ProgressController {

    private final UserRepository userRepository;
    private final ProgressRepository progressRepository;

    public ProgressController(
            UserRepository userRepository,
            ProgressRepository progressRepository) {
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
    }

    @GetMapping("/progress")
    public String progress(HttpSession session, Model model) {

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

        return "progress";
    }

    @GetMapping("/progress/load")
    @ResponseBody
    public ProgressRecord loadProgress(
            @RequestParam LocalDate date,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("Please register first.");
        }

        return progressRepository
                .findByUserIdAndTrackingDate(userId, date)
                .orElseGet(() -> {
                    ProgressRecord record = new ProgressRecord();
                    record.setUserId(userId);
                    record.setTrackingDate(date);
                    return record;
                });
    }

    @PostMapping("/progress/save")
    @ResponseBody
    public String saveProgress(
            @RequestParam LocalDate date,
            @RequestParam int water,
            @RequestParam boolean walking,
            @RequestParam boolean strengthTraining,
            @RequestParam boolean yoga,
            @RequestParam boolean cardio,
            @RequestParam boolean breakfast,
            @RequestParam boolean lunch,
            @RequestParam boolean snacks,
            @RequestParam boolean dinner,
            @RequestParam(required = false) Double weight,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("Please register first.");
        }

        if (!userRepository.existsById(userId)) {
            session.removeAttribute("userId");
            throw new IllegalStateException("User not found.");
        }

        if (water < 0 || water > 20) {
            throw new IllegalArgumentException("Invalid water intake.");
        }

        if (weight != null && (weight <= 0 || weight > 500)) {
            throw new IllegalArgumentException("Invalid weight.");
        }

        ProgressRecord record = progressRepository
                .findByUserIdAndTrackingDate(userId, date)
                .orElseGet(ProgressRecord::new);

        record.setUserId(userId);
        record.setTrackingDate(date);
        record.setWater(water);

        record.setWalking(walking);
        record.setStrengthTraining(strengthTraining);
        record.setYoga(yoga);
        record.setCardio(cardio);

        record.setBreakfast(breakfast);
        record.setLunch(lunch);
        record.setSnacks(snacks);
        record.setDinner(dinner);

        record.setWeight(weight);

        progressRepository.save(record);

        return "Progress saved successfully!";
    }

    // Save or update workout-plan completion
    @PostMapping("/progress/workout-complete")
    @ResponseBody
    public String markWorkoutComplete(
            @RequestParam LocalDate date,
            @RequestParam boolean completed,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("Please login first.");
        }

        if (!userRepository.existsById(userId)) {
            session.removeAttribute("userId");
            throw new IllegalStateException("User not found.");
        }

        ProgressRecord record = progressRepository
                .findByUserIdAndTrackingDate(userId, date)
                .orElseGet(ProgressRecord::new);

        record.setUserId(userId);
        record.setTrackingDate(date);
        record.setWorkoutPlanCompleted(completed);

        progressRepository.save(record);

        return completed
                ? "Workout plan marked as completed!"
                : "Workout plan completion removed.";
    }

    @PostMapping("/progress/reset")
    @ResponseBody
    public String resetProgress(
            @RequestParam LocalDate date,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("Please register first.");
        }

        progressRepository
                .findByUserIdAndTrackingDate(userId, date)
                .ifPresent(progressRepository::delete);

        return "Daily progress reset successfully!";
    }
}
