package com.daka.rocher.hateoas;

import com.daka.rocher.dto.UserResponseDTO;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;

@Getter
public class UserResource extends RepresentationModel<UserResource> {
    private final UserResponseDTO user;

    public UserResource(UserResponseDTO user) {
        this.user = user;
    }
}
