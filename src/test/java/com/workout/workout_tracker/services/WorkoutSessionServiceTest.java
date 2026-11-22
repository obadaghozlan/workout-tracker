package com.workout.workout_tracker.services;

import com.workout.workout_tracker.dtos.ExerciseRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionRequestDTO;
import com.workout.workout_tracker.dtos.WorkoutSessionResponseDTO;
import com.workout.workout_tracker.entity.Exercise;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.entity.WorkoutSession;
import com.workout.workout_tracker.exception.ResourceNotFoundException;
import com.workout.workout_tracker.repository.UserRepository;
import com.workout.workout_tracker.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkoutSessionServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkoutSessionRepository workoutSessionRepository;

    @InjectMocks
    private WorkoutSessionService workoutSessionService;

    @Mock
    private ExerciseService exerciseService;

    @Test
    public void getAllSessions_shouldThrowException_NoUserWasFound() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User fakeUser = new User();
            fakeUser.setUsername("fake");

            assertThrows(UsernameNotFoundException.class, () -> {
                workoutSessionService.getAllSessions(0,10);
            });
        }
    }

    @Test
    public void getAllSessions_shouldCallFindByUserId_SinceUserExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            List<WorkoutSession> sessions = List.of(workoutSession);



            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByUserId(1L, PageRequest.of(0,10, Sort.by("date").descending()))).thenReturn(new PageImpl<>(sessions));


            Page<WorkoutSessionResponseDTO> result = workoutSessionService.getAllSessions(0,10);

            assertFalse(result.isEmpty());

        }
    }

    @Test
    public void getSessionById_ShouldThrowException_SinceSessionDoesntExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));

            assertThrows(ResourceNotFoundException.class, () -> {
                workoutSessionService.getSessionById(99L);
            });

        }
    }

    @Test
    public void getSessionById_ShouldCallFindByIdAndUserId_SinceSessionExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(workoutSession.getId(), user.getId())).thenReturn(Optional.of(workoutSession));

            workoutSessionService.getSessionById(workoutSession.getId());

            verify(workoutSessionRepository).findByIdAndUserId(1L,1L);

        }
    }

    @Test
    public void updateSession_ShouldThrowException_SinceSessionDoesntExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class);){
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            Long fakeId =99L;
            WorkoutSessionRequestDTO requestDTO = new WorkoutSessionRequestDTO(LocalDate.now(), "", 60, "", List.of());

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));

            assertThrows(ResourceNotFoundException.class, () -> {
                workoutSessionService.updateSession(fakeId, requestDTO);
            });
        }
    }

    @Test
    public void updateSession_ShouldThrowException_SinceSessionDoesntBelongToUser() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class);){
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            Long id =1L;

            WorkoutSessionRequestDTO requestDTO = new WorkoutSessionRequestDTO(LocalDate.now(), "", 60, "", List.of());

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> {
                workoutSessionService.updateSession(id, requestDTO);
            });
        }
    }

    @Test
    public void updateSession_ShouldReturnUpdatedSession() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);



            WorkoutSession session = new WorkoutSession();
            session.setId(1L);
            session.setDate(LocalDate.now());
            session.setGymLocation("");
            session.setDurationMinutes(60);
            session.setNotes("");
            session.setExercises(List.of());


            WorkoutSessionRequestDTO requestDTO = new WorkoutSessionRequestDTO(
                    LocalDate.now().plusDays(1), "New Gym", 90, "New notes", List.of());

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(session.getId(), user.getId())).thenReturn(Optional.of(session));
            when(workoutSessionRepository.save(any(WorkoutSession.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));



            WorkoutSessionResponseDTO result = workoutSessionService.updateSession(session.getId(), requestDTO);
            assertEquals("New Gym", result.gymLocation());
            assertEquals(90, result.durationMinutes());
            assertEquals("New notes", result.notes());
            verify(workoutSessionRepository).save(session);
        }
    }



    @Test
    public void deleteSession_ShouldThrowException_SinceSessionDoesntExist() {
        try(MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class);) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));

            assertThrows(ResourceNotFoundException.class, () -> {
                workoutSessionService.deleteSession(99L);
            });
        }
    }




    @Test
    public void deleteSession_ShouldCallDeleteById_SinceSessionExist() {

        try (MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class);) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.findByIdAndUserId(workoutSession.getId(), user.getId())).thenReturn(Optional.of(workoutSession));

            workoutSessionService.deleteSession(workoutSession.getId());

            verify(workoutSessionRepository).deleteById(workoutSession.getId());
        }
    }

    @Test
    public void createSession_shouldReturnEmpty_SinceNoExercisesWhereAdded() {
        try (MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class);) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            WorkoutSessionRequestDTO requestDTO = new WorkoutSessionRequestDTO(LocalDate.now(), "test", 60, "notes", null);
            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.save(any(WorkoutSession.class))).thenReturn(workoutSession);

            workoutSessionService.createSession(requestDTO);

            verifyNoInteractions(exerciseService);
        }
    }

    @Test
    public void createSession_shouldCallAddExerciseToSession_SinceExercisesExist() {
        try (MockedStatic<SecurityContextHolder> mockedHolder = mockStatic(SecurityContextHolder.class);) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getName()).thenReturn("usertest");

            User user = new User();
            user.setUsername("usertest");
            user.setId(1L);

            WorkoutSession workoutSession = new WorkoutSession();
            workoutSession.setUser(user);
            workoutSession.setId(1L);

            ExerciseRequestDTO exerciseRequestDTO = new ExerciseRequestDTO("exercise 1", 3, 10, 75);


            WorkoutSessionRequestDTO requestDTO = new WorkoutSessionRequestDTO(LocalDate.now(), "test", 60, "notes", List.of(exerciseRequestDTO));
            when(userRepository.findByUsername("usertest")).thenReturn(Optional.of(user));
            when(workoutSessionRepository.save(any(WorkoutSession.class))).thenReturn(workoutSession);

            workoutSessionService.createSession(requestDTO);

            verify(exerciseService).addExerciseToSession(workoutSession.getId(), requestDTO.exercises());
        }
    }
}
