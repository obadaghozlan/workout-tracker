package com.workout.workout_tracker.repository;

import java.util.List;
import java.util.Optional;

import com.workout.workout_tracker.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    List<Exercise> findByWorkoutSessionId(long sessionId);

    @Query("SELECT MAX(e.weightKg) FROM Exercise e where LOWER(e.name)=LOWER(:name) AND e.workoutSession.user.id=:userId")
    Optional<Double> findMaxWeight(@Param("name")String name, @Param("userId") Long user_id);

}
