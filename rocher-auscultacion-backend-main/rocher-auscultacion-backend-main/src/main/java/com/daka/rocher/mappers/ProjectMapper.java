package com.daka.rocher.mappers;

import com.daka.rocher.dto.ProjectDTO;
import com.daka.rocher.models.Project;
import org.mapstruct.*;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {ReportMapper.class, DateMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProjectMapper {

    /**
     * Maps Project entity to ProjectDTO
     * BaseEntity fields (id, createdAt, updatedAt) are inherited automatically
     */
    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "client", source = "client")
    @Mapping(target = "files", source = "files")
    @Mapping(target = "wkReports", source = "wkReports")
    @Mapping(target = "reports", source = "reports")
    ProjectDTO toDTO(Project project);

    /**
     * Maps ProjectDTO to Project entity
     * BaseEntity fields are handled automatically
     */
    @Mapping(target = "client.id", source = "clientId", ignore = true)
    @Mapping(target = "files", source = "files")
    @Mapping(target = "wkReports", source = "wkReports")
    @Mapping(target = "reports", ignore = true)
    Project toEntity(ProjectDTO projectDTO);

    /**
     * Maps list of Project entities to list of ProjectDTOs
     */
    List<ProjectDTO> toDTOList(List<Project> projects);

    /**
     * Maps list of ProjectDTOs to list of Project entities
     */
    List<Project> toEntityList(List<ProjectDTO> projectDTOs);

    /**
     * Partial update of Project entity from ProjectDTO
     * Preserves BaseEntity audit fields
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "client.id", source = "clientId")
    void updateProjectFromDTO(ProjectDTO projectDTO, @MappingTarget Project project);

    /**
     * Updates an existing Project entity with data from ProjectDTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "client", ignore = true)
    void updateEntity(@MappingTarget Project existingProject, ProjectDTO projectDTO);


}
