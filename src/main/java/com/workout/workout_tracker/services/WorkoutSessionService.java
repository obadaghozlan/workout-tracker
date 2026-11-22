package com.workout.workout_tracker.services;

import java.util.ArrayList;
import java.util.List;

import com.workout.workout_tracker.dtos.ExerciseResponseDTO;
import com.workout.workout_tracker.entity.Exercise;
import com.workout.workout_tracker.entity.WorkoutSession;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import com.workout.workout_tracker.dtos.WorkoutSessionRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    public Page<WorkoutSessionResponseDTO> getAllSessions(int pageNo, int pageSize) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User was not Found"));

        int size = Math.min(Math.max(pageSize, 1), 50);
        int page = Math.max(pageNo, 0);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

        Page<WorkoutSession> pastSessions = sessionRepository.findByUserId(user.getId(), pageable);



        return pastSessions.map(session -> {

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
        });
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

    public WorkoutSessionResponseDTO updateSession (Long sessionID, WorkoutSessionRequestDTO sessionRequestDTO) {
        String username= SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User was not found"));

        WorkoutSession session = sessionRepository.findByIdAndUserId(sessionID, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Session was not found"));

        session.setDate(sessionRequestDTO.date());
        session.setNotes(sessionRequestDTO.notes());
        session.setDurationMinutes(sessionRequestDTO.durationMinutes());
        session.setGymLocation(sessionRequestDTO.gymLocation());

        WorkoutSession saved = sessionRepository.save(session);

        List<ExerciseResponseDTO> exerciseDTOs = List.of();
        if (saved.getExercises() != null) {
            exerciseDTOs = saved.getExercises().stream()
                    .map(e -> new ExerciseResponseDTO(e.getId(), e.getName(), e.getSets(), e.getReps(), e.getWeightKg()))
                    .toList();
        }

        return new WorkoutSessionResponseDTO(
                saved.getId(),
                saved.getDate(),
                saved.getGymLocation(),
                saved.getDurationMinutes(),
                saved.getNotes(),
                exerciseDTOs
        );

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
