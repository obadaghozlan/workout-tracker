package com.workout.workout_tracker.dtos;


import java.util.List;

public record WorkoutTemplateResponseDTO(
        Long id,
        String name,
        List<TemplateExerciseResponseDTO> exercises
) {
}
