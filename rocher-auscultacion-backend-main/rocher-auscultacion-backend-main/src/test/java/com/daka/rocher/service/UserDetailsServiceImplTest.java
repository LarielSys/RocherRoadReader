package com.daka.rocher.service;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.enums.RoleName;
import com.daka.rocher.security.models.Role;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import com.daka.rocher.security.service.UserDetailsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserDetailsServiceImpl Tests")
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApiResponseBuilder apiResponseBuilder;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private User testUser;
    private Role testRole;
    private final String testEmail = "test@example.com";
    private final String testPassword = "encodedPassword123";
    private final String errorMessage = "Username not found: test@example.com";

    @BeforeEach
    void setUp() {
        // Setup test role
        testRole = new Role();
        testRole.setName(com.daka.rocher.enums.RoleName.ROLE_ADMIN); // Assuming RoleName enum exists

        // Setup test user
        testUser = new User();
        testUser.setEmail(testEmail);
        testUser.setPassword(testPassword);
        testUser.setRole(testRole);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create instance with required dependencies")
        void shouldCreateInstanceWithRequiredDependencies() {
            // When
            UserDetailsServiceImpl service = new UserDetailsServiceImpl(userRepository, apiResponseBuilder);

            // Then
            assertNotNull(service);
        }
    }

    @Nested
    @DisplayName("loadUserByUsername() Tests")
    class LoadUserByUsernameTests {

        @Test
        @DisplayName("Should load user successfully when user exists")
        void shouldLoadUserSuccessfullyWhenUserExists() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            UserDetails userDetails = userDetailsService.loadUserByUsername(testEmail);

            // Then
            assertNotNull(userDetails);
            assertEquals(testEmail, userDetails.getUsername());
            assertEquals(testPassword, userDetails.getPassword());

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertEquals(1, authorities.size());
            assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN")));

            verify(userRepository).findByEmailWithRole(testEmail);
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not found")
        void shouldThrowUsernameNotFoundExceptionWhenUserNotFound() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenReturn(errorMessage);

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByUsername(testEmail)
            );

            assertEquals(errorMessage, exception.getMessage());
            verify(userRepository).findByEmailWithRole(testEmail);
            verify(apiResponseBuilder).getMessage(eq("error.username-not-found"), any(Object[].class));
        }

        @Test
        @DisplayName("Should handle different role types correctly")
        void shouldHandleDifferentRoleTypesCorrectly() {
            // Given - Test with USER role
            Role userRole = new Role();
            userRole.setName(com.daka.rocher.enums.RoleName.ROLE_USER);
            testUser.setRole(userRole);

            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            UserDetails userDetails = userDetailsService.loadUserByUsername(testEmail);

            // Then
            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_USER")));
        }

        @Test
        @DisplayName("Should pass correct parameters to apiResponseBuilder")
        void shouldPassCorrectParametersToApiResponseBuilder() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenReturn(errorMessage);

            // When & Then
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByUsername(testEmail)
            );

            // Verify the correct parameters were passed
            verify(apiResponseBuilder).getMessage(
                    eq("error.username-not-found"),
                    argThat(args -> args != null && args.length == 1 && testEmail.equals(args[0]))
            );
        }

        @Test
        @DisplayName("Should handle null role gracefully")
        void shouldHandleNullRoleGracefully() {
            // Given
            testUser.setRole(null);
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When & Then
            assertThrows(
                    NullPointerException.class,
                    () -> userDetailsService.loadUserByUsername(testEmail)
            );
        }

        @Test
        @DisplayName("Should handle null role name gracefully")
        void shouldHandleNullRoleNameGracefully() {
            // Given
            testRole.setName(null);
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When & Then
            assertThrows(
                    NullPointerException.class,
                    () -> userDetailsService.loadUserByUsername(testEmail)
            );
        }
    }

    @Nested
    @DisplayName("loadUserByEmail() Tests")
    class LoadUserByEmailTests {

        @Test
        @DisplayName("Should load user successfully when user exists")
        void shouldLoadUserSuccessfullyWhenUserExists() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            User result = userDetailsService.loadUserByEmail(testEmail);

            // Then
            assertNotNull(result);
            assertEquals(testUser, result);
            assertEquals(testEmail, result.getEmail());
            assertEquals(testPassword, result.getPassword());
            assertEquals(testRole, result.getRole());

            verify(userRepository).findByEmailWithRole(testEmail);
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not found")
        void shouldThrowUsernameNotFoundExceptionWhenUserNotFound() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenReturn(errorMessage);

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByEmail(testEmail)
            );

            assertEquals(errorMessage, exception.getMessage());
            verify(userRepository).findByEmailWithRole(testEmail);
            verify(apiResponseBuilder).getMessage(eq("error.username-not-found"), any(Object[].class));
        }

        @Test
        @DisplayName("Should return complete user object with role")
        void shouldReturnCompleteUserObjectWithRole() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            User result = userDetailsService.loadUserByEmail(testEmail);

            // Then
            assertNotNull(result.getRole());
            assertEquals(com.daka.rocher.enums.RoleName.ROLE_ADMIN, result.getRole().getName());
        }

        @Test
        @DisplayName("Should pass correct parameters to apiResponseBuilder")
        void shouldPassCorrectParametersToApiResponseBuilder() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenReturn(errorMessage);

            // When & Then
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByEmail(testEmail)
            );

            verify(apiResponseBuilder).getMessage(
                    eq("error.username-not-found"),
                    argThat(args -> args != null && args.length == 1 && testEmail.equals(args[0]))
            );
        }
    }

    @Nested
    @DisplayName("mapToUserDetails() Private Method Tests")
    class MapToUserDetailsTests {

        @Test
        @DisplayName("Should map user to UserDetails correctly via loadUserByUsername")
        void shouldMapUserToUserDetailsCorrectlyViaLoadUserByUsername() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            UserDetails userDetails = userDetailsService.loadUserByUsername(testEmail);

            // Then
            assertNotNull(userDetails);
            assertEquals(testEmail, userDetails.getUsername());
            assertEquals(testPassword, userDetails.getPassword());

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertNotNull(authorities);
            assertEquals(1, authorities.size());

            GrantedAuthority authority = authorities.iterator().next();
            assertEquals("ROLE_ADMIN", authority.getAuthority());
            assertInstanceOf(SimpleGrantedAuthority.class, authority);
        }

        @Test
        @DisplayName("Should create UserDetails with correct account status")
        void shouldCreateUserDetailsWithCorrectAccountStatus() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            UserDetails userDetails = userDetailsService.loadUserByUsername(testEmail);

            // Then
            // Spring Security's User class defaults these to true
            assertTrue(userDetails.isAccountNonExpired());
            assertTrue(userDetails.isAccountNonLocked());
            assertTrue(userDetails.isCredentialsNonExpired());
            assertTrue(userDetails.isEnabled());
        }

        @Test
        @DisplayName("Should handle different role names correctly")
        void shouldHandleDifferentRoleNamesCorrectly() {
            // Test with different roles
            RoleName[] roleNames = {RoleName.ROLE_ADMIN, RoleName.ROLE_USER, RoleName.ROLE_SUPERVISOR}; // Assuming these exist

            for (com.daka.rocher.enums.RoleName roleName : roleNames) {
                // Given
                Role role = new Role();
                role.setName(roleName);
                testUser.setRole(role);

                when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

                // When
                UserDetails userDetails = userDetailsService.loadUserByUsername(testEmail);

                // Then
                Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
                assertTrue(authorities.contains(new SimpleGrantedAuthority(roleName.name())));

                // Reset mock for next iteration
                reset(userRepository);
            }
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should work correctly when both methods called with same email")
        void shouldWorkCorrectlyWhenBothMethodsCalledWithSameEmail() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.of(testUser));

            // When
            UserDetails userDetails = userDetailsService.loadUserByUsername(testEmail);
            User user = userDetailsService.loadUserByEmail(testEmail);

            // Then
            assertEquals(userDetails.getUsername(), user.getEmail());
            assertEquals(userDetails.getPassword(), user.getPassword());

            // Verify repository was called twice
            verify(userRepository, times(2)).findByEmailWithRole(testEmail);
        }

        @Test
        @DisplayName("Should handle empty email string")
        void shouldHandleEmptyEmailString() {
            // Given
            String emptyEmail = "";
            when(userRepository.findByEmailWithRole(emptyEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenReturn("Username not found: ");

            // When & Then
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByUsername(emptyEmail)
            );

            assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByEmail(emptyEmail)
            );
        }

        @Test
        @DisplayName("Should handle null email parameter")
        void shouldHandleNullEmailParameter() {
            // Given
            when(userRepository.findByEmailWithRole(null)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenReturn("Username not found: null");

            // When & Then
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByUsername(null)
            );

            assertThrows(
                    UsernameNotFoundException.class,
                    () -> userDetailsService.loadUserByEmail(null)
            );
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should propagate repository exceptions")
        void shouldPropagateRepositoryExceptions() {
            // Given
            RuntimeException repositoryException = new RuntimeException("Database connection failed");
            when(userRepository.findByEmailWithRole(testEmail)).thenThrow(repositoryException);

            // When & Then
            RuntimeException exception1 = assertThrows(
                    RuntimeException.class,
                    () -> userDetailsService.loadUserByUsername(testEmail)
            );
            assertEquals("Database connection failed", exception1.getMessage());

            RuntimeException exception2 = assertThrows(
                    RuntimeException.class,
                    () -> userDetailsService.loadUserByEmail(testEmail)
            );
            assertEquals("Database connection failed", exception2.getMessage());
        }

        @Test
        @DisplayName("Should handle apiResponseBuilder exceptions")
        void shouldHandleApiResponseBuilderExceptions() {
            // Given
            when(userRepository.findByEmailWithRole(testEmail)).thenReturn(Optional.empty());
            when(apiResponseBuilder.getMessage(eq("error.username-not-found"), any(Object[].class)))
                    .thenThrow(new RuntimeException("Message builder failed"));

            // When & Then
            RuntimeException exception1 = assertThrows(
                    RuntimeException.class,
                    () -> userDetailsService.loadUserByUsername(testEmail)
            );
            assertEquals("Message builder failed", exception1.getMessage());

            RuntimeException exception2 = assertThrows(
                    RuntimeException.class,
                    () -> userDetailsService.loadUserByEmail(testEmail)
            );
            assertEquals("Message builder failed", exception2.getMessage());
        }
    }
}
