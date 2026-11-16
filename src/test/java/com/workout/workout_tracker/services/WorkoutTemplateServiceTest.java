package com.workout.workout_tracker.services;

import com.workout.workout_tracker.entity.*;
import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.repository.ExerciseRepository;
import com.workout.workout_tracker.repository.UserRepository;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.repository.WorkoutTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WorkoutTemplateServiceTest {

    @Mock
    private WorkoutTemplateRepository workoutTemplateRepository;

    @Mock
    private WorkoutSessionRepository workoutSessionRepository;

    @Mock
    private ExerciseRepository exerciseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WorkoutTemplateService workoutTemplateService;

    @Test
    public void createTemplate_shouldReturnSavedTemplate_withNoExercises() {
        User user = new User();
        user.setUsername("testuser");
        user.setId(1L);

        WorkoutTemplate workoutTemplate = new WorkoutTemplate();
        workoutTemplate.setTemplateExercises(List.of());

        workoutTemplateService.createTemplate(workoutTemplate, user);

        assertEquals(0, workoutTemplate.getTemplateExercises().size());
        verify(workoutTemplateRepository).save(workoutTemplate);

    }

    @Test
    public void createTemplate_shouldReturnSavedTemplate_withExercises() {
        User user = new User();
        user.setUsername("testuser");
        user.setId(1L);

        List<TemplateExercise> temp = List.of(new TemplateExercise());

        WorkoutTemplate workoutTemplate = new WorkoutTemplate();
        workoutTemplate.setTemplateExercises(temp);

        workoutTemplateService.createTemplate(workoutTemplate, user);

        assertEquals(1, workoutTemplate.getTemplateExercises().size());
        verify(workoutTemplateRepository).save(workoutTemplate);

    }

    @Test
    public void startWorkoutFromTemplate_ShouldThrowException_SinceTemplateNotFound() {
        WorkoutTemplate temp = new WorkoutTemplate();
        temp.setId(1L);
        User user = new User();
        user.setUsername("user");

        assertThrows(ResourceNotFoundException.class, ()-> {
            workoutTemplateService.startWorkoutFromTemplate(99L, user);
        });
    }

    @Test
    public void startWorkoutFromTemplate_ShouldSaveBothSessionsAndExercises_SinceTemplateWasFound() {

        User user = new User();
        user.setUsername("user");

        WorkoutTemplate temp = new WorkoutTemplate();
        temp.setId(1L);
        temp.setUser(user);


        WorkoutSession workoutSession = new WorkoutSession();
        workoutSession.setUser(user);
        workoutSession.setId(1L);


        Exercise exercise = new Exercise();
        exercise.setWorkoutSession(workoutSession);


        List<Exercise> exercises = List.of(exercise);

        TemplateExercise blueprint = new TemplateExercise();
        blueprint.setName("Bench Press");
        blueprint.setSets(3);
        blueprint.setReps(10);

        temp.setTemplateExercises(List.of(blueprint));

        when(workoutTemplateRepository.findById(temp.getId())).thenReturn(Optional.of(temp));
        when(workoutSessionRepository.save(any(WorkoutSession.class))).thenReturn(workoutSession);
        when(exerciseRepository.saveAll(anyList())).thenReturn(exercises);

        workoutTemplateService.startWorkoutFromTemplate(1L, user);

        verify(workoutSessionRepository).save(any(WorkoutSession.class));
        verify(exerciseRepository).saveAll(anyList());
    }
}
