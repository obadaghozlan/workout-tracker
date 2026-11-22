package com.workout.workout_tracker.repository;

import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.entity.WorkoutSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class WorkoutSessionRepositoryTest {

    @Autowired
    private WorkoutSessionRepository workoutSessionRepository;

    @Autowired
    private  UserRepository userRepository;



    @Test
    void findByUserId_ShouldReturnEmptyList_SinceNoWorkoutSessionSaved() {
        Page<WorkoutSession> sessions = workoutSessionRepository.findByUserId(99L, PageRequest.of(0,10));
        assertEquals(0, sessions.getTotalElements());
    }

    @Test
    void findByUserId_ShouldReturnListOfWorkoutSession() {
        User user = new User();
        user.setUsername("obada");
        User savedUser = userRepository.save(user);

        WorkoutSession session = new WorkoutSession();
        session.setUser(savedUser);


        workoutSessionRepository.save(session);

        assertEquals(1, workoutSessionRepository.findByUserId(savedUser.getId(), PageRequest.of(0,10)).getTotalElements());
    }

    @Test
    void findByIdAndUserId_shouldReturnEmpty_SinceUserDoesntExist() {
        User user = new User();
        user.setUsername("fakeUser");
        userRepository.save(user);

        WorkoutSession session = new WorkoutSession();
        session.setUser(user);

        workoutSessionRepository.save(session);

        Optional<WorkoutSession> sessionWithNoUser = workoutSessionRepository.findByIdAndUserId(session.getId(), 99L);

        assertTrue(sessionWithNoUser.isEmpty());
    }

    @Test
    void findByIdAndUserId_ShouldReturnEmpty_SinceSessionIdDoesntExist() {
        User user = new User();
        user.setUsername("obada");
        userRepository.save(user);

        WorkoutSession session = new WorkoutSession();
        session.setUser(user);

        workoutSessionRepository.save(session);

        Optional<WorkoutSession> result = workoutSessionRepository.findByIdAndUserId(999L, user.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void findByIdAndUserId_ShouldReturnPresent_SinceUserExistAndHasSessions() {
        User user = new User();
        user.setUsername("obada");
        userRepository.save(user);

        WorkoutSession session = new WorkoutSession();
        session.setUser(user);
        workoutSessionRepository.save(session);

        Optional<WorkoutSession> result = workoutSessionRepository.findByIdAndUserId(session.getId(), user.getId());

        assertTrue(result.isPresent());

    }

}
