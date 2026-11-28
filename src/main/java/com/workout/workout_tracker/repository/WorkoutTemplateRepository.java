package com.workout.workout_tracker.repository;

import com.workout.workout_tracker.entity.WorkoutTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutTemplateRepository extends JpaRepository<WorkoutTemplate, Long> {

    Optional<WorkoutTemplate> findByIdAndUserId(Long id, Long userId);
    List<WorkoutTemplate> findAllByUserId(Long userId);
}
