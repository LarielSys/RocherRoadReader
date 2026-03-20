package com.daka.rocher.security.service;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final ApiResponseBuilder apiResponseBuilder;

    public UserDetailsServiceImpl(UserRepository userRepository, ApiResponseBuilder apiResponseBuilder) {
        this.userRepository = userRepository;
        this.apiResponseBuilder = apiResponseBuilder;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        User user = userRepository.findByEmailOrUsernameWithRole(identifier)
                .orElseThrow(() -> new UsernameNotFoundException(apiResponseBuilder.getMessage("error.username-not-found",
                        new Object[]{identifier})));

        return mapToUserDetails(user);
    }

    public User loadUserByEmail(String email) throws UsernameNotFoundException {
        return userRepository.findByEmailWithRole(email)
                .orElseThrow(() -> new UsernameNotFoundException(apiResponseBuilder.getMessage("error.username-not-found",
                        new Object[]{email})));
    }

    private UserDetails mapToUserDetails(User user) {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().getName().name());

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),            // username
                user.getPassword(),    // password
                List.of(authority)         // authorities
        );
    }
}
