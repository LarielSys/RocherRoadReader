package com.daka.rocher.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

import com.daka.rocher.models.Report;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProjectDTO extends BaseDTO {
    private Long clientId;
    private ClientSummaryDTO client;
    private String work;
    private String section;
    private String highwayRoad;
    private String inspectionType;
    private String lane;
    private Integer kmStart;
    private Integer kmEnd;
    private Double maximumCrackOpening;
    private String analyzedLayer;
    private String direction;
    private String executor;
    private String contract;
    private LocalDateTime calculationDate;
    private String measuresToBeEvaluated;
    private String dimensioning;
    private Double width;
    private Double laneWidth;
    private List<Integer> sectioning;
    private String createdBy;
    private String updatedBy;
    private List<UploadLogDTO> files;
    @JsonIgnore
    private List<WkReportDTO> wkReports;
    private List<ReportDTO> reports;

    public ProjectDTO toSnapshotView() {
        ProjectDTO copy = new ProjectDTO();
        copy.setClient(this.client);
        copy.setWork(this.work);
        copy.setSection(this.section);
        copy.setKmStart(this.kmStart);
        copy.setKmEnd(this.kmEnd);
        copy.setHighwayRoad(this.highwayRoad);
        copy.setInspectionType(this.inspectionType);
        copy.setLane(this.lane);
        copy.setDirection(this.direction);
        copy.setMaximumCrackOpening(this.maximumCrackOpening);
        copy.setAnalyzedLayer(this.analyzedLayer);
        copy.setExecutor(this.executor);
        copy.setContract(this.contract);
        copy.setCalculationDate(this.calculationDate);
        copy.setMeasuresToBeEvaluated(this.measuresToBeEvaluated);
        copy.setDimensioning(this.dimensioning);
        copy.setWidth(this.width);
        copy.setLaneWidth(this.laneWidth);
        copy.setSectioning(this.sectioning);
        return copy;
    }

}
