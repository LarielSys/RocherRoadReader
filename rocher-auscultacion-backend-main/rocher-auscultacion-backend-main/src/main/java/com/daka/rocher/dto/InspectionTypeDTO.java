package com.daka.rocher.dto;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspectionTypeDTO {
    private Long id;
    private String inspectionType;
    private String location;
    private String regulation;
    private Date terminationDate;
    private String status;
    private String description;
    private String observations;
    private String registeredUser;
}