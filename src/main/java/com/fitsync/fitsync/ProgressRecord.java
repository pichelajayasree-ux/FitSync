
package com.fitsync.fitsync;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "progress_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "tracking_date"}
                )
        }
)
public class ProgressRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "tracking_date", nullable = false)
    private LocalDate trackingDate;

    private int water;

    private boolean walking;
    private boolean strengthTraining;
    private boolean yoga;
    private boolean cardio;

    private boolean workoutPlanCompleted;

    private boolean breakfast;
    private boolean lunch;
    private boolean snacks;
    private boolean dinner;

    private Double weight;

    public ProgressRecord() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getTrackingDate() {
        return trackingDate;
    }

    public void setTrackingDate(LocalDate trackingDate) {
        this.trackingDate = trackingDate;
    }

    public int getWater() {
        return water;
    }

    public void setWater(int water) {
        this.water = water;
    }

    public boolean isWalking() {
        return walking;
    }

    public void setWalking(boolean walking) {
        this.walking = walking;
    }

    public boolean isStrengthTraining() {
        return strengthTraining;
    }

    public void setStrengthTraining(boolean strengthTraining) {
        this.strengthTraining = strengthTraining;
    }

    public boolean isYoga() {
        return yoga;
    }

    public void setYoga(boolean yoga) {
        this.yoga = yoga;
    }

    public boolean isCardio() {
        return cardio;
    }

    public void setCardio(boolean cardio) {
        this.cardio = cardio;
    }

    public boolean isWorkoutPlanCompleted() {
        return workoutPlanCompleted;
    }

    public void setWorkoutPlanCompleted(boolean workoutPlanCompleted) {
        this.workoutPlanCompleted = workoutPlanCompleted;
    }

    public boolean isBreakfast() {
        return breakfast;
    }

    public void setBreakfast(boolean breakfast) {
        this.breakfast = breakfast;
    }

    public boolean isLunch() {
        return lunch;
    }

    public void setLunch(boolean lunch) {
        this.lunch = lunch;
    }

    public boolean isSnacks() {
        return snacks;
    }

    public void setSnacks(boolean snacks) {
        this.snacks = snacks;
    }

    public boolean isDinner() {
        return dinner;
    }

    public void setDinner(boolean dinner) {
        this.dinner = dinner;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }
}
