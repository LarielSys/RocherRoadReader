package com.daka.rocher.service;

import com.daka.rocher.dto.*;
import com.daka.rocher.enums.Severidad;
import com.daka.rocher.exception.EntityNotFoundException;
import com.daka.rocher.mappers.ProjectMapper;
import com.daka.rocher.mappers.UploadLogMapper;
import com.daka.rocher.mappers.WkReportMapper;
import com.daka.rocher.models.*;
import com.daka.rocher.repository.ClientRepository;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.ReportRepository;
import com.daka.rocher.specification.ProjectSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final ProjectMapper projectMapper;
    private final UploadLogMapper uploadLogMapper;
    private final WkReportMapper wkReportMapper;
    private final ClientService clientService;
    private final OracleObjectStorageService storageService;
    private final ReportRepository reportRepository;



    @Transactional(readOnly = true)
    public Page<ProjectDTO> findAll(Long clientId, String work, String section, String highwayRoad,
                                    String inspectionType, String direction, Pageable pageable) {
        Specification<Project> spec = Specification
                .where(ProjectSpecification.withClientId(clientId))
                .and(ProjectSpecification.withWork(work))
                .and(ProjectSpecification.withSection(section))
                .and(ProjectSpecification.withHighway(highwayRoad))
                .and(ProjectSpecification.withInspectionType(inspectionType))
                .and(ProjectSpecification.withDirection(direction));

        return projectRepository.findAll(spec, pageable)
                .map(projectMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public ProjectDTO findById(Long id) {
        return projectMapper.toDTO(projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id)));
    }

    @Transactional(readOnly = true)
    public Project getEntityById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id));
    }

    
    @Transactional
    public ProjectDTO create(ProjectDTO projectDTO) {
        // Validate relationships
        validateRelationships(projectDTO);

        Project project = projectMapper.toEntity(projectDTO);

        if (projectDTO.getClientId() != null) {
            Optional<Client> optionalClient = clientRepository.findById(projectDTO.getClientId());
            optionalClient.ifPresent(project::setClient);
        }

        Project savedProject = projectRepository.save(project);
        return projectMapper.toDTO(savedProject);
    }

    @Transactional
    public ProjectDTO update(Long id, ProjectDTO projectDTO) {
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id));

        validateRelationships(projectDTO);
        projectMapper.updateEntity(existingProject, projectDTO);

        if (projectDTO.getClientId() != null) {
            Client client = clientRepository.findById(projectDTO.getClientId())
                    .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + projectDTO.getClientId()));
            existingProject.setClient(client);
        }

        Project updatedProject = projectRepository.save(existingProject);
        return projectMapper.toDTO(updatedProject);
    }

    @Transactional
    public void delete(Long id) {
        Optional<Project> optionalProject = projectRepository.findById(id);

        if (optionalProject.isPresent()) {
            // Delete files from the bucket
            optionalProject.get().getFiles().forEach(storageService::deleteObject);

            // Finally delete the entire project
            projectRepository.deleteById(id);
        } else {
            throw new EntityNotFoundException("Project not found with id: " + id);
        }
    }

    @Transactional(readOnly = true)
    public Page<ProjectDTO> findByClientId(Long clientId, Pageable pageable) {
        // Validate client exists
        clientService.findById(clientId);

        // Fetch projects with pagination
        Page<Project> projectPage = projectRepository.findByClientId(clientId, pageable);

        // Map Project entities to DTOs and maintain pagination info
        return projectPage.map(project -> {
            ProjectDTO dto = projectMapper.toDTO(project);
            // Set client ID if not already set in the mapper
            dto.setClientId(clientId);
            return dto;
        });
    }

    private void validateRelationships(ProjectDTO projectDTO) {
        if (projectDTO.getClientId() != null) {
            clientService.findById(projectDTO.getClientId());
        }
    }
}