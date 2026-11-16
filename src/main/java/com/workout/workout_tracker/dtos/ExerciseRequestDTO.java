package com.workout.workout_tracker.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ExerciseRequestDTO(
        @NotNull @NotBlank String name,
        @Positive int sets,
        @Positive int reps,
        @NotNull double weightKg) {

}
