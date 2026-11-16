package com.workout.workout_tracker.repository;

import java.util.Optional;

import com.workout.workout_tracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String Username);

    boolean existsByUsername(String username);

}
