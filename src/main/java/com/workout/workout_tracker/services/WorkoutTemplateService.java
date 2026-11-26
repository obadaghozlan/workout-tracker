package com.workout.workout_tracker.services;

import com.workout.workout_tracker.dtos.*;
import com.workout.workout_tracker.entity.*;
import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.repository.ExerciseRepository;
import com.workout.workout_tracker.repository.UserRepository;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.repository.WorkoutTemplateRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkoutTemplateService {

    private final WorkoutTemplateRepository workoutTemplateRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final ExerciseRepository exerciseRepository;


    public WorkoutTemplateService(WorkoutTemplateRepository workoutTemplateRepository, WorkoutSessionRepository workoutSessionRepository, ExerciseRepository exerciseRepository) {
        this.workoutTemplateRepository = workoutTemplateRepository;
        this.workoutSessionRepository = workoutSessionRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional
    public WorkoutSessionResponseDTO startWorkoutFromTemplate(Long tempId, User currentUser) {
        WorkoutTemplate template = workoutTemplateRepository.findByIdAndUserId(tempId, currentUser.getId()).
                orElseThrow(() -> new ResourceNotFoundException("Invalid Template Id"));

        WorkoutSession workoutSession = new WorkoutSession();
        workoutSession.setUser(currentUser);
        workoutSession.setDate(LocalDate.now());

        WorkoutSession savedSession = workoutSessionRepository.save(workoutSession);

        List<Exercise> exercises = template.getTemplateExercises().stream().map(blueprint -> {
            Exercise exercise = new Exercise();
            exercise.setName(blueprint.getName());
            exercise.setSets(blueprint.getSets());
            exercise.setReps(blueprint.getReps());
            exercise.setWeightKg(0.0);
            exercise.setWorkoutSession(savedSession);
            return exercise;
                }).toList();

        exerciseRepository.saveAll(exercises);
        savedSession.setExercises(exercises);

        List<ExerciseResponseDTO> exerciseResponseDTOS = savedSession.getExercises().stream()
                .map( e -> new ExerciseResponseDTO(e.getId(), e.getName(), e.getSets(), e.getReps(), e.getWeightKg())).toList();
        WorkoutSessionResponseDTO responseDTO = new WorkoutSessionResponseDTO(
                savedSession.getId(),
                savedSession.getDate(),
                savedSession.getGymLocation(),
                savedSession.getDurationMinutes(),
                savedSession.getNotes(),
                exerciseResponseDTOS
        );

        return responseDTO;

    }

    public WorkoutTemplateResponseDTO createTemplate(WorkoutTemplateRequestDTO temp, User currentUser) {
        WorkoutTemplate workoutTemplate = new WorkoutTemplate();
        workoutTemplate.setName(temp.name());
        workoutTemplate.setUser(currentUser);

        List<TemplateExercise> tempEx = temp.exercises().stream()
                        .map(e -> {
                            TemplateExercise templateExercise = new TemplateExercise();
                            templateExercise.setName(e.name());
                            templateExercise.setSets(e.sets());
                            templateExercise.setReps(e.reps());
                            templateExercise.setWorkoutTemplate(workoutTemplate);
                            return templateExercise;
                        }).toList();

        workoutTemplate.setTemplateExercises(tempEx);

        WorkoutTemplate saved = workoutTemplateRepository.save(workoutTemplate);


        List<TemplateExerciseResponseDTO> templateExerciseResponseDTOS = saved.getTemplateExercises().stream()
                .map(e -> new TemplateExerciseResponseDTO(e.getId(), e.getName(), e.getSets(), e.getReps())).toList();

        return new WorkoutTemplateResponseDTO(saved.getId(), saved.getName(), templateExerciseResponseDTOS);
    }
}
