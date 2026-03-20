package com.daka.rocher.repository;

import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, UUID> {
    List<Report> findByProject(Project project);

    List<Report> findByStatus(UploadStatusEnum status);
}
