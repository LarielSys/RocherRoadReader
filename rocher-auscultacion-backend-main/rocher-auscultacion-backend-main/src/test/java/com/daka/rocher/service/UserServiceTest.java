package com.daka.rocher.service;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.dto.CreateUserDTO;
import com.daka.rocher.dto.UpdateUserDTO;
import com.daka.rocher.enums.LogAction;
import com.daka.rocher.enums.RoleName;
import com.daka.rocher.enums.State;
import com.daka.rocher.exception.EmailNotUniqueException;
import com.daka.rocher.exception.PasswordNotMatchException;
import com.daka.rocher.security.models.Role;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.RoleRepository;
import com.daka.rocher.security.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private ApiResponseBuilder apiResponseBuilder;

    @InjectMocks
    private UserService userService;

    private CreateUserDTO validCreateUserDTO;
    private UpdateUserDTO validUpdateUserDTO;
    private Role mockRole;
    private User mockUser;
    private final String currentAdminUsername = "admin";

    @BeforeEach
    void setUp() {
        // Setup valid CreateUserDTO
        validCreateUserDTO = new CreateUserDTO();
        validCreateUserDTO.setFirstName("John");
        validCreateUserDTO.setPaternalLastName("Doe");
        validCreateUserDTO.setMaternalLastName("Smith");
        validCreateUserDTO.setEmail("john.doe@example.com");
        validCreateUserDTO.setPhone("1234567890");
        validCreateUserDTO.setPassword("SecurePass123!");
        validCreateUserDTO.setPasswordConfirmation("SecurePass123!");
        validCreateUserDTO.setRole(RoleName.ROLE_ADMIN);

        // Setup valid UpdateUserDTO
        validUpdateUserDTO = new UpdateUserDTO();
        validUpdateUserDTO.setId(1L);
        validUpdateUserDTO.setFirstName("John");
        validUpdateUserDTO.setPaternalLastName("Doe");
        validUpdateUserDTO.setMaternalLastName("Smith");
        validUpdateUserDTO.setEmail("john.doe@example.com");
        validUpdateUserDTO.setPhone("1234567890");
        validUpdateUserDTO.setRole(RoleName.ROLE_ADMIN);
        validUpdateUserDTO.setState(State.ACTIVE);

        // Setup mock objects
        mockRole = new Role();
        mockRole.setName(RoleName.ROLE_ADMIN);

        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setFirstName("John");
        mockUser.setPaternalLastName("Doe");
        mockUser.setEmail("john.doe@example.com");
        mockUser.setRole(mockRole);
        mockUser.setState(State.ACTIVE);
    }

    // CREATE USER TESTS

    @Test
    @DisplayName("Should create user successfully with valid data")
    void create_ShouldCreateUserSuccessfully_WhenValidData() {
        // Given
        when(userRepository.existsByEmail(validCreateUserDTO.getEmail())).thenReturn(false);
        when(roleRepository.findByName(validCreateUserDTO.getRole())).thenReturn(Optional.of(mockRole));
        when(passwordEncoder.encode(validCreateUserDTO.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // When
        User result = userService.create(validCreateUserDTO, currentAdminUsername);

        // Then
        assertThat(result).isNotNull();
        verify(userRepository).save(any(User.class));
        verify(auditLogService).logAction(currentAdminUsername, mockUser, LogAction.CREATE);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when email format is invalid")
    void create_ShouldThrowException_WhenEmailFormatInvalid() {
        // Given
        validCreateUserDTO.setEmail("invalid-email");
        when(apiResponseBuilder.getMessage("error.invalid-email-format")).thenReturn("Invalid email format");

        // When & Then
        assertThatThrownBy(() -> userService.create(validCreateUserDTO, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid email format");
    }

    @Test
    @DisplayName("Should throw EmailNotUniqueException when email already exists")
    void create_ShouldThrowEmailNotUniqueException_WhenEmailExists() {
        // Given
        when(userRepository.existsByEmail(validCreateUserDTO.getEmail())).thenReturn(true);
        when(apiResponseBuilder.getMessage("error.email-already-in-use")).thenReturn("Email already in use");

        // When & Then
        assertThatThrownBy(() -> userService.create(validCreateUserDTO, currentAdminUsername))
                .isInstanceOf(EmailNotUniqueException.class)
                .hasMessage("Email already in use");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when password is too short")
    void create_ShouldThrowException_WhenPasswordTooShort() {
        // Given
        validCreateUserDTO.setPassword("short");
        validCreateUserDTO.setPasswordConfirmation("short");
        when(userRepository.existsByEmail(validCreateUserDTO.getEmail())).thenReturn(false);
        when(apiResponseBuilder.getMessage("error.password-at-least-eight")).thenReturn("Password must be at least 8 characters");

        // When & Then
        assertThatThrownBy(() -> userService.create(validCreateUserDTO, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must be at least 8 characters");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when passwords don't match")
    void create_ShouldThrowException_WhenPasswordsDontMatch() {
        // Given
        validCreateUserDTO.setPasswordConfirmation("DifferentPassword123!");
        when(userRepository.existsByEmail(validCreateUserDTO.getEmail())).thenReturn(false);
        when(apiResponseBuilder.getMessage("error.password-must-match")).thenReturn("Passwords must match");

        // When & Then
        assertThatThrownBy(() -> userService.create(validCreateUserDTO, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Passwords must match");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when role doesn't exist")
    void create_ShouldThrowException_WhenRoleNotFound() {
        // Given
        when(userRepository.existsByEmail(validCreateUserDTO.getEmail())).thenReturn(false);
        when(roleRepository.findByName(validCreateUserDTO.getRole())).thenReturn(Optional.empty());
        when(apiResponseBuilder.getMessage("error.invalid-role")).thenReturn("Invalid role");

        // When & Then
        assertThatThrownBy(() -> userService.create(validCreateUserDTO, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid role");
    }

    // UPDATE USER TESTS

    @Test
    @DisplayName("Should update user successfully with valid data")
    void update_ShouldUpdateUserSuccessfully_WhenValidData() {
        // Given
        when(userRepository.existsByEmailAndIdNot(validUpdateUserDTO.getEmail(), validUpdateUserDTO.getId())).thenReturn(false);
        when(userRepository.findById(validUpdateUserDTO.getId())).thenReturn(Optional.of(mockUser));
        when(roleRepository.findByName(validUpdateUserDTO.getRole())).thenReturn(Optional.of(mockRole));
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // When
        User result = userService.update(validUpdateUserDTO, currentAdminUsername);

        // Then
        assertThat(result).isNotNull();
        verify(userRepository).save(any(User.class));
        verify(auditLogService).logAction(currentAdminUsername, mockUser, LogAction.UPDATE);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when updating with invalid email format")
    void update_ShouldThrowException_WhenEmailFormatInvalid() {
        // Given
        validUpdateUserDTO.setEmail("invalid-email");
        when(apiResponseBuilder.getMessage("error.invalid-email-format")).thenReturn("Invalid email format");

        // When & Then
        assertThatThrownBy(() -> userService.update(validUpdateUserDTO, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid email format");
    }

    @Test
    @DisplayName("Should throw EmailNotUniqueException when updating with existing email")
    void update_ShouldThrowEmailNotUniqueException_WhenEmailExistsForAnotherUser() {
        // Given
        when(userRepository.existsByEmailAndIdNot(validUpdateUserDTO.getEmail(), validUpdateUserDTO.getId())).thenReturn(true);
        when(apiResponseBuilder.getMessage("error.email-already-in-use")).thenReturn("Email already in use");

        // When & Then
        assertThatThrownBy(() -> userService.update(validUpdateUserDTO, currentAdminUsername))
                .isInstanceOf(EmailNotUniqueException.class)
                .hasMessage("Email already in use");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when user not found for update")
    void update_ShouldThrowException_WhenUserNotFound() {
        // Given
        when(userRepository.existsByEmailAndIdNot(validUpdateUserDTO.getEmail(), validUpdateUserDTO.getId())).thenReturn(false);
        when(userRepository.findById(validUpdateUserDTO.getId())).thenReturn(Optional.empty());
        when(apiResponseBuilder.getMessage(eq("error.user-id-not-found"), any())).thenReturn("User not found");

        // When & Then
        assertThatThrownBy(() -> userService.update(validUpdateUserDTO, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }

    @Test
    @DisplayName("Should update password when password and confirmation match")
    void update_ShouldUpdatePassword_WhenPasswordsMatch() {
        // Given
        validUpdateUserDTO.setPassword("NewPassword123!");
        validUpdateUserDTO.setPasswordConfirmation("NewPassword123!");

        when(userRepository.existsByEmailAndIdNot(validUpdateUserDTO.getEmail(), validUpdateUserDTO.getId())).thenReturn(false);
        when(userRepository.findById(validUpdateUserDTO.getId())).thenReturn(Optional.of(mockUser));
        when(roleRepository.findByName(validUpdateUserDTO.getRole())).thenReturn(Optional.of(mockRole));
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // When
        userService.update(validUpdateUserDTO, currentAdminUsername);

        // Then
        verify(passwordEncoder).encode("NewPassword123!");
    }

    @Test
    @DisplayName("Should throw PasswordNotMatchException when passwords don't match during update")
    void update_ShouldThrowPasswordNotMatchException_WhenPasswordsDontMatch() {
        // Given
        validUpdateUserDTO.setPassword("NewPassword123!");
        validUpdateUserDTO.setPasswordConfirmation("DifferentPassword123!");

        when(userRepository.existsByEmailAndIdNot(validUpdateUserDTO.getEmail(), validUpdateUserDTO.getId())).thenReturn(false);
        when(userRepository.findById(validUpdateUserDTO.getId())).thenReturn(Optional.of(mockUser));
        when(apiResponseBuilder.getMessage("error.password-must-match")).thenReturn("Passwords must match");

        // When & Then
        assertThatThrownBy(() -> userService.update(validUpdateUserDTO, currentAdminUsername))
                .isInstanceOf(PasswordNotMatchException.class)
                .hasMessage("Passwords must match");
    }

    @Test
    @DisplayName("Should reset failed login attempts when state is set to ACTIVE")
    void update_ShouldResetFailedLoginAttempts_WhenStateSetToActive() {
        // Given
        mockUser.setFailedLoginAttempts(3);
        validUpdateUserDTO.setState(State.ACTIVE);

        when(userRepository.existsByEmailAndIdNot(validUpdateUserDTO.getEmail(), validUpdateUserDTO.getId())).thenReturn(false);
        when(userRepository.findById(validUpdateUserDTO.getId())).thenReturn(Optional.of(mockUser));
        when(roleRepository.findByName(validUpdateUserDTO.getRole())).thenReturn(Optional.of(mockRole));
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // When
        userService.update(validUpdateUserDTO, currentAdminUsername);

        // Then
        assertThat(mockUser.getFailedLoginAttempts()).isEqualTo(0);
    }

    // DELETE USER TESTS

    @Test
    @DisplayName("Should delete user successfully when user exists")
    void deleteUser_ShouldDeleteUserSuccessfully_WhenUserExists() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(userRepository.setUserState(userId, State.DELETED)).thenReturn(1);

        // When
        userService.deleteUser(userId, currentAdminUsername);

        // Then
        verify(userRepository).setUserState(userId, State.DELETED);
        verify(auditLogService).logAction(currentAdminUsername, mockUser, LogAction.DELETE);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when deleting non-existent user")
    void deleteUser_ShouldThrowException_WhenUserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        when(apiResponseBuilder.getMessage(eq("error.user-id-not-found"), any())).thenReturn("User not found");

        // When & Then
        assertThatThrownBy(() -> userService.deleteUser(userId, currentAdminUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }

    @Test
    @DisplayName("Should not log audit when delete operation fails")
    void deleteUser_ShouldNotLogAudit_WhenDeleteFails() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(userRepository.setUserState(userId, State.DELETED)).thenReturn(0); // Delete failed

        // When
        userService.deleteUser(userId, currentAdminUsername);

        // Then
        verify(auditLogService, never()).logAction(any(), any(), any());
    }

    // PASSWORD VALIDATION TESTS

    @Test
    @DisplayName("Should validate password successfully when valid")
    void validatePassword_ShouldNotThrowException_WhenPasswordValid() {
        // Given
        validCreateUserDTO.setPassword("ValidPass123!");
        validCreateUserDTO.setPasswordConfirmation("ValidPass123!");

        // When & Then
        assertThatCode(() -> userService.validatePassword(validCreateUserDTO))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should throw exception when password confirmation doesn't match")
    void validatePassword_ShouldThrowException_WhenConfirmationDifferent() {
        // Given`
        validCreateUserDTO.setPassword("ValidPass123!");
        validCreateUserDTO.setPasswordConfirmation("DifferentPass123!");
        when(apiResponseBuilder.getMessage("error.password-must-match")).thenReturn("Passwords must match");

        // When & Then
        assertThatThrownBy(() -> userService.validatePassword(validCreateUserDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Passwords must match");
    }
}