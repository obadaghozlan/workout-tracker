package com.workout.workout_tracker.controllers;

import java.util.List;

import com.workout.workout_tracker.dtos.ExerciseRequestDTO;
import com.workout.workout_tracker.dtos.ExerciseResponseDTO;
import com.workout.workout_tracker.services.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/exercises")
@SecurityRequirement(name = "bearerAuth")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @PostMapping("/{sessionId}/exercises")
    @Operation(summary = "Add an exercise to an existing Session")
    public List<ExerciseResponseDTO> addExercisesToSession(@PathVariable long sessionId,
                                                           @Valid @RequestBody List<ExerciseRequestDTO> exercises) {
        return exerciseService.addExerciseToSession(sessionId, exercises);
    }

    @GetMapping("/{sessionId}/exercises")
    @Operation(summary = "Get All Exercises belonging to a session")
    public List<ExerciseResponseDTO> getAllExercises(@PathVariable long sessionId) {
        return exerciseService.getAllExercies(sessionId);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an existing exercise")
    public void deleteExercise(@PathVariable long id) {
        exerciseService.deleteExercise(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing exercise")
    public ResponseEntity<ExerciseResponseDTO> updateExercise(@PathVariable Long id,
                                                              @RequestBody ExerciseRequestDTO requestDTO) {
        return ResponseEntity.ok(exerciseService.updateExercise(id, requestDTO));
    }

    @GetMapping("/{name}/pr")
    @Operation(summary = "Get a Personal record weight for an existing exercise")
    public ResponseEntity<Double> getPersonalRecord(@PathVariable String name) {
        return ResponseEntity.ok(exerciseService.getPersonalRecord(name));
    }

}
