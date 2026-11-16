package com.workout.workout_tracker.services;

import java.util.List;
import java.util.Objects;

import com.workout.workout_tracker.entity.Exercise;
import com.workout.workout_tracker.repository.ExerciseRepository;
import com.workout.workout_tracker.dtos.ExerciseRequestDTO;
import com.workout.workout_tracker.dtos.ExerciseResponseDTO;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.entity.WorkoutSession;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.repository.UserRepository;

@Service
public class ExerciseService {
    private final ExerciseRepository exerciseRepo;
    private final WorkoutSessionRepository workoutSessionRepo;
    private final UserRepository userRepo;

    public ExerciseService(ExerciseRepository exerciseRepo, WorkoutSessionRepository workoutSessionRepo,
            UserRepository userRepo) {
        this.exerciseRepo = exerciseRepo;
        this.workoutSessionRepo = workoutSessionRepo;
        this.userRepo = userRepo;
    }

    public List<ExerciseResponseDTO> addExerciseToSession(long sessionId, List<ExerciseRequestDTO> exerciseRequestDTO) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        WorkoutSession session = workoutSessionRepo.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Session Not found"));

        return exerciseRequestDTO.stream()
                .map(req -> {
                    Exercise exercise = new Exercise();
                    exercise.setName(req.name());
                    exercise.setSets(req.sets());
                    exercise.setReps(req.reps());
                    exercise.setWeightKg(req.weightKg());
                    exercise.setWorkoutSession(session);
                    Exercise saved = exerciseRepo.save(exercise);

                    return new ExerciseResponseDTO(saved.getId(), saved.getName(), saved.getSets(), saved.getReps(),
                            saved.getWeightKg());
                }).toList();

    }

    public List<ExerciseResponseDTO> getAllExercies(long sessionId) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("user was not found"));

        workoutSessionRepo.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not Found"));

        return exerciseRepo.findByWorkoutSessionId(sessionId).stream()
                .map(t -> new ExerciseResponseDTO(t.getId(), t.getName(), t.getSets(), t.getReps(), t.getWeightKg()))
                .toList();
    }

    public void deleteExercise(long exerciseId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User was not found"));

        Exercise exercise = exerciseRepo.findById(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise Id not found"));

        if (!Objects.equals(exercise.getWorkoutSession().getUser().getId(), user.getId())) {
            throw new ResourceNotFoundException("Exercise not found");
        }
        exerciseRepo.delete(exercise);
    }

    public ExerciseResponseDTO updateExercise(Long exerciseId, ExerciseRequestDTO requestDTO) {

        String loggedUser = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepo.findByUsername(loggedUser)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Exercise foundExercise = exerciseRepo.findById(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise Not found"));

        if(!Objects.equals(foundExercise.getWorkoutSession().getUser().getId(), user.getId())) {
            throw new ResourceNotFoundException("Exercise not Found");
        }


        foundExercise.setName(requestDTO.name());
        foundExercise.setSets(requestDTO.sets());
        foundExercise.setReps(requestDTO.reps());
        foundExercise.setWeightKg(requestDTO.weightKg());

        Exercise savedExercise = exerciseRepo.save(foundExercise);

        return new ExerciseResponseDTO(savedExercise.getId(),
                savedExercise.getName(), savedExercise.getSets(),
                savedExercise.getReps(), savedExercise.getWeightKg());

    }

    public Double getPersonalRecord(String name) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepo.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return exerciseRepo.findMaxWeight(name, user.getId()).
                orElseThrow(() -> new ResourceNotFoundException("Exercise was not found"));


    }

}