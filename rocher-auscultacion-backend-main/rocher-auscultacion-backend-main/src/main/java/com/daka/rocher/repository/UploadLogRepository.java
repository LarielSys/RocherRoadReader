package com.daka.rocher.repository;

import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.models.UploadLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UploadLogRepository extends JpaRepository<UploadLog, UUID>, JpaSpecificationExecutor<UploadLog> {
    List<UploadLog> findByStatusIn(List<UploadStatusEnum> statuses);

    Optional<UploadLog> findByUuid(UUID uploadId);
}