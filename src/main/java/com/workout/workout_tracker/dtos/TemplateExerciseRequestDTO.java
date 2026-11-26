package com.workout.workout_tracker.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TemplateExerciseRequestDTO(
        @NotBlank String name,
        @Positive int sets,
        @Positive int reps
) {
}
