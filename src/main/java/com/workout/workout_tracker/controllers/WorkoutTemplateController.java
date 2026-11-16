package com.workout.workout_tracker.controllers;

import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.entity.WorkoutSession;
import com.workout.workout_tracker.entity.WorkoutTemplate;
import com.workout.workout_tracker.services.WorkoutTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
    public ResponseEntity<String> startWorkoutFromTemplate (@PathVariable Long tempId, @AuthenticationPrincipal  User currentUser) {
        workoutTemplateService.startWorkoutFromTemplate(tempId, currentUser);
        return new ResponseEntity<>("Workout Template started", HttpStatus.OK);

    }

    @PostMapping("/createTemplate")
    @Operation(summary = "Create a Workout template")
    public ResponseEntity<String> createTemplate(@RequestBody WorkoutTemplate temp, @AuthenticationPrincipal User currentUser) {
        workoutTemplateService.createTemplate(temp, currentUser);
        return new ResponseEntity<>("Template created", HttpStatus.CREATED);
    }
}
