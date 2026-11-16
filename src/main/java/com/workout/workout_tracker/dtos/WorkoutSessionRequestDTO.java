package com.workout.workout_tracker.dtos;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WorkoutSessionRequestDTO(
        @NotNull LocalDate date,
        @NotNull String gymLocation,
        @Positive int durationMinutes,
        @NotNull String notes,
        List<ExerciseRequestDTO> exercises) {

}
