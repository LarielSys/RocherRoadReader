package com.daka.rocher.service;

import com.daka.rocher.repository.ReportRepository;
import org.springframework.stereotype.Service;

import com.daka.rocher.models.Report;
import com.daka.rocher.models.Project;
import com.daka.rocher.enums.UploadStatusEnum;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    /**
     * Create a new report
     *
     * @param report the report to create
     * @return the created report
     */
    @Transactional
    public Report createReport(Report report) {
        report.setId(null); // Ensure we're creating new
        report.setCreatedAt(LocalDateTime.now()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        report.setUpdatedAt(LocalDateTime.now()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        if (report.getStatus() == null) {
            report.setStatus(UploadStatusEnum.IN_PROGRESS);
        }
        return reportRepository.save(report);
    }

    /**
     * Get a report by ID
     *
     * @param id the report ID
     * @return the found report
     * @throws EntityNotFoundException if report not found
     */
    public Report getReportById(UUID id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Report not found with id: " + id));
    }

    /**
     * Get all reports
     *
     * @return list of all reports
     */
    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    /**
     * Get all reports with pagination
     *
     * @param pageable pagination information
     * @return page of reports
     */
    public Page<Report> getAllReports(Pageable pageable) {
        return reportRepository.findAll(pageable);
    }

    /**
     * Get reports by project
     *
     * @param project the project to filter by
     * @return list of reports for the project
     */
    public List<Report> getReportsByProject(Project project) {
        return reportRepository.findByProject(project);
    }

    /**
     * Get reports by status
     *
     * @param status the status to filter by
     * @return list of reports with the given status
     */
    public List<Report> getReportsByStatus(UploadStatusEnum status) {
        return reportRepository.findByStatus(status);
    }

    /**
     * Update a report
     *
     * @param id            the ID of the report to update
     * @param reportDetails the report details to update
     * @return the updated report
     * @throws EntityNotFoundException if report not found
     */
    @Transactional
    public Report updateReport(UUID id, Report reportDetails) {
        Report report = getReportById(id);

        report.setVersion(reportDetails.getVersion() != null ? reportDetails.getVersion() : report.getVersion());
        report.setFileName(reportDetails.getFileName() != null ? reportDetails.getFileName() : report.getFileName());
        report.setFolder(reportDetails.getFolder() != null ? reportDetails.getFolder() : report.getFolder());
        report.setFileExtension(reportDetails.getFileExtension() != null ? reportDetails.getFileExtension() : report.getFileExtension());
        report.setFileMime(reportDetails.getFileMime() != null ? reportDetails.getFileMime() : report.getFileMime());
        report.setFileSize(reportDetails.getFileSize() != null ? reportDetails.getFileSize() : report.getFileSize());
        report.setUploadedSize(reportDetails.getUploadedSize() != null ? reportDetails.getUploadedSize() : report.getUploadedSize());
        report.setStatus(reportDetails.getStatus() != null ? reportDetails.getStatus() : report.getStatus());
        report.setRoute(reportDetails.getRoute() != null ? reportDetails.getRoute() : report.getRoute());
        report.setProject(reportDetails.getProject() != null ? reportDetails.getProject() : report.getProject());

        report.setUpdatedAt(LocalDateTime.now()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());

        return reportRepository.save(report);
    }

    /**
     * Update report status
     *
     * @param id     the report ID
     * @param status the new status
     * @return the updated report
     * @throws EntityNotFoundException if report not found
     */
    @Transactional
    public Report updateReportStatus(UUID id, UploadStatusEnum status) {
        Report report = getReportById(id);
        report.setStatus(status);
        report.setUpdatedAt(LocalDateTime.now()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        return reportRepository.save(report);
    }

    /**
     * Update uploaded size
     *
     * @param id           the report ID
     * @param uploadedSize the new uploaded size
     * @return the updated report
     * @throws EntityNotFoundException if report not found
     */
    @Transactional
    public Report updateUploadedSize(UUID id, Long uploadedSize) {
        Report report = getReportById(id);
        report.setUploadedSize(uploadedSize);
        report.setUpdatedAt(LocalDateTime.now()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        return reportRepository.save(report);
    }

    /**
     * Delete a report
     *
     * @param id the ID of the report to delete
     * @throws EntityNotFoundException if report not found
     */
    @Transactional
    public void deleteReport(UUID id) {
        Report report = getReportById(id);
        reportRepository.delete(report);
    }

    /**
     * Check if a report exists by ID
     *
     * @param id the report ID
     * @return true if exists, false otherwise
     */
    public boolean existsById(UUID id) {
        return reportRepository.existsById(id);
    }
}