package com.daka.rocher.dto;

import com.daka.rocher.enums.UploadStatusEnum;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDTO {
    private UUID id;
    private Long version;
    private String fileName;
    private String folder;
    private String fileExtension;
    private String fileMime;
    private Long fileSize;
    private Long uploadedSize;
    private UploadStatusEnum status;
    private String route;
    private Long createdAt;
    private Long updatedAt;
}
