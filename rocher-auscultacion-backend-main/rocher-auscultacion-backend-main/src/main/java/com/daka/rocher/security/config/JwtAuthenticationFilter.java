package com.daka.rocher.security.config;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.service.UserDetailsServiceImpl;
import com.daka.rocher.security.utils.JwtUtils;
import com.daka.rocher.security.service.LoginAttemptService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;
    private final LoginAttemptService loginAttemptService;
    private final ApiResponseBuilder apiResponseBuilder;

    public JwtAuthenticationFilter(JwtUtils jwtUtils,
                                   UserDetailsServiceImpl userDetailsService,
                                   LoginAttemptService loginAttemptService,
                                   ApiResponseBuilder apiResponseBuilder) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.loginAttemptService = loginAttemptService;
        this.apiResponseBuilder = apiResponseBuilder;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            username = jwtUtils.extractUsername(jwt);
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            System.out.println(username);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            User user = userDetailsService.loadUserByEmail(username);

            // Check if user is blocked due to too many failed attempts
            if (loginAttemptService.isBlocked(user)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                        apiResponseBuilder.getMessage("error.login.account-locked"));
                return;
            }

            if (jwtUtils.isTokenValid(jwt, userDetails)) {
                // Reset failed attempts on successful authentication
                loginAttemptService.loginSucceeded(username);

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                // Increment failed attempts for invalid token
                loginAttemptService.loginFailed(username);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, apiResponseBuilder.getMessage("error.invalid-jwt-token"));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}