package com.workout.workout_tracker.controllers;

import java.util.List;

import com.workout.workout_tracker.dtos.WorkoutSessionRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import com.workout.workout_tracker.services.WorkoutSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api")
@SecurityRequirement(name = "bearerAuth")
public class WorkoutSessionController {

    private final WorkoutSessionService sessionService;

    public WorkoutSessionController(WorkoutSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/sessions")
    @Operation(summary = "Get All Sessions belonging to User")
    public ResponseEntity<List<WorkoutSessionResponseDTO>> getAllSessions() {
        return ResponseEntity.ok(sessionService.getAllSessions());
    }

    @PostMapping("/session")
    @Operation(summary = "Create A Session")
    public ResponseEntity<WorkoutSessionResponseDTO> createSession(
            @Valid @RequestBody WorkoutSessionRequestDTO session) {
        WorkoutSessionResponseDTO created = sessionService.createSession(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/session/{id}")
    @Operation(summary = "Get Session by ID")
    public ResponseEntity<WorkoutSessionResponseDTO> getSession(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    @DeleteMapping("/session/{id}")
    @Operation(summary = "Delete Session by ID")
    public ResponseEntity<Void> deleteSession(@PathVariable long id) {
        sessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }

}
