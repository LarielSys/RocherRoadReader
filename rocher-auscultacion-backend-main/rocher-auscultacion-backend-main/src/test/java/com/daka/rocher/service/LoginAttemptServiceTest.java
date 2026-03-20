package com.daka.rocher.service;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.enums.State;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import com.daka.rocher.security.service.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginAttemptService Tests")
class LoginAttemptServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApiResponseBuilder apiResponseBuilder;

    @InjectMocks
    private LoginAttemptService loginAttemptService;

    private User testUser;
    private final String testEmail = "test@example.com";
    private final String errorMessage = "User not found";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail(testEmail);
        testUser.setState(State.ACTIVE);
        testUser.setFailedLoginAttempts(0);
        testUser.setLastFailedLogin(null);
    }

    @Nested
    @DisplayName("loginFailed() Tests")
    class LoginFailedTests {

        @Test
        @DisplayName("Should increment failed attempts when user exists and is not blocked")
        void shouldIncrementFailedAttemptsWhenUserExistsAndNotBlocked() {
            // Given
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginFailed(testEmail);

            // Then
            assertEquals(1, testUser.getFailedLoginAttempts());
            assertNotNull(testUser.getLastFailedLogin());
            assertEquals(State.ACTIVE, testUser.getState());
            verify(userRepository).save(testUser);
        }

        @Test
        @DisplayName("Should block user when failed attempts reach maximum")
        void shouldBlockUserWhenFailedAttemptsReachMaximum() {
            // Given
            testUser.setFailedLoginAttempts(3); // One less than MAX_FAILED_ATTEMPTS
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginFailed(testEmail);

            // Then
            assertEquals(4, testUser.getFailedLoginAttempts());
            assertEquals(State.BLOCKED, testUser.getState());
            assertNotNull(testUser.getLastFailedLogin());
            verify(userRepository).save(testUser);
        }

        @Test
        @DisplayName("Should block user when failed attempts exceed maximum")
        void shouldBlockUserWhenFailedAttemptsExceedMaximum() {
            // Given
            testUser.setFailedLoginAttempts(4); // Equal to MAX_FAILED_ATTEMPTS
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginFailed(testEmail);

            // Then
            assertEquals(5, testUser.getFailedLoginAttempts());
            assertEquals(State.BLOCKED, testUser.getState());
            assertNotNull(testUser.getLastFailedLogin());
            verify(userRepository).save(testUser);
        }

        @Test
        @DisplayName("Should not modify user when already blocked")
        void shouldNotModifyUserWhenAlreadyBlocked() {
            // Given
            testUser.setState(State.BLOCKED);
            testUser.setFailedLoginAttempts(5);
            LocalDateTime originalLastFailedLogin = LocalDateTime.now().minusHours(1);
            testUser.setLastFailedLogin(originalLastFailedLogin);
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginFailed(testEmail);

            // Then
            assertEquals(5, testUser.getFailedLoginAttempts()); // Should remain unchanged
            assertEquals(State.BLOCKED, testUser.getState());
            assertEquals(originalLastFailedLogin, testUser.getLastFailedLogin()); // Should remain unchanged
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not found")
        void shouldThrowUsernameNotFoundExceptionWhenUserNotFound() {
            // Given
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage("error.user-not-found")).thenReturn(errorMessage);

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> loginAttemptService.loginFailed(testEmail)
            );

            assertEquals(errorMessage, exception.getMessage());
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should set lastFailedLogin to current time")
        void shouldSetLastFailedLoginToCurrentTime() {
            // Given
            LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginFailed(testEmail);

            // Then
            LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);
            assertNotNull(testUser.getLastFailedLogin());
            assertTrue(testUser.getLastFailedLogin().isAfter(beforeCall));
            assertTrue(testUser.getLastFailedLogin().isBefore(afterCall));
        }
    }

    @Nested
    @DisplayName("loginSucceeded() Tests")
    class LoginSucceededTests {

        @Test
        @DisplayName("Should reset failed attempts when user has failed attempts")
        void shouldResetFailedAttemptsWhenUserHasFailedAttempts() {
            // Given
            testUser.setFailedLoginAttempts(3);
            testUser.setLastFailedLogin(LocalDateTime.now().minusHours(1));
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginSucceeded(testEmail);

            // Then
            assertEquals(0, testUser.getFailedLoginAttempts());
            assertNull(testUser.getLastFailedLogin());
            verify(userRepository).save(testUser);
        }

        @Test
        @DisplayName("Should not save user when failed attempts already zero")
        void shouldNotSaveUserWhenFailedAttemptsAlreadyZero() {
            // Given
            testUser.setFailedLoginAttempts(0);
            testUser.setLastFailedLogin(null);
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginSucceeded(testEmail);

            // Then
            assertEquals(0, testUser.getFailedLoginAttempts());
            assertNull(testUser.getLastFailedLogin());
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not found")
        void shouldThrowUsernameNotFoundExceptionWhenUserNotFound() {
            // Given
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage("error.user-not-found")).thenReturn(errorMessage);

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> loginAttemptService.loginSucceeded(testEmail)
            );

            assertEquals(errorMessage, exception.getMessage());
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should reset failed attempts even when user is blocked")
        void shouldResetFailedAttemptsEvenWhenUserIsBlocked() {
            // Given
            testUser.setState(State.BLOCKED);
            testUser.setFailedLoginAttempts(5);
            testUser.setLastFailedLogin(LocalDateTime.now().minusHours(1));
            when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

            // When
            loginAttemptService.loginSucceeded(testEmail);

            // Then
            assertEquals(0, testUser.getFailedLoginAttempts());
            assertNull(testUser.getLastFailedLogin());
            assertEquals(State.BLOCKED, testUser.getState()); // State should remain blocked
            verify(userRepository).save(testUser);
        }
    }

    @Nested
    @DisplayName("isBlocked() Tests")
    class IsBlockedTests {

        @Test
        @DisplayName("Should return true when user state is BLOCKED")
        void shouldReturnTrueWhenUserStateIsBlocked() {
            // Given
            testUser.setState(State.BLOCKED);

            // When
            boolean result = loginAttemptService.isBlocked(testUser);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("Should return false when user state is not BLOCKED")
        void shouldReturnFalseWhenUserStateIsNotBlocked() {
            // Given
            testUser.setState(State.ACTIVE);

            // When
            boolean result = loginAttemptService.isBlocked(testUser);

            // Then
            assertFalse(result);
        }

        @Test
        @DisplayName("Should return false when user state is INACTIVE")
        void shouldReturnFalseWhenUserStateIsInactive() {
            // Given
            testUser.setState(State.INACTIVE);

            // When
            boolean result = loginAttemptService.isBlocked(testUser);

            // Then
            assertFalse(result);
        }

        @Test
        @DisplayName("Should return false when user state is DELETED")
        void shouldReturnFalseWhenUserStateIsDeleted() {
            // Given
            testUser.setState(State.DELETED);

            // When
            boolean result = loginAttemptService.isBlocked(testUser);

            // Then
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("isInactive() Tests")
    class IsInactiveTests {

        @Test
        @DisplayName("Should return true when user state is INACTIVE")
        void shouldReturnTrueWhenUserStateIsInactive() {
            // Given
            testUser.setState(State.INACTIVE);

            // When
            boolean result = loginAttemptService.isInactive(testUser);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("Should return false when user state is not INACTIVE")
        void shouldReturnFalseWhenUserStateIsNotInactive() {
            // Given
            testUser.setState(State.ACTIVE);

            // When
            boolean result = loginAttemptService.isInactive(testUser);

            // Then
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("isDeleted() Tests")
    class IsDeletedTests {

        @Test
        @DisplayName("Should return true when user state is DELETED")
        void shouldReturnTrueWhenUserStateIsDeleted() {
            // Given
            testUser.setState(State.DELETED);

            // When
            boolean result = loginAttemptService.isDeleted(testUser);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("Should return false when user state is not DELETED")
        void shouldReturnFalseWhenUserStateIsNotDeleted() {
            // Given
            testUser.setState(State.ACTIVE);

            // When
            boolean result = loginAttemptService.isDeleted(testUser);

            // Then
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("Constants Tests")
    class ConstantsTests {

        @Test
        @DisplayName("Should have correct MAX_FAILED_ATTEMPTS value")
        void shouldHaveCorrectMaxFailedAttemptsValue() {
            assertEquals(4, LoginAttemptService.MAX_FAILED_ATTEMPTS);
        }
    }
}
