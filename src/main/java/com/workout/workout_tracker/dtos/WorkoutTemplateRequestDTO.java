package com.workout.workout_tracker.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record WorkoutTemplateRequestDTO(
        @NotBlank String name,
        @Valid @NotEmpty List<TemplateExerciseRequestDTO> exercises
) {
}
