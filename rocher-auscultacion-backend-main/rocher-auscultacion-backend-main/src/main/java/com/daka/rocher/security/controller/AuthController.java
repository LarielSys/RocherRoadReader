package com.daka.rocher.security.controller;


import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.dto.ErrorResponse;
import com.daka.rocher.exception.AccountBlockedException;
import com.daka.rocher.exception.AccountInactiveOrDeleted;
import com.daka.rocher.exception.UserNotFoundException;
import com.daka.rocher.mappers.UserMapper;
import com.daka.rocher.security.dto.AuthRequest;
import com.daka.rocher.security.dto.JwtResponse;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import com.daka.rocher.security.service.LoginAttemptService;
import com.daka.rocher.security.utils.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping(path = "/api/auth", produces = "application/json; charset=UTF-8")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;
    private final LoginAttemptService loginAttemptService;
    private final UserMapper userMapper;
    private final ApiResponseBuilder apiResponseBuilder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtils jwtTokenUtil,
                          UserRepository userRepository,
                          UserDetailsService userDetailsService,
                          LoginAttemptService loginAttemptService,
                          UserMapper userMapper,
                          ApiResponseBuilder apiResponseBuilder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtTokenUtil;
        this.userRepository = userRepository;
        this.userDetailsService = userDetailsService;
        this.loginAttemptService = loginAttemptService;
        this.userMapper = userMapper;
        this.apiResponseBuilder = apiResponseBuilder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing or invalid Authorization header");
        }

        // Decodificar Base64 para obtener usuario y contraseña
        String base64Credentials = authHeader.substring("Basic ".length());
        byte[] credDecoded = Base64.getDecoder().decode(base64Credentials);
        String credentials = new String(credDecoded, StandardCharsets.UTF_8);
        // Credentials form: "username:password"
        final String[] values = credentials.split(":", 2);

        if (values.length != 2) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Basic authentication format");
        }

        String identifier = values[0];
        String password = values[1];

        // Validar usuario bloqueado, inactivo o eliminado
        User user = userRepository.findByEmail(identifier)
            .or(() -> userRepository.findByUsername(identifier))
                .orElseThrow(() -> new UserNotFoundException(apiResponseBuilder.getMessage("error.invalid-credentials")));

        String canonicalEmail = user.getEmail();

        if (loginAttemptService.isBlocked(user)) {
            throw new AccountBlockedException(apiResponseBuilder.getMessage("error.login.account-locked"));
        } else if (loginAttemptService.isInactive(user)) {
            throw new AccountInactiveOrDeleted(apiResponseBuilder.getMessage("error.login.account-inactive"));
        } else if (loginAttemptService.isDeleted(user)) {
            throw new AccountInactiveOrDeleted(apiResponseBuilder.getMessage("error.login.account-deleted"));
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, password)
            );

                loginAttemptService.loginSucceeded(canonicalEmail);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String jwt = jwtUtils.generateToken(userDetails);

            return ResponseEntity.ok(new JwtResponse(jwt, userMapper.toUserWithPrivilegesDTO(user)));

        } catch (BadCredentialsException e) {
            loginAttemptService.loginFailed(canonicalEmail);

            if (user.getFailedLoginAttempts() >= LoginAttemptService.MAX_FAILED_ATTEMPTS) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ErrorResponse.builder()
                                .code(HttpStatus.FORBIDDEN.value())
                                .error(apiResponseBuilder.getMessage("error.login.account-locked"))
                                .failedLoginAttempts(user.getFailedLoginAttempts())
                                .timestamp(System.currentTimeMillis())
                                .build());
            }

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse.builder()
                            .code(HttpStatus.UNAUTHORIZED.value())
                            .error(apiResponseBuilder.getMessage("error.invalid-credentials"))
                            .failedLoginAttempts(user.getFailedLoginAttempts())
                            .timestamp(System.currentTimeMillis())
                            .build());
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("error.missing-or-malformed-header");
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix
        String username;

        try {
            username = jwtUtils.extractUsername(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponseBuilder
                    .getMessage("error.invalid-token",
                            new Object[]{e.getMessage()}));
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        Optional<User> user = userRepository.findByEmail(username);

        if (!jwtUtils.isTokenValid(token, userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(apiResponseBuilder.getMessage("error.invalid-token-or-expired"));
        }

        // Optional: Return user info or claims
        if (user.isPresent()) {
            return ResponseEntity.ok(Map.of(
                            "status", "valid",
                            "user", userMapper.toUserWithPrivilegesDTO(user.get())
                    )
            );
        } else {
            throw new UserNotFoundException(apiResponseBuilder.getMessage("error.username-not-found",
                    new Object[]{username}));

        }
    }
}