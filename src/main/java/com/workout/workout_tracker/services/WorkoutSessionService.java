package com.workout.workout_tracker.services;

import java.util.List;

import com.workout.workout_tracker.dtos.ExerciseResponseDTO;
import com.workout.workout_tracker.entity.Exercise;
import com.workout.workout_tracker.entity.WorkoutSession;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.dtos.WorkoutSessionRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.repository.UserRepository;

@Service
public class WorkoutSessionService {

    private final WorkoutSessionRepository sessionRepository;
    private final UserRepository userRepo;
    private final ExerciseService exerciseService;

    public WorkoutSessionService(WorkoutSessionRepository sessionRepository, UserRepository userRepo, ExerciseService exerciseService) {
        this.sessionRepository = sessionRepository;
        this.userRepo = userRepo;
        this.exerciseService = exerciseService;
    }

    public WorkoutSessionResponseDTO createSession(WorkoutSessionRequestDTO workoutSession) {
        WorkoutSession session = new WorkoutSession();
        session.setDate(workoutSession.date());
        session.setDurationMinutes(workoutSession.durationMinutes());
        session.setGymLocation(workoutSession.gymLocation());
        session.setNotes(workoutSession.notes());

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User is not found"));

        session.setUser(user);

        WorkoutSession savedSession = this.sessionRepository.save(session);

        List<ExerciseResponseDTO> exerciseResponseDTO = List.of();
        if (workoutSession.exercises() != null && !workoutSession.exercises().isEmpty()) {
            exerciseResponseDTO = exerciseService.addExerciseToSession(savedSession.getId(), workoutSession.exercises());
        }

        return new WorkoutSessionResponseDTO(savedSession.getId(),
                savedSession.getDate(),
                savedSession.getGymLocation(),
                savedSession.getDurationMinutes(),
                savedSession.getNotes(),
                exerciseResponseDTO);

    }

    public List<WorkoutSessionResponseDTO> getAllSessions() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User was not Found"));

        List<WorkoutSession> pastSessions = sessionRepository.findByUserId(user.getId());

        return pastSessions.stream().map(session -> {

            List<ExerciseResponseDTO> exerciseDTOs = List.of();
            if (session.getExercises() != null) {
                exerciseDTOs = session.getExercises().stream().map(exercise ->
                        new ExerciseResponseDTO(
                                exercise.getId(),
                                exercise.getName(),
                                exercise.getSets(),
                                exercise.getReps(),
                                exercise.getWeightKg()
                        )
                ).toList();
            }
            return new WorkoutSessionResponseDTO(
                    session.getId(),
                    session.getDate(),
                    session.getGymLocation(),
                    session.getDurationMinutes(),
                    session.getNotes(),
                    exerciseDTOs
            );
        }).toList();
    }

    public WorkoutSessionResponseDTO getSessionById(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        WorkoutSession session = sessionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        List<ExerciseResponseDTO> exerciseDTO = List.of();
        if(session.getExercises() != null) {
            exerciseDTO = session.getExercises().stream().map(exercise ->
                    new ExerciseResponseDTO(
                            exercise.getId(),
                            exercise.getName(),
                            exercise.getSets(),
                            exercise.getReps(),
                            exercise.getWeightKg()
                    )
            ).toList();
        }

        return new WorkoutSessionResponseDTO(
                session.getId(),
                session.getDate(),
                session.getGymLocation(),
                session.getDurationMinutes(),
                session.getNotes(),
                exerciseDTO);
    }

    public void deleteSession(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User was not found"));

        WorkoutSession session = sessionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        sessionRepository.deleteById(session.getId());

    }

}
