package com.daka.rocher.mappers;

import com.daka.rocher.dto.ClientDTO;
import com.daka.rocher.dto.ClientSummaryDTO;
import com.daka.rocher.models.Client;
import org.mapstruct.*;

import java.util.List;

@Mapper(
    componentModel = "spring",
    uses = {ProjectMapper.class, DateMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ClientMapper {
    
    /**
     * Maps Client entity to ClientDTO
     * Inherits BaseEntity fields (id, createdAt, updatedAt) automatically
     */
    @Mapping(target = "projects", source = "projects")
    ClientDTO toDTO(Client client);
    
    /**
     * Maps ClientDTO to Client entity
     * BaseEntity fields are handled automatically
     */
    @Mapping(target = "projects", ignore = true) // Handle projects separately to avoid circular references
    Client toEntity(ClientDTO clientDTO);
    
    /**
     * Maps Client entity to ClientSummaryDTO (without projects)
     * BaseEntity fields are inherited automatically
     */
    ClientSummaryDTO toSummaryDTO(Client client);
    
    /**
     * Maps list of Client entities to list of ClientDTOs
     */
    List<ClientDTO> toDTOList(List<Client> clients);
    
    /**
     * Maps list of ClientDTOs to list of Client entities
     */
    List<Client> toEntityList(List<ClientDTO> clientDTOs);
    
    /**
     * Maps list of Client entities to list of ClientSummaryDTOs
     */
    List<ClientSummaryDTO> toSummaryDTOList(List<Client> clients);
    
    /**
     * Partial update of Client entity from ClientDTO
     * Preserves BaseEntity audit fields
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "projects", ignore = true)
    void updateClientFromDTO(ClientDTO clientDTO, @MappingTarget Client client);

    /**
     * Updates an existing Client entity with data from ClientDTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "projects", ignore = true)
    void updateEntity(@MappingTarget Client existingClient, ClientDTO clientDTO);
}
