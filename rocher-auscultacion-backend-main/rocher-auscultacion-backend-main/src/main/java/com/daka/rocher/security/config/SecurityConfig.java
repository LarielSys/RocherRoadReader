package com.daka.rocher.security.config;

import com.daka.rocher.filter.CharsetFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public FilterRegistrationBean<CharsetFilter> charsetFilter() {
        FilterRegistrationBean<CharsetFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new CharsetFilter());
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/swagger-resources/**",
                "/webjars/**"
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // ALLOW EVERYONE TO LOGIN AND ACCESS SPECIFIC ENDPOINTS
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/verify",
                                "/api/media/**",
                                "/api/clients/**",  // Allow access to all clients endpoints
                                "/api/projects/**",  // Allow access to all projects endpoints
                                "/api/reports/**"
                        ).permitAll()
                        // SUPERUSER EVERYTHING
                        .requestMatchers(Arrays.toString(new HttpMethod[]{
                                HttpMethod.GET,
                                HttpMethod.POST,
                                HttpMethod.PUT,
                                HttpMethod.DELETE,
                                HttpMethod.PATCH
                        }), "/api/**").hasRole("SUPERUSER")
                        // ADMIN
                        .requestMatchers(Arrays.toString(new HttpMethod[]{
                                HttpMethod.GET,
                                HttpMethod.POST,
                                HttpMethod.PUT,
                                HttpMethod.DELETE,
                                HttpMethod.PATCH
                        }), "/api/media/**", "/api/reports/**").hasRole("ADMIN")
                        // SUPERVISOR
                        .requestMatchers(Arrays.toString(new HttpMethod[]{HttpMethod.POST}),
                                "/api/media/**").hasRole("SUPERVISOR")
                        .requestMatchers(Arrays.toString(new HttpMethod[]{HttpMethod.GET}),
                                "/api/reports/**").hasRole("SUPERVISOR")
                        // USER
                        .requestMatchers(Arrays.toString(new HttpMethod[]{HttpMethod.GET}),
                                "/api/reports/**").hasRole("USER")
                        // Make sure error endpoint is permitted
                        .requestMatchers("/error", "api/upload").permitAll()
                        // Allow Swagger/OpenAPI endpoints without authentication
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/swagger-resources",
                                "/webjars/**"
                        ).permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setExposedHeaders(List.of("Authorization"));  // Important if you're returning JWT in headers
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);  // Cache preflight requests for 1 hour
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);  // Apply to all paths
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
