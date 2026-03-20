package com.daka.rocher.dto;

import com.daka.rocher.enums.UploadStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
public class UploadLogDTO {
    private Long id;
    private UUID uuid;
    private Long clientId;
    private Long projectId;
    private String fileName;
    private String folder;
    private String fileExtension;
    private String fileMime;
    private Long fileSize;
    private Long uploadedSize;
    private UploadStatusEnum status;
    private Integer percentage;
    private String route;
    private Integer totalLines;
    private Integer totalImages;
    private String rootModule;
    private String comments;
    private String multipartUploadId;
    private Long createdAt;
    private Long updatedAt;
}
