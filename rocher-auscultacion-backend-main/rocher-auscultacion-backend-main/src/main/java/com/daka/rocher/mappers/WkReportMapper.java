package com.daka.rocher.mappers;

import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.models.WkReport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", uses = {DateMapper.class}, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WkReportMapper {

    @Mapping(target = "project", ignore = true)
        // We'll set this manually
    WkReport toEntity(WkReportDTO dto);

    @Mapping(source = "project.id", target = "projectId")
    WkReportDTO toDTO(WkReport entity);

    List<WkReport> toEntityList(List<WkReportDTO> dtos);

    List<WkReportDTO> toDTOList(List<WkReport> entities);
}