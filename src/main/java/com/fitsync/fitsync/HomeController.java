
package com.fitsync.fitsync;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Controller
public class HomeController {

    private final UserRepository userRepository;
    private final ProgressRepository progressRepository;

    public HomeController(
            UserRepository userRepository,
            ProgressRepository progressRepository) {

        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
    }

    @GetMapping("/")
    public String home(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("userId");

        LocalDate today = LocalDate.now();

        model.addAttribute("hasUser", false);

        if (userId == null) {
            return "index";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.removeAttribute("userId");
            return "index";
        }

        model.addAttribute("hasUser", true);
        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("fitnessGoal", user.getFitnessGoal());

        // BMI Calculation
        double height = user.getHeight();
        double weight = user.getWeight();

        double bmi = 0;
        String bmiCategory = "Not available";

        if (height > 0 && weight > 0) {

            bmi = weight / Math.pow(height / 100.0, 2);
            bmi = Math.round(bmi * 100.0) / 100.0;

            if (bmi < 18.5) {
                bmiCategory = "Underweight";
            } else if (bmi < 25) {
                bmiCategory = "Normal Weight";
            } else if (bmi < 30) {
                bmiCategory = "Overweight";
            } else {
                bmiCategory = "Obese";
            }
        }

        model.addAttribute("bmi", bmi);
        model.addAttribute("bmiCategory", bmiCategory);

        // Workout Week Calculation
        LocalDate registrationDate = user.getRegistrationDate();

        if (registrationDate == null) {
            registrationDate = today;
        }

        long daysPassed = ChronoUnit.DAYS.between(
                registrationDate, today);

        int currentWeek = Math.min(
                4, (int) (daysPassed / 7) + 1);

        model.addAttribute("currentWeek", currentWeek);

        // Load Today's Progress
        ProgressRecord progress = progressRepository
                .findByUserIdAndTrackingDate(userId, today)
                .orElse(null);

        // Debugging Output
        System.out.println("========== HOME DASHBOARD DEBUG ==========");
        System.out.println("HOME USER ID: " + userId);
        System.out.println("HOME DATE: " + today);
        System.out.println("PROGRESS FOUND: " + (progress != null));

        int water = 0;
        int workoutDone = 0;
        int mealDone = 0;
        int planDone = 0;

        if (progress != null) {

            water = progress.getWater();

            if (progress.isWalking()) workoutDone++;
            if (progress.isStrengthTraining()) workoutDone++;
            if (progress.isYoga()) workoutDone++;
            if (progress.isCardio()) workoutDone++;

            if (progress.isBreakfast()) mealDone++;
            if (progress.isLunch()) mealDone++;
            if (progress.isSnacks()) mealDone++;
            if (progress.isDinner()) mealDone++;

            if (progress.isWorkoutPlanCompleted()) {
                planDone = 1;
            }

            System.out.println("WATER: " + water);
            System.out.println("WORKOUTS: " + workoutDone);
            System.out.println("MEALS: " + mealDone);
            System.out.println("WORKOUT PLAN COMPLETED: " + planDone);

        } else {
            System.out.println("NO PROGRESS RECORD FOUND FOR TODAY");
        }

        // Daily Progress Percentage (17 total items)
        int percentage = (int) Math.round(
                (workoutDone + mealDone
                        + Math.min(water, 8) + planDone)
                        / 17.0 * 100
        );

        model.addAttribute("water", water);
        model.addAttribute("workoutDone", workoutDone);
        model.addAttribute("mealDone", mealDone);
        model.addAttribute("dailyPercentage", percentage);

        System.out.println("DAILY PERCENTAGE: " + percentage);
        System.out.println("==========================================");

        return "index";
    }
}
