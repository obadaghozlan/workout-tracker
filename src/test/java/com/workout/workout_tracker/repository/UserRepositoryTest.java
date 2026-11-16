package com.workout.workout_tracker.repository;


import com.workout.workout_tracker.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;


    @Test
    void findByUsername_shouldReturnNothing_SinceUserDoesntExist() {
        Optional<User> user = userRepository.findByUsername("fakeUser");
        assertTrue(user.isEmpty());
    }

    @Test
    void findByUsername_shouldReturnPresent_SinceUserExist() {
        User user = new User();
        user.setUsername("real_user");

        userRepository.save(user);

        Optional<User> result = userRepository.findByUsername("real_user");

        assertTrue(result.isPresent());
    }

}
