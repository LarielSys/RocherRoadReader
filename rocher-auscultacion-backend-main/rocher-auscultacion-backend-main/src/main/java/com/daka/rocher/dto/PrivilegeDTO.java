package com.daka.rocher.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrivilegeDTO {
    private String module;
    private String description;
    private String route;
    private Boolean isReadable;
    private Boolean isCreatable;
    private Boolean isUpdatable;
    private Boolean isDeletable;
}
