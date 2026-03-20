package com.daka.rocher.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadProgressResponse {
    private String uploadId;
    private String filename;
    private String status;
    private long uploadedSize;
    private long totalSize;
    private double progressPercentage;
    private String fileUrl;
    private String errorMessage;
    private Long createdAt;
    private Long completedAt;
}