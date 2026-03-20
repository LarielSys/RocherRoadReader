package com.daka.rocher.mappers;

import com.daka.rocher.dto.ProjectDTO;
import com.daka.rocher.dto.UploadLogDTO;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.UploadLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {DateMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UploadLogMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "projectId", source = "project.id")
    UploadLogDTO toDTO(UploadLog log);

    @Mapping(target = "client", ignore = true)
    @Mapping(target = "project", ignore = true)
    UploadLog toEntity(UploadLogDTO projectDTO);

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "projectId", source = "project.id")
    List<UploadLogDTO> toDTOList(List<UploadLog> logs);

    @Mapping(target = "client.id", source = "clientId")
    @Mapping(target = "project.id", source = "projectId")
    List<UploadLog> toEntityList(List<UploadLogDTO> logs);
}
