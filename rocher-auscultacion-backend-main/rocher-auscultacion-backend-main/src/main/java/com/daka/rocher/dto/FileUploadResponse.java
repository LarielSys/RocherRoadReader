package com.daka.rocher.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileUploadResponse {
    private boolean success;
    private String message;
    private String uploadId; // Changed from fileUrl to uploadId
    private String fileName;
    private long fileSize;
    private Integer imagesCount;
    private Integer linesCount;
}