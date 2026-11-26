package com.workout.workout_tracker.dtos;

public record TemplateExerciseResponseDTO(
        Long id,
        String name,
        int sets,
        int reps
) {
}
