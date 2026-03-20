package com.daka.rocher.controller;

import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.Report;
import com.daka.rocher.service.ProjectService;
import com.daka.rocher.service.ReportService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;
    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<Report> createReport(@Valid @RequestBody Report report) {
        Report created = reportService.createReport(report);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Report> getReportById(@PathVariable("id") UUID id) {
        try {
            Report report = reportService.getReportById(id);
            return ResponseEntity.ok(report);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<Report>> getAllReportsPaged(Pageable pageable) {
        return ResponseEntity.ok(reportService.getAllReports(pageable));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Report>> getReportsByProject(@PathVariable("projectId") Long projectId) {
        try {
            Project project = projectService.getEntityById(projectId);
            return ResponseEntity.ok(reportService.getReportsByProject(project));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Report>> getReportsByStatus(@PathVariable UploadStatusEnum status) {
        return ResponseEntity.ok(reportService.getReportsByStatus(status));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable("id") UUID id, @RequestBody Report reportDetails) {
        try {
            Report updated = reportService.updateReport(id, reportDetails);
            return ResponseEntity.ok(updated);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Report> updateReportStatus(@PathVariable("id") UUID id, @RequestParam UploadStatusEnum status) {
        try {
            return ResponseEntity.ok(reportService.updateReportStatus(id, status));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/uploaded-size")
    public ResponseEntity<Report> updateUploadedSize(@PathVariable("id") UUID id, @RequestParam Long size) {
        try {
            return ResponseEntity.ok(reportService.updateUploadedSize(id, size));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{reportId}")
    public ResponseEntity<Void> deleteReport(@PathVariable("reportId") UUID reportId) {
        try {
            reportService.deleteReport(reportId); // <- se encarga de eliminar de DB
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error al eliminar el reporte con id {}", reportId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
