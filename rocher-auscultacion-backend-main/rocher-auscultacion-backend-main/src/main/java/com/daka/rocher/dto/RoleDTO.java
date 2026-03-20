package com.daka.rocher.dto;

import com.daka.rocher.enums.RoleName;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDTO {
    private RoleName name;
    private String description;
    private Set<PrivilegeDTO> privileges;
}
