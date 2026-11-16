package com.workout.workout_tracker.repository;

import com.workout.workout_tracker.entity.Exercise;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.entity.WorkoutSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class ExerciseRepositoryTest {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByWorkoutSessionId_shouldReturnEmpty_whenSessionIdDoesntExist() {

        List<Exercise> result = exerciseRepository.findByWorkoutSessionId(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByWorkoutSessionId_shouldReturnNonEmptyList_SinceWorkoutSessionIsNotEmpty() {

        User user = new User();
        user.setUsername("Real User");
        userRepository.save(user);


        WorkoutSession session = new WorkoutSession();
        session.setUser(user);
        workoutSessionRepository.save(session);

        Exercise exercise = new Exercise();
        exercise.setName("Real Exercise");
        exercise.setWorkoutSession(session);

        exerciseRepository.save(exercise);

        List<Exercise> result = exerciseRepository.findByWorkoutSessionId(session.getId());

        assertEquals(1, result.size());
    }

    @Test
    void findMaxWeight_shouldReturnEmpty_sinceExerciseDoesntExist() {
        Optional<Double> result = exerciseRepository.findMaxWeight("fake", 99L);
        assertTrue(result.isEmpty());
    }

    @Test
    void findMaxWeight_shouldReturnEmpty_sinceUserDoesntExist() {

        User user = new User();
        user.setName("obada");
        userRepository.save(user);

        WorkoutSession session = new WorkoutSession();
        session.setUser(user);
        workoutSessionRepository.save(session);

        Exercise exercise = new Exercise();
        exercise.setName("Real Exercise");
        exercise.setWorkoutSession(session);
        exerciseRepository.save(exercise);

        Optional<Double> result = exerciseRepository.findMaxWeight(exercise.getName(), 99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findMaxWeight_shouldReturnIsPresent_sinceUserExistAndSeExerciseExist() {
        User user = new User();
        user.setName("obada");
        userRepository.save(user);


        WorkoutSession session = new WorkoutSession();
        session.setUser(user);
        workoutSessionRepository.save(session);

        Exercise exercise = new Exercise();
        exercise.setName("Real Exercise");
        exercise.setWorkoutSession(session);
        exercise.setWeightKg(100);
        exerciseRepository.save(exercise);

        Optional<Double> result = exerciseRepository.findMaxWeight(exercise.getName(), user.getId());

        assertEquals(100, result.get().doubleValue());

    }

}
