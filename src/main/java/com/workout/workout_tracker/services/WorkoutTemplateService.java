package com.workout.workout_tracker.services;

import com.workout.workout_tracker.entity.*;
import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.repository.ExerciseRepository;
import com.workout.workout_tracker.repository.UserRepository;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.repository.WorkoutTemplateRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkoutTemplateService {

    private final WorkoutTemplateRepository workoutTemplateRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;


    public WorkoutTemplateService(WorkoutTemplateRepository workoutTemplateRepository, WorkoutSessionRepository workoutSessionRepository, ExerciseRepository exerciseRepository, UserRepository userRepository) {
        this.workoutTemplateRepository = workoutTemplateRepository;
        this.workoutSessionRepository = workoutSessionRepository;
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
    }

    public WorkoutSession startWorkoutFromTemplate(Long tempId, User currentUser) {
        WorkoutTemplate template = workoutTemplateRepository.findById(tempId).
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
            exercise.setWorkoutSession(workoutSession);
            return exercise;
                }).toList();

        exerciseRepository.saveAll(exercises);

        savedSession.setExercises(exercises);

        return savedSession;

    }

    public WorkoutTemplate createTemplate(WorkoutTemplate temp, User currentUser) {
        temp.setUser(currentUser);

        if(temp.getTemplateExercises() != null) {
            for (TemplateExercise blueprint : temp.getTemplateExercises()) {
                blueprint.setWorkoutTemplate(temp);
            }
        }
        return workoutTemplateRepository.save(temp);
    }
}
