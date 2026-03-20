package com.daka.rocher.repository;

import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.models.WkReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WkReportRepository extends JpaRepository<WkReport, UUID> {
    Optional<WkReport> findByProjectIdAndKilometer(Long projectId, Integer kilometer);

    List<WkReportDTO> findByProjectId(Long id);
}
