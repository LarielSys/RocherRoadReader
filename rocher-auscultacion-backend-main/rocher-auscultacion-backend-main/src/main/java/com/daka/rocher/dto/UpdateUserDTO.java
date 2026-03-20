package com.daka.rocher.dto;

import com.daka.rocher.enums.RoleName;
import com.daka.rocher.enums.State;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;

@EqualsAndHashCode(callSuper = true)
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)  // Exclude null fields from JSON
public class UpdateUserDTO extends UserDTO {

    @NotNull(message = "Id is required")
    @Min(value = 1, message = "ID must be a positive number")
    private Long id;

    private RoleName role;

    private State state;

    @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$",
            message = "Password must contain at least one digit, one lowercase, one uppercase, and one special character"
    )
    private String password;

    private String passwordConfirmation;

    // Custom validation method
    @AssertTrue(message = "Password and confirmation must match", groups = OnPasswordUpdate.class)
    @JsonIgnore  // Exclude from JSON serialization
    public boolean isPasswordMatching() {
        if (password == null) {
            return true;  // No password change requested
        }
        return password.equals(passwordConfirmation);
    }

    // Validation group for password update scenarios
    public interface OnPasswordUpdate {}
}