package com.daka.rocher.dto;

import com.daka.rocher.enums.RoleName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CreateUserDTO extends UserDTO {

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=.!?*()\\[\\]{}|\\\\/_~`\"':;,<>\\-·¡¿§±°¢£¤¥¦©®™µ¶])(?=\\S+$).{8,}$",
            message = "Password must contain: 1 digit, 1 lowercase, 1 uppercase, 1 special character, and no spaces"
    )
    private String password;

    @NotBlank(message = "Password confirmation is required")
    private String passwordConfirmation;

    @NotNull(message = "Role is required")
    private RoleName role;

    // Custom validation for password match
    @AssertTrue(message = "Password and confirmation must match")
    @JsonIgnore
    public boolean isPasswordMatching() {
        return password != null && password.equals(passwordConfirmation);
    }

    // Custom validation for role (example)
    @AssertTrue(message = "Invalid role specified")
    @JsonIgnore
    public boolean isValidRole() {
        return role != null;
    }
}