package com.daka.rocher.service;

import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.mappers.WkReportMapper;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.WkReport;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.WkReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WkReportService {
    private final WkReportRepository wkReportRepository;
    private final ProjectRepository projectRepository;
    private final WkReportMapper wkReportMapper;

    public WkReportService(WkReportRepository wkReportRepository, ProjectRepository projectRepository, WkReportMapper wkReportMapper) {
        this.wkReportRepository = wkReportRepository;
        this.projectRepository = projectRepository;
        this.wkReportMapper = wkReportMapper;
    }

    @Transactional
    public List<WkReport> updateOrCreate(Long projectId, List<WkReportDTO> wkReportDTOs) {
        // Get the project reference without loading the entire entity
        Project project = projectRepository.getReferenceById(projectId);

        // Convert DTOs to entities
        List<WkReport> wkReports = wkReportMapper.toEntityList(wkReportDTOs);

        // Set project reference and handle updates/creates
        wkReports.forEach(wkReport -> {
            // Set the project relationship
            wkReport.setProject(project);

            // Check if this report already exists (by kilometer)
            if (wkReport.getKilometer() != null) {
                wkReportRepository.findByProjectIdAndKilometer(projectId, wkReport.getKilometer())
                        .ifPresent(existing -> {
                            // Update the existing report's ID to perform merge
                            wkReport.setId(existing.getId());
                        });
            }
        });

        // Save all (will create new or update existing based on ID)
        return wkReportRepository.saveAll(wkReports);
    }

    public List<WkReportDTO> findByProjectId(Long id) {
        return wkReportRepository.findByProjectId(id);
    }

    @Transactional
    public void deleteAllByProjectId(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Proyecto no encontrado con ID: " + projectId));

        // Eliminar explícitamente los wkReports del proyecto
        List<WkReport> reportsToDelete = project.getWkReports();
        wkReportRepository.deleteAll(reportsToDelete);
        project.getWkReports().clear(); // importante si quieres limpiar la relación en memoria
    }
}
