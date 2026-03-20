package com.daka.rocher.dto;

import com.daka.rocher.enums.State;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponseDTO {
    private Long id;
    private String firstName;
    private String paternalLastName;
    private String maternalLastName;
    private String email;
    private String phone;
    private RoleDTO role;
    private State state;
}
