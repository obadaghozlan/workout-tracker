package com.workout.workout_tracker.dtos;

public record ExerciseResponseDTO(long id,
        String name,
        int sets,
        int reps,
        double weightKg) {

}
