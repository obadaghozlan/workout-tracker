package com.workout.workout_tracker.controllers;

import java.util.List;

import com.workout.workout_tracker.dtos.WorkoutSessionRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import com.workout.workout_tracker.services.WorkoutSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Page<WorkoutSessionResponseDTO>> getAllSessions(
            @RequestParam (value="pageNo", defaultValue = "0") int pageNo,
            @RequestParam (value="pageSize", defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.ok(sessionService.getAllSessions(pageNo, pageSize));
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

    @PutMapping("/session/{id}")
    @Operation(summary = "Update an existing session (No exercise update)")
    public ResponseEntity<WorkoutSessionResponseDTO>updateSession(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutSessionRequestDTO requestDTO) {
        return ResponseEntity.ok(sessionService.updateSession(id, requestDTO));
    }

    @DeleteMapping("/session/{id}")
    @Operation(summary = "Delete Session by ID")
    public ResponseEntity<Void> deleteSession(@PathVariable long id) {
        sessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }

}
