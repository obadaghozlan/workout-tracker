package com.workout.workout_tracker.services;

import com.workout.workout_tracker.dtos.ExerciseRequestDTO;
import com.workout.workout_tracker.dtos.ExerciseResponseDTO;
import com.workout.workout_tracker.entity.Exercise;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.entity.WorkoutSession;
import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.repository.ExerciseRepository;
import com.workout.workout_tracker.repository.UserRepository;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExerciseServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;

    @InjectMocks
    private ExerciseService exerciseService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkoutSessionRepository workoutSessionRepository;


    @Test
    public void getAllExercises_ShouldReturnEmpty_SinceNoExercisesExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("testUser");

            User user = new User();
            user.setUsername("testUser");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);

            when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(1L, user.getId())).thenReturn(Optional.of(workoutSession));

            List<ExerciseResponseDTO> result = exerciseService.getAllExercies(1L);

            assertTrue(result.isEmpty());
        }
    }

    @Test
    public void getAllExercises_shouldReturnListOf_WhereLengthIsBiggerThanZero() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            Exercise exercise = new Exercise();
            exercise.setName("exercise1");
            exercise.setWorkoutSession(workoutSession);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(workoutSession));
            when(exerciseRepository.findByWorkoutSessionId(1L)).thenReturn(List.of(exercise));

            List<ExerciseResponseDTO> result = exerciseService.getAllExercies(workoutSession.getId());

            assertTrue(!result.isEmpty());
        }
    }

    @Test
    public void deleteExercise_ShouldThrowResourceNotFoundException_SinceExerciseDoesNotExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("testuser");

            User user = new User();
            user.setUsername("testuser");

            Long fakeExerciseId = 99L;
            Exercise exercise = new Exercise();
            exercise.setId(fakeExerciseId);

            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(fakeExerciseId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                exerciseService.deleteExercise(fakeExerciseId);
            });

        }
    }

    @Test
    public void deleteExercise_deleteByIdMustBeCalledFromRepo() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);


            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            Exercise exercise = new Exercise();
            exercise.setName("exercise1");
            exercise.setId(1L);
            exercise.setWorkoutSession(workoutSession);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(exercise.getId())).thenReturn(Optional.of(exercise));


            exerciseService.deleteExercise(exercise.getId());

            verify(exerciseRepository).delete(exercise);

        }
    }

    @Test
    public void updateExercise_shouldReturnResourceNotFoundException_SinceExerciseNotFound() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setId(1L);
            user.setUsername("usertest");


            ExerciseRequestDTO exerciseRequestDTO = new ExerciseRequestDTO("new", 3, 10, 75);


            when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(99L)).thenReturn(Optional.empty());


            assertThrows(ResourceNotFoundException.class, () -> {
                exerciseService.updateExercise(99L, exerciseRequestDTO);
            });

        }
    }

    @Test
    public void updateExercise_shouldCallSaveMethodFromRepo_sinceExerciseExist() {
        try (MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setId(1L);
            user.setUsername("usertest");

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);

            Exercise exercise = new Exercise();
            exercise.setId(1L);
            exercise.setWorkoutSession(workoutSession);

            ExerciseRequestDTO exerciseRequestDTO = new ExerciseRequestDTO("new", 3, 10, 75);


            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(exerciseRepository.findById(1L)).thenReturn(Optional.of(exercise));
            when(exerciseRepository.save(any())).thenReturn(exercise);


            exerciseService.updateExercise(1L, exerciseRequestDTO);

            verify(exerciseRepository).save(exercise);

        }
    }


    @Test
    public void addExerciseToSession_shouldThrowAnException_SinceSessionDoesntExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);
            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setId(1L);
            user.setUsername("usertest");


            List<ExerciseRequestDTO> req = List.of(new ExerciseRequestDTO("exercise1", 3, 10, 75));

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));

            assertThrows( ResourceNotFoundException.class , () -> {
                exerciseService.addExerciseToSession(99L, req);
            });

        }
    }

    @Test
    public void addExerciseToSession_shouldCallTheSaveMethod_SinceSessionExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);
            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setId(1L);
            user.setUsername("usertest");

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            Exercise exercise = new Exercise();
            exercise.setWorkoutSession(workoutSession);
            exercise.setId(1L);

            List<ExerciseRequestDTO> req = List.of(new ExerciseRequestDTO("exercise1", 3, 10, 75));

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(workoutSession));
            when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);


            exerciseService.addExerciseToSession(1L, req);

            verify(exerciseRepository).save(any(Exercise.class));


        }
    }

    @Test
    public void getPersonalRecord_shouldThrowException_ExerciseNotFound() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);
            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setId(1L);
            user.setUsername("usertest");

            Exercise fakeExercise = new Exercise();
            fakeExercise.setName("fake");

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));

            assertThrows(ResourceNotFoundException.class, () -> {
                exerciseService.getPersonalRecord(fakeExercise.getName());
            });
        }
    }

    @Test
    public void getPersonalRecord_shouldCallFindMaxWeightFromRepo_SinceExerciseIsFound() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);
            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setId(1L);
            user.setUsername("usertest");

            Exercise exercise = new Exercise();
            exercise.setName("exercise1");
            exercise.setWeightKg(100);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(exerciseRepository.findMaxWeight("exercise1", 1L)).thenReturn(Optional.of(100.0));


            Double pr = exerciseService.getPersonalRecord(exercise.getName());
            assertEquals(100.0, pr);
            verify(exerciseRepository).findMaxWeight(exercise.getName(), user.getId());



        }
    }
}

