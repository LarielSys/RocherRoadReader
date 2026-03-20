package com.daka.rocher.dto;

import com.daka.rocher.enums.State;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ClientDTO extends BaseDTO {
    private String identifier;
    private String name;
    private String rfc;
    private String city;
    private String address;
    private State state;
    private String comments;
    private List<ProjectDTO> projects;
}