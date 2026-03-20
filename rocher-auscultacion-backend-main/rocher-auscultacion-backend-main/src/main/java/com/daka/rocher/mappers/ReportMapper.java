package com.daka.rocher.mappers;

import com.daka.rocher.dto.ReportDTO;
import com.daka.rocher.models.Report;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = { DateMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReportMapper {
    ReportDTO toDTO(Report report);

    List<ReportDTO> toDTOList(List<Report> reports);
}
