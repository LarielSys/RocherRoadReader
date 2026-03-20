package com.daka.rocher.mappers;

import com.daka.rocher.dto.ClientDTO;
import com.daka.rocher.dto.ProjectDTO;
import com.daka.rocher.models.Client;
import com.daka.rocher.models.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ClientMapper.class, ProjectMapper.class, DateMapper.class}
)
public interface ClientProjectMapper {

    /**
     * Maps Client with Projects to ClientDTO with full project details
     */
    @Mapping(target = "projects", source = "projects")
    ClientDTO toClientDTOWithProjects(Client client);

    /**
     * Custom mapping for creating a new project with client reference
     */
    @Mapping(target = "client.id", source = "clientId")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Project toProjectEntityWithClientId(ProjectDTO projectDTO);
}