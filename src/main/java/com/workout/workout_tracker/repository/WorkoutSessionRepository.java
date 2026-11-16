package com.workout.workout_tracker.repository;

import java.util.List;
import java.util.Optional;

import com.workout.workout_tracker.entity.WorkoutSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    List<WorkoutSession> findByUserId(Long id);

    Optional<WorkoutSession> findByIdAndUserId(Long id, Long userId);

}
