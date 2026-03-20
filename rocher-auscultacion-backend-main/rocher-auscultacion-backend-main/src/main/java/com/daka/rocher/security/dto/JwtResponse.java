package com.daka.rocher.security.dto;


import com.daka.rocher.dto.UserDTO;
import com.daka.rocher.dto.UserResponseDTO;
import lombok.Data;

@Data
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private UserResponseDTO user;

    public JwtResponse(String token, UserResponseDTO user) {
        this.token = token;
        this.user = user;
    }
}
