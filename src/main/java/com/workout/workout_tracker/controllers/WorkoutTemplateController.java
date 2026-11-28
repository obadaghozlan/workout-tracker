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

import java.util.List;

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

    @GetMapping("/{id}")
    @Operation(summary = "Get a Template by id")
    public ResponseEntity<WorkoutTemplateResponseDTO> getTemplateById(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        WorkoutTemplateResponseDTO template = workoutTemplateService.getTemplateById(id, currentUser);
        return ResponseEntity.ok(template);
    }

    @GetMapping("/all")
    @Operation(summary = "Get all templates belonging to a user")
    public ResponseEntity<List<WorkoutTemplateResponseDTO>> getAllTemplates(@AuthenticationPrincipal User currentUser) {
        List<WorkoutTemplateResponseDTO> templates = workoutTemplateService.getAllTemplates(currentUser);
        return ResponseEntity.ok(templates);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a template by ID")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        workoutTemplateService.deleteTemplate(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
