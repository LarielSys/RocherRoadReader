package com.daka.rocher.dto;

import com.daka.rocher.enums.Direction;
import com.daka.rocher.enums.LaneType;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaneDTO {
    private Long id;
    private String laneKey;
    private String description;
    private LaneType laneType;
    private Direction direction;
    private BigDecimal widthMeters;
    private String surfaceType;
    private String analysisLayer;
    private String laneUsage;
    private Integer startKm;
    private Integer endKm;
    private String status;
    private String observations;
    private Short clientId;
    private String client;
    private Short highwayId;
    private Short sectionId;
    private Boolean hasShoulder;
    private BigDecimal shoulderWidth;
    private String registeredUser;
}