package com.workout.workout_tracker.controllers;

import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import com.workout.workout_tracker.dtos.WorkoutTemplateRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutTemplateResponseDTO;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.services.WorkoutTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workoutTemplate")
@SecurityRequirement(name = "bearerAuth")
public class WorkoutTemplateController {

    private final WorkoutTemplateService workoutTemplateService;

    public WorkoutTemplateController(WorkoutTemplateService workoutTemplateService) {
        this.workoutTemplateService = workoutTemplateService;
    }

    @PostMapping("/{tempId}/start")
    @Operation(summary = "Start an existing Workout Template")
    public ResponseEntity<WorkoutSessionResponseDTO> startWorkoutFromTemplate (@PathVariable Long tempId, @AuthenticationPrincipal  User currentUser) {
        WorkoutSessionResponseDTO created = workoutTemplateService.startWorkoutFromTemplate(tempId, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);

    }

    @PostMapping("/createTemplate")
    @Operation(summary = "Create a Workout template")
    public ResponseEntity<WorkoutTemplateResponseDTO> createTemplate(@Valid @RequestBody WorkoutTemplateRequestDTO temp, @AuthenticationPrincipal User currentUser) {
        WorkoutTemplateResponseDTO created = workoutTemplateService.createTemplate(temp, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
