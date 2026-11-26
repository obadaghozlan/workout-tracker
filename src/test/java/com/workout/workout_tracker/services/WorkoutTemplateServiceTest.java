package com.workout.workout_tracker.services;

import com.workout.workout_tracker.dtos.TemplateExerciseRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import com.workout.workout_tracker.dtos.WorkoutTemplateRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutTemplateResponseDTO;
import com.workout.workout_tracker.entity.*;
import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.repository.ExerciseRepository;
import com.workout.workout_tracker.repository.UserRepository;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.repository.WorkoutTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @InjectMocks
    private WorkoutTemplateService workoutTemplateService;

    @Test
    public void createTemplate_shouldReturnSavedTemplate_withNoExercises() {
        User user = new User();
        user.setUsername("testuser");
        user.setId(1L);

        WorkoutTemplateRequestDTO request = new WorkoutTemplateRequestDTO("Push Day", List.of());

        // Simulate the database: return the entity that was passed in, with a generated id
        when(workoutTemplateRepository.save(any(WorkoutTemplate.class))).thenAnswer(inv -> {
            WorkoutTemplate t = inv.getArgument(0);
            t.setId(10L);
            return t;
        });

        WorkoutTemplateResponseDTO response = workoutTemplateService.createTemplate(request, user);

        assertEquals(10L, response.id());
        assertEquals("Push Day", response.name());
        assertEquals(0, response.exercises().size());
    }

    @Test
    public void createTemplate_shouldReturnSavedTemplate_withExercises() {
        User user = new User();
        user.setUsername("testuser");
        user.setId(1L);

        WorkoutTemplateRequestDTO request = new WorkoutTemplateRequestDTO("Push Day", List.of(
                new TemplateExerciseRequestDTO("Bench Press", 4, 8),
                new TemplateExerciseRequestDTO("Overhead Press", 3, 10)));

        when(workoutTemplateRepository.save(any(WorkoutTemplate.class))).thenAnswer(inv -> {
            WorkoutTemplate t = inv.getArgument(0);
            t.setId(10L);
            long nextId = 100L;
            for (TemplateExercise e : t.getTemplateExercises()) {
                e.setId(nextId++);
            }
            return t;
        });

        WorkoutTemplateResponseDTO response = workoutTemplateService.createTemplate(request, user);

        assertEquals(10L, response.id());
        assertEquals(2, response.exercises().size());
        assertEquals("Bench Press", response.exercises().get(0).name());
        assertEquals(4, response.exercises().get(0).sets());
        assertEquals(100L, response.exercises().get(0).id());
        assertEquals("Overhead Press", response.exercises().get(1).name());
    }

    @Test
    public void createTemplate_shouldLinkEveryExerciseToTheTemplateAndUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setId(1L);

        WorkoutTemplateRequestDTO request = new WorkoutTemplateRequestDTO("Push Day", List.of(
                new TemplateExerciseRequestDTO("Bench Press", 4, 8)));

        when(workoutTemplateRepository.save(any(WorkoutTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        workoutTemplateService.createTemplate(request, user);

        ArgumentCaptor<WorkoutTemplate> captor = ArgumentCaptor.forClass(WorkoutTemplate.class);
        verify(workoutTemplateRepository).save(captor.capture());
        WorkoutTemplate saved = captor.getValue();

        assertEquals(user, saved.getUser());
        // template_id is NOT NULL in the database, so every exercise must point back to its template
        for (TemplateExercise e : saved.getTemplateExercises()) {
            assertSame(saved, e.getWorkoutTemplate());
        }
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
        user.setId(1L);

        WorkoutTemplate temp = new WorkoutTemplate();
        temp.setId(1L);
        temp.setUser(user);


        WorkoutSession workoutSession = new WorkoutSession();
        workoutSession.setUser(user);
        workoutSession.setId(1L);

        TemplateExercise blueprint = new TemplateExercise();
        blueprint.setName("Bench Press");
        blueprint.setSets(3);
        blueprint.setReps(10);

        temp.setTemplateExercises(List.of(blueprint));

        // Only matches if the service looks the template up by BOTH template id and the current user's id
        when(workoutTemplateRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(temp));
        when(workoutSessionRepository.save(any(WorkoutSession.class))).thenReturn(workoutSession);
        // Like the database, give each saved exercise a generated id
        when(exerciseRepository.saveAll(anyList())).thenAnswer(inv -> {
            List<Exercise> saved = inv.getArgument(0);
            saved.forEach(e -> e.setId(100L));
            return saved;
        });

        WorkoutSessionResponseDTO response = workoutTemplateService.startWorkoutFromTemplate(1L, user);

        assertEquals(1, response.exercises().size());
        assertEquals("Bench Press", response.exercises().get(0).name());

        verify(workoutSessionRepository).save(any(WorkoutSession.class));
        verify(exerciseRepository).saveAll(anyList());
    }
}
