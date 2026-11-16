package com.workout.workout_tracker.dtos;

import java.time.LocalDate;
import java.util.List;

public record WorkoutSessionResponseDTO(
        long id,
        LocalDate date,
        String gymLocation,
        int durationMinutes,
        String notes,
        List<ExerciseResponseDTO> exercises) {

}
