package com.daka.rocher.service;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.dto.CreateUserDTO;
import com.daka.rocher.dto.UpdateUserDTO;
import com.daka.rocher.dto.UserDTO;
import com.daka.rocher.exception.EmailNotUniqueException;
import com.daka.rocher.exception.PasswordNotMatchException;
import com.daka.rocher.enums.LogAction;
import com.daka.rocher.security.models.Role;
import com.daka.rocher.enums.State;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.RoleRepository;
import com.daka.rocher.security.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final ApiResponseBuilder apiResponseBuilder;

    @Transactional
    public User create(CreateUserDTO dto, String currentAdminUsername) {
        // Validate email format (RN-009)
        if (isValidEmail(dto.getEmail())) {
            throw new IllegalArgumentException(apiResponseBuilder.getMessage("error.invalid-email-format"));
        }

        // Check email uniqueness (RN-001)
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailNotUniqueException(apiResponseBuilder.getMessage("error.email-already-in-use"));
        }

        validatePassword(dto);

        // Validate role exists (RN-005, RN-011)
        Role role = roleRepository.findByName(dto.getRole())
                .orElseThrow(() -> new IllegalArgumentException(apiResponseBuilder.getMessage("error.invalid-role")));

        // Create new user
        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setPaternalLastName(dto.getPaternalLastName());
        user.setMaternalLastName(dto.getMaternalLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setUsername(generateUsername(dto)); // Implement your username generation logic
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);
        user.setState(State.ACTIVE); // Default status (RN-012)

        User savedUser = userRepository.save(user);

        // Audit log (RN-007, RN-014)
        auditLogService.logAction(currentAdminUsername, savedUser, LogAction.CREATE);
        return savedUser;
    }

    @Transactional
    public User update(UpdateUserDTO dto, String currentAdminUsername) {
        // Validate email format (RN-009)
        if (isValidEmail(dto.getEmail())) {
            throw new IllegalArgumentException(apiResponseBuilder.getMessage("error.invalid-email-format"));
        }

        // Check email uniqueness (RN-001)
        if (userRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId())) {
            throw new EmailNotUniqueException(apiResponseBuilder.getMessage("error.email-already-in-use"));
        }

        Optional<User> optionalUser = userRepository.findById(dto.getId());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setId(dto.getId());
            user.setFirstName(dto.getFirstName());
            user.setPaternalLastName(dto.getPaternalLastName());
            user.setMaternalLastName(dto.getMaternalLastName());
            user.setEmail(dto.getEmail());
            user.setPhone(dto.getPhone());
            user.setUsername(generateUsername(dto)); // Implement your username generation logic

            if (dto.getState() != null) {
                user.setState(dto.getState()); // Default status (RN-012)

                if (Objects.requireNonNull(dto.getState()) == State.ACTIVE) {
                    user.setFailedLoginAttempts(0);
                }
            }

            if (StringUtils.hasText(dto.getPassword()) &&
                    StringUtils.hasText(dto.getPasswordConfirmation())) {
                if (dto.getPassword().equals(dto.getPasswordConfirmation())) {
                    user.setPassword(passwordEncoder.encode(dto.getPassword()));
                } else {
                    throw new PasswordNotMatchException(apiResponseBuilder.getMessage("error.password-must-match"));
                }
            }

            Optional<Role> optionalRole = roleRepository.findByName(dto.getRole());
            optionalRole.ifPresent(user::setRole);
            User savedUser = userRepository.save(user);
            // Audit log (RN-007, RN-014)
            auditLogService.logAction(currentAdminUsername, savedUser, LogAction.UPDATE);
            return savedUser;
        } else {
            throw new IllegalArgumentException(apiResponseBuilder.getMessage("error.user-id-not-found",
                    new Object[]{dto.getId()}));
        }
    }

    @Transactional
    public void deleteUser(Long userId, String currentAdminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(apiResponseBuilder.getMessage("error.user-id-not-found",
                        new Object[]{userId})));

        // Add any business logic for deletion (e.g., soft delete)
        // DELETE = SET STATE TO DELETED
        int result = userRepository.setUserState(user.getId(), State.DELETED);

        // Audit log the deletion
        if (result == 1) {
            auditLogService.logAction(currentAdminUsername, user, LogAction.DELETE);
        }
    }

    public void validatePassword(CreateUserDTO userDTO) {
        // Validate password complexity (RN-004, RN-010)
        validatePassword(userDTO.getPassword());

        // Verify password confirmation if present (RN-013)
        if (userDTO.getPasswordConfirmation() != null &&
                !userDTO.getPassword().equals(userDTO.getPasswordConfirmation())) {
            throw new IllegalArgumentException(apiResponseBuilder.getMessage("error.password-must-match"));
        }
    }

    private String generateUsername(UserDTO registrationDto) {
        return registrationDto.getFirstName() + "." + registrationDto.getPaternalLastName();
    }

    private void validatePassword(String password) {
        // Implement password complexity checks (RN-004, RN-010)
        if (password.length() < 8) {
            throw new IllegalArgumentException(apiResponseBuilder.getMessage("error.password-at-least-eight"));
        }
        // Add checks for uppercase, lowercase, numbers, special chars
    }

    private boolean isValidEmail(String email) {
        // Implement email validation
        return !email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,10}$");
    }
}