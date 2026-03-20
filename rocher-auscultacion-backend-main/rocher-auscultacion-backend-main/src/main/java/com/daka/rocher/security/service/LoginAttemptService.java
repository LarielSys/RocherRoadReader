package com.daka.rocher.security.service;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.enums.State;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {
    private final UserRepository userRepository;
    private final ApiResponseBuilder apiResponseBuilder;
    public static final int MAX_FAILED_ATTEMPTS = 4;

    public void loginFailed(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(apiResponseBuilder.getMessage("error.user-not-found")));

        if (user.getState() != State.BLOCKED) {
            int failedAttempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(failedAttempts);
            user.setLastFailedLogin(LocalDateTime.now());

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                user.setState(State.BLOCKED);
            }

            userRepository.save(user);
        }
    }

    public void loginSucceeded(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(apiResponseBuilder.getMessage("error.user-not-found")));

        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            user.setLastFailedLogin(null);
            userRepository.save(user);
        }
    }

    public boolean isBlocked(User user) {
        return user.getState() == State.BLOCKED;
    }

    public boolean isInactive(User user) {
        return user.getState() == State.INACTIVE;
    }

    public boolean isDeleted(User user) {
        return user.getState() == State.DELETED;
    }
}