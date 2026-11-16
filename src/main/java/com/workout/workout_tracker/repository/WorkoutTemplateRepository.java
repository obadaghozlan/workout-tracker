package com.workout.workout_tracker.repository;

import com.workout.workout_tracker.entity.WorkoutTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutTemplateRepository extends JpaRepository<WorkoutTemplate, Long> {
}
