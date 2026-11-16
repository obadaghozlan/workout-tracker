package com.workout.workout_tracker.auth;

import com.workout.workout_tracker.dtos.AuthRequestDTO;
import com.workout.workout_tracker.dtos.AuthResponseDTO;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.workout.workout_tracker.security.JwtUtil;
import com.workout.workout_tracker.entity.User;
import com.workout.workout_tracker.exception.UsernameAlreadyExistsException;
import com.workout.workout_tracker.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public String register(AuthRequestDTO req) {
        if (userRepo.existsByUsername(req.username())) {
            throw new UsernameAlreadyExistsException("Username already taken");
        }
        User user = new User();
        user.setUsername(req.username());
        user.setPassword(passwordEncoder.encode(req.password()));
        userRepo.save(user);
        return "User " + req.username() + " was registered Successfully";
    }

    public AuthResponseDTO login(AuthRequestDTO req) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        User user = userRepo.findByUsername(req.username())
                .orElseThrow(() -> new UsernameNotFoundException("User was not Found"));
        String token = jwtUtil.generateToken(user);
        return new AuthResponseDTO(token);
    }

}
