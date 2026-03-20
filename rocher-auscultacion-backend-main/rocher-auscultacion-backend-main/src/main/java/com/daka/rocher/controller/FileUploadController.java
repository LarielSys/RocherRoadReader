package com.daka.rocher.controller;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.dto.FileUploadResponse;
import com.daka.rocher.dto.SignedUrlDTO;
import com.daka.rocher.dto.UploadProgressResponse;
import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.exception.EntityNotFoundException;
import com.daka.rocher.hateoas.DeleteResponse;
import com.daka.rocher.models.Client;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.UploadLog;
import com.daka.rocher.repository.ClientRepository;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.UploadLogRepository;
import com.daka.rocher.enums.ModuleName;
import com.daka.rocher.service.OracleObjectStorageService;
import com.daka.rocher.utils.ZipAnalysisResult;
import com.daka.rocher.utils.ZipFileAnalyzer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

import org.apache.commons.io.FilenameUtils;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;


@RestController
@RequestMapping("/api/media")
@CrossOrigin(origins = "*")
@Slf4j
public class FileUploadController {

    private final OracleObjectStorageService storageService;
    private final UploadLogRepository uploadLogRepository;
    private final ApiResponseBuilder apiResponseBuilder;
    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;


    // Allowed file types
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain", "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/zip", "application/x-zip-compressed"
    );

    public FileUploadController(OracleObjectStorageService storageService,
                                UploadLogRepository uploadLogRepository,
                                ClientRepository clientService,
                                ProjectRepository projectService,
                                ApiResponseBuilder apiResponseBuilder) {
        this.storageService = storageService;
        this.uploadLogRepository = uploadLogRepository;
        this.apiResponseBuilder = apiResponseBuilder;
        this.clientRepository = clientService;
        this.projectRepository = projectService;
    }

    @GetMapping("/signed-upload-url")
    public ResponseEntity<?> getUploadUrl(@RequestParam("filename") String filename) {
        try {
            String objectPath = "auscultacion/" + filename;
            Date expirationTime = Date.from(Instant.now().plus(1, ChronoUnit.HOURS));
            String url = storageService.generateUploadUrl(objectPath, expirationTime); // valid 1 hour
            return ResponseEntity.ok(SignedUrlDTO.builder()
                    .url(url)
                    .expires(expirationTime.getTime())
                    .build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Failed to generate upload URL: " + e.getMessage());
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "folder", required = false, defaultValue = "rocher") String folder,
            @RequestParam("clientId") Long clientId,
            @RequestParam("projectId") Long projectId) {
        try {
            validateDocumentFile(file);

            // Validate client
            Optional<Client> optionalClient = clientRepository.findById(clientId);

            if (optionalClient.isEmpty()) {
                throw new EntityNotFoundException(apiResponseBuilder.getMessage("error.client-not-found",
                        new Object[]{clientId}));
            }

            // Validate project
            Optional<Project> optionalProject = projectRepository.findById(projectId);

            if (optionalProject.isEmpty()) {
                throw new EntityNotFoundException(apiResponseBuilder.getMessage("error.project-not-found",
                        new Object[]{projectId}));
            }

            // Validate the project is owned by the client
            Client client = optionalClient.get();
            Optional<Project> project = client.getProjects().stream().filter(p -> Objects.equals(p.getId(), optionalProject.get().getId())).findAny();

            if (project.isEmpty()) {
                throw new EntityNotFoundException(apiResponseBuilder.getMessage("error.project-not-owned-by-client",
                        new Object[]{clientId, projectId}));
            }

            // Count the number of lines and images
            ZipAnalysisResult result = ZipFileAnalyzer.analyzeZip(file.getInputStream());

            // Create upload log
            UploadLog log = UploadLog.builder()
                    .client(client)
                    .project(project.get())
                    .fileName(file.getOriginalFilename())
                    .folder(folder)
                    .uploadedSize(0L)
                    .fileExtension(FilenameUtils.getExtension(file.getOriginalFilename()))
                    .fileMime(new Tika().detect(file.getInputStream()))
                    .rootModule(ModuleName.MEDIA_MANAGEMENT_MODULE.name())
                    .totalImages(result.imageCount)
                    .totalLines(result.txtLineCount)
                    .fileSize(file.getSize())
                    .status(UploadStatusEnum.INITIATED)
                    .createdAt(LocalDateTime.now())
                    .percentage(0.0)
                    .build();

            UploadLog saveLog = uploadLogRepository.save(log);

            // Start async upload
            storageService.uploadLargeFileAsync(log,
                    file.getInputStream());

            FileUploadResponse response = new FileUploadResponse(
                    true,
                    apiResponseBuilder.getMessage("message.upload_successful"),
                    saveLog.getUuid().toString(),
                    file.getOriginalFilename(),
                    file.getSize(),
                    result.imageCount,
                    result.txtLineCount
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error(apiResponseBuilder.getMessage("error.upload_failed"), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new FileUploadResponse(false, apiResponseBuilder.getMessage("error.initialized_upload_failed"),
                            null, null, 0, 0, 0));
        }
    }


    @GetMapping("/download/{uploadId}")
    public void download(@PathVariable("uploadId") String uploadId, HttpServletResponse response) {
        Optional<UploadLog> log = uploadLogRepository.findByUuid(UUID.fromString(uploadId));
        if (log.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        UploadLog uploadLog = log.get();

        try (InputStream inputStream = storageService.downloadObject(uploadLog);
             OutputStream outputStream = response.getOutputStream()) {

            // Set headers
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + uploadLog.getFileName() + "\"");
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            response.setHeader(HttpHeaders.PRAGMA, "no-cache");
            response.setHeader(HttpHeaders.EXPIRES, "0");

            String mimeType = uploadLog.getFileMime();
            if (mimeType == null || mimeType.isBlank()) {
                mimeType = "application/octet-stream";
            }
            response.setContentType(mimeType);

            if (uploadLog.getFileSize() != null) {
                response.setContentLengthLong(uploadLog.getFileSize());
            }

            // Stream file
            byte[] buffer = new byte[1024 * 1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                outputStream.flush();
            }

        } catch (IOException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{uploadId}")
    public ResponseEntity<?> deleteOrCancelUpload(@PathVariable(name = "uploadId") String uploadId) {
        Optional<UploadLog> log = uploadLogRepository.findByUuid(UUID.fromString(uploadId));

        if (log.isPresent()) {
            // Delete the object from the bucket
            storageService.deleteObject(log.get());

            // Delete the log
            uploadLogRepository.delete(log.get());

            // Return
            return ResponseEntity.ok(Map.of(
                    "message", apiResponseBuilder.getMessage("message.file-deleted"),
                    "id", log.get().getUuid().toString()
            ));
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        if (!ALLOWED_IMAGE_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("Invalid image type. Allowed types: JPEG, PNG, GIF, WebP");
        }

        // 15 GB limit for images
        if (file.getSize() > 15L * 1024L * 1024 * 1024) {
            throw new IllegalArgumentException("Image size exceeds 15 GB limit");
        }
    }

    private void validateDocumentFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String contentType = file.getContentType();
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        boolean isZipByExtension = "zip".equalsIgnoreCase(extension);
        boolean isGenericBinary = contentType == null || "application/octet-stream".equalsIgnoreCase(contentType);

        // Some clients upload ZIP with generic octet-stream content type.
        if (!ALLOWED_DOCUMENT_TYPES.contains(contentType) && !(isZipByExtension && isGenericBinary)) {
            throw new IllegalArgumentException("Invalid document type. Allowed types: PDF, DOC, DOCX, TXT, XLS, XLSX, ZIP");
        }

        // 5GB limit for documents
        if (file.getSize() > 15L * 1024 * 1024 * 1024) {
            throw new IllegalArgumentException("Document size exceeds 15GB limit");
        }
    }
}