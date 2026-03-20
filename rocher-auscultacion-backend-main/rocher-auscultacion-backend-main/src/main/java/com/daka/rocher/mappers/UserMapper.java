package com.daka.rocher.mappers;

import com.daka.rocher.dto.PrivilegeDTO;
import com.daka.rocher.dto.RoleDTO;
import com.daka.rocher.dto.UserResponseDTO;
import com.daka.rocher.security.models.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {
    public UserResponseDTO toUserWithPrivilegesDTO(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .paternalLastName(user.getPaternalLastName())
                .maternalLastName(user.getMaternalLastName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .role(RoleDTO.builder()
                        .name(user.getRole().getName())
                        .description(user.getRole().getDescription())
                        .privileges(user.getRole().getPrivileges().stream()
                                .map(priv -> PrivilegeDTO.builder()
                                        .module(priv.getModule().getName())
                                        .description(priv.getModule().getDescription())
                                        .route(priv.getModule().getRoute())
                                        .isReadable(priv.getIsReadable())
                                        .isCreatable(priv.getIsCreatable())
                                        .isUpdatable(priv.getIsUpdatable())
                                        .isDeletable(priv.getIsDeletable())
                                        .build())
                                .collect(Collectors.toSet()))
                        .build())
                .state(user.getState())
                .build();
    }
}