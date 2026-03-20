package com.daka.rocher.dto;

import com.daka.rocher.enums.DirectionPart;
import com.daka.rocher.enums.State;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HighwayRoadDTO {
    private Long id;
    private String identifier;
    private String type;
    private String name;
    private String description;
    private Integer lengthKm;
    private Integer lanesNumber;
    private DirectionPart directionPart;
    private String federalEntity;
    private String sectionInitialKm;
    private String sectionEndKm;
    private Boolean isConceded;
    private Boolean limitation;
    private String maintenanceResponsible;
    private State state;
    private String observations;
    private String userRegister;
}