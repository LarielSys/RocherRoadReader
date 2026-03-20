package com.daka.rocher.service;

import com.daka.rocher.config.OracleCloudConfig;
import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.models.Report;
import com.daka.rocher.models.UploadLog;
import com.daka.rocher.repository.UploadLogRepository;
import com.daka.rocher.utils.ProgressTrackingInputStream;
import com.oracle.bmc.auth.AuthenticationDetailsProvider;
import com.oracle.bmc.auth.SimpleAuthenticationDetailsProvider;
import com.oracle.bmc.auth.SimplePrivateKeySupplier;
import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.ObjectStorageClient;
import com.oracle.bmc.objectstorage.requests.*;
import com.oracle.bmc.objectstorage.responses.*;
import com.oracle.bmc.objectstorage.model.*;
import com.oracle.bmc.Region;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class OracleObjectStorageService {

    private final ObjectStorage objectStorageClient;
    private final OracleCloudConfig config;
    private final UploadLogRepository uploadLogRepository;
    private final Path localStorageRoot;

    public OracleObjectStorageService(OracleCloudConfig config,
                                      UploadLogRepository uploadLogRepository) {
        this.config = config;
        this.uploadLogRepository = uploadLogRepository;
        this.localStorageRoot = Paths.get(config.getLocalBasePath()).toAbsolutePath().normalize();

        // Allow local startup without OCI credentials; uploads will fail with a clear message.
        if (isBlank(config.getRegion()) || isBlank(config.getTenancyId()) || isBlank(config.getUserId())
                || isBlank(config.getFingerprint()) || isBlank(config.getPrivateKeyPath())
                || isBlank(config.getBucketName()) || isBlank(config.getNamespace())) {
            log.warn("Oracle Cloud config is incomplete. Falling back to local storage at {}", localStorageRoot);
            this.objectStorageClient = null;
            return;
        }

        AuthenticationDetailsProvider provider = SimpleAuthenticationDetailsProvider.builder()
                .tenantId(config.getTenancyId())
                .userId(config.getUserId())
                .fingerprint(config.getFingerprint())
                .privateKeySupplier(new SimplePrivateKeySupplier(config.getPrivateKeyPath()))
                .build();

        this.objectStorageClient = ObjectStorageClient.builder()
                .region(Region.fromRegionId(config.getRegion()))
                .build(provider);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void ensureObjectStorageConfigured() {
        if (objectStorageClient == null) {
            throw new IllegalStateException("Oracle Object Storage is not configured for this environment.");
        }
    }

    private boolean isLocalMode() {
        return objectStorageClient == null;
    }

    private Path localPathForObject(String objectName) {
        String normalized = objectName.replace("\\", "/");
        return localStorageRoot.resolve(normalized).normalize();
    }

    private void saveToLocalStorage(String objectName, InputStream fileInputStream) throws IOException {
        Path filePath = localPathForObject(objectName);
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.copy(fileInputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
    }

    private String localFileUrl(String objectName) {
        return "local://" + objectName.replace("\\", "/");
    }

    public String uploadDirectlySimple(String objectPath, InputStream fileInputStream,
                                       String contentType, long fileSize) throws IOException {

        if (isLocalMode()) {
            saveToLocalStorage(objectPath, fileInputStream);
            return localFileUrl(objectPath);
        }

        ensureObjectStorageConfigured();

        PutObjectRequest request = PutObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(objectPath)
                .contentType(contentType)
                .contentLength(fileSize)
                .putObjectBody(fileInputStream)
                .build();

        objectStorageClient.putObject(request);

        return String.format("https://objectstorage.%s.oraclecloud.com/n/%s/b/%s/o/%s",
                config.getRegion(), config.getNamespace(), config.getBucketName(), objectPath);
    }

    @Async("taskExecutor")
    public void uploadLargeFileAsync(UploadLog log, InputStream fileInputStream) {

        try (fileInputStream) {
            try {
                OracleObjectStorageService.log.info("Starting async upload for file: {} ({})", log.getFileName(), log.getUuid().toString());

                // Update status to processing
                log.setStatus(UploadStatusEnum.PROCESSING);
                log.setPercentage(log.getProgressPercentage());
                uploadLogRepository.save(log);

                String objectName = generateFileName(log);
                String contentType = log.getFileMime();

                // Determine upload strategy based on file size
                String fileUrl;
                if (log.getFileSize() > 100 * 1024 * 1024) { // Files > 100MB use multipart upload
                    fileUrl = uploadWithMultipart(log.getUuid(), fileInputStream, objectName, contentType, log.getFileSize());
                } else {
                    fileUrl = uploadDirectly(log.getUuid(), fileInputStream, objectName, contentType, log.getFileSize());
                }

                // Mark as completed
                log.setStatus(UploadStatusEnum.COMPLETED);
                log.setRoute(fileUrl);
                log.setUpdatedAt(LocalDateTime.now());
                log.setPercentage(100.0);
                log.setUploadedSize(log.getFileSize());
                uploadLogRepository.save(log);

                OracleObjectStorageService.log.info("Upload completed successfully: {}", log.getUuid().toString());
                CompletableFuture.completedFuture(fileUrl);

            } catch (Exception e) {
                OracleObjectStorageService.log.error("Carga fallida por {}: {}", log.getUuid().toString(), e.getMessage(), e);

                // Mark as failed
                log.setStatus(UploadStatusEnum.FAILED);
                log.setComments(e.getMessage());
                log.setPercentage(log.getProgressPercentage());
                uploadLogRepository.save(log);

                throw new RuntimeException("Upload failed", e);
            }
        } catch (IOException e) {
            OracleObjectStorageService.log.error("Error closing input stream", e);
        }
    }

    private String uploadDirectly(UUID uploadId, InputStream fileInputStream, String objectName,
                                  String contentType, long fileSize) throws IOException {

        if (isLocalMode()) {
            saveToLocalStorage(objectName, fileInputStream);
            updateProgress(uploadId, fileSize, "Uploaded (local storage)");
            return localFileUrl(objectName);
        }

        ensureObjectStorageConfigured();

        UploadLog log = uploadLogRepository.findByUuid(uploadId).orElse(null);
        if (log != null) {
            log.setPercentage(log.getPercentage());
            log.setStatus(UploadStatusEnum.IN_PROGRESS);
            uploadLogRepository.save(log);
        }

        // Create progress tracking input stream
        ProgressTrackingInputStream progressStream = new ProgressTrackingInputStream(
                fileInputStream, fileSize,
                (bytesUploaded) -> updateProgress(uploadId, bytesUploaded, "Uploading...")
        );

        PutObjectRequest request = PutObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(objectName)
                .contentType(contentType)
                .contentLength(fileSize)
                .putObjectBody(progressStream)
                .build();

        objectStorageClient.putObject(request);

        return String.format("https://objectstorage.%s.oraclecloud.com/n/%s/b/%s/o/%s",
                config.getRegion(), config.getNamespace(), config.getBucketName(), objectName);
    }

    private String uploadWithMultipart(UUID uploadId, InputStream fileInputStream, String objectName,
                                       String contentType, long fileSize) throws IOException {

        if (isLocalMode()) {
            return uploadDirectly(uploadId, fileInputStream, objectName, contentType, fileSize);
        }

        ensureObjectStorageConfigured();

        UploadLog log = uploadLogRepository.findByUuid(uploadId).orElse(null);

        // Step 1: Create multipart upload
        if (log != null) {
            log.setPercentage(log.getProgressPercentage());
            uploadLogRepository.save(log);
        }

        CreateMultipartUploadRequest createRequest = CreateMultipartUploadRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .createMultipartUploadDetails(
                        CreateMultipartUploadDetails.builder()
                                .object(objectName)
                                .contentType(contentType)
                                .build()
                )
                .build();

        CreateMultipartUploadResponse createResponse = objectStorageClient.createMultipartUpload(createRequest);
        String multipartUploadId = createResponse.getMultipartUpload().getUploadId();

        // Update upload status with multipart ID
        if (log != null) {
            log.setMultipartUploadId(multipartUploadId);
            log.setStatus(UploadStatusEnum.IN_PROGRESS);
            log.setPercentage(log.getProgressPercentage());
            uploadLogRepository.save(log);
        }

        try {
            // Step 2: Upload parts
            List<CommitMultipartUploadPartDetails> parts = new ArrayList<>();
            byte[] buffer = new byte[(int) config.getChunkSize()];
            int partNumber = 1;
            int bytesRead;
            long totalBytesUploaded = 0;

            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                byte[] partData = Arrays.copyOf(buffer, bytesRead);

                UploadPartRequest partRequest = UploadPartRequest.builder()
                        .namespaceName(config.getNamespace())
                        .bucketName(config.getBucketName())
                        .objectName(objectName)
                        .uploadId(multipartUploadId)
                        .uploadPartNum(partNumber)
                        .uploadPartBody(new ByteArrayInputStream(partData))
                        .contentLength((long) bytesRead)
                        .build();

                UploadPartResponse partResponse = objectStorageClient.uploadPart(partRequest);

                parts.add(CommitMultipartUploadPartDetails.builder()
                        .partNum(partNumber)
                        .etag(partResponse.getETag())
                        .build());

                totalBytesUploaded += bytesRead;
                updateProgress(uploadId, totalBytesUploaded,
                        String.format("Uploading part %d...", partNumber));

                partNumber++;
            }

            // Step 3: Complete multipart upload
            if (log != null) {
                log.setPercentage(log.getProgressPercentage());
                uploadLogRepository.save(log);
            }

            CommitMultipartUploadRequest commitRequest = CommitMultipartUploadRequest.builder()
                    .namespaceName(config.getNamespace())
                    .bucketName(config.getBucketName())
                    .objectName(objectName)
                    .uploadId(multipartUploadId)
                    .commitMultipartUploadDetails(
                            CommitMultipartUploadDetails.builder()
                                    .partsToCommit(parts)
                                    .build()
                    )
                    .build();

            objectStorageClient.commitMultipartUpload(commitRequest);

            return String.format("https://objectstorage.%s.oraclecloud.com/n/%s/b/%s/o/%s",
                    config.getRegion(), config.getNamespace(), config.getBucketName(), objectName);

        } catch (Exception e) {
            // Abort multipart upload on failure
            try {
                AbortMultipartUploadRequest abortRequest = AbortMultipartUploadRequest.builder()
                        .namespaceName(config.getNamespace())
                        .bucketName(config.getBucketName())
                        .objectName(objectName)
                        .uploadId(multipartUploadId)
                        .build();
                objectStorageClient.abortMultipartUpload(abortRequest);
            } catch (Exception abortException) {
                OracleObjectStorageService.log.error("Failed to abort multipart upload", abortException);
            }
            throw e;
        }
    }

    public String generateUploadUrl(String objectName, Date expirationTime) {

        if (isLocalMode()) {
            return localFileUrl(objectName);
        }

        ensureObjectStorageConfigured();

        CreatePreauthenticatedRequestDetails parDetails = CreatePreauthenticatedRequestDetails.builder()
                .name("Upload-" + objectName)
                .objectName(objectName)
                .accessType(CreatePreauthenticatedRequestDetails.AccessType.ObjectWrite) // <-- WRITE access
                .timeExpires(expirationTime)
                .build();

        CreatePreauthenticatedRequestRequest parRequest = CreatePreauthenticatedRequestRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .createPreauthenticatedRequestDetails(parDetails)
                .build();

        PreauthenticatedRequest par = objectStorageClient
                .createPreauthenticatedRequest(parRequest)
                .getPreauthenticatedRequest();

        return String.format(
                "https://objectstorage.%s.oraclecloud.com%s",
                config.getRegion(),
                par.getAccessUri()
        );
    }

    private void updateProgress(UUID uploadId, long bytesUploaded, String currentStep) {
        try {
            UploadLog log = uploadLogRepository.findByUuid(uploadId).orElse(null);
            if (log != null) {
                log.setUploadedSize(bytesUploaded);
                log.setPercentage(log.getProgressPercentage());
                uploadLogRepository.save(log);
            }
        } catch (Exception e) {
            log.error("Error updating progress for upload {}: {}", uploadId, e.getMessage());
        }
    }

    private String generateFileName(UploadLog log) {
        return log.getFolder() + "/" + log.getUuid().toString() + "." + log.getFileExtension();
    }

    private String generateFileName(Report report) {
        String fileName = "V" + report.getVersion() + "_" + report.getId() + "." + report.getFileExtension();
        return report.getFolder() + "/" + fileName;
    }

    public InputStream downloadObject(UploadLog log) {
        if (isLocalMode()) {
            try {
                Path filePath = localPathForObject(generateFileName(log));
                return new FileInputStream(filePath.toFile());
            } catch (IOException ex) {
                throw new RuntimeException("Local file not found: " + log.getFileName(), ex);
            }
        }

        ensureObjectStorageConfigured();

        GetObjectRequest getRequest = GetObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(generateFileName(log))
                .build();

        GetObjectResponse response = objectStorageClient.getObject(getRequest);
        return response.getInputStream(); // stream ready to send
    }

    public InputStream downloadObject(Report report) {
        if (isLocalMode()) {
            try {
                Path filePath = localPathForObject(generateFileName(report));
                return new FileInputStream(filePath.toFile());
            } catch (IOException ex) {
                throw new RuntimeException("Local file not found: " + report.getFileName(), ex);
            }
        }

        ensureObjectStorageConfigured();

        GetObjectRequest getRequest = GetObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(generateFileName(report))
                .build();

        GetObjectResponse response = objectStorageClient.getObject(getRequest);
        return response.getInputStream(); // stream ready to send
    }

    public void deleteObject(UploadLog log) {
        if (isLocalMode()) {
            try {
                Files.deleteIfExists(localPathForObject(generateFileName(log)));
            } catch (IOException ex) {
                throw new RuntimeException("Failed deleting local file: " + log.getFileName(), ex);
            }
            return;
        }

        ensureObjectStorageConfigured();

        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(generateFileName(log))
                .build();

        objectStorageClient.deleteObject(deleteRequest);
    }

    public void deleteObject(Report report) {
        if (isLocalMode()) {
            try {
                Files.deleteIfExists(localPathForObject(generateFileName(report)));
            } catch (IOException ex) {
                throw new RuntimeException("Failed deleting local file: " + report.getFileName(), ex);
            }
            return;
        }

        ensureObjectStorageConfigured();

        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(generateFileName(report))
                .build();

        objectStorageClient.deleteObject(deleteRequest);
    }

    /*public void deleteObject(String folder, String route) {
        if (folder == null || route == null || folder.isBlank() || route.isBlank()) {
            throw new IllegalArgumentException("Folder and route must not be null or blank");
        }
        
        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .namespaceName(config.getNamespace())
                .bucketName(config.getBucketName())
                .objectName(objectPath)
                .build();

        objectStorageClient.deleteObject(deleteRequest);
    }*/


    private String getContentType(String filename) {
        if (filename == null) return "application/octet-stream";

        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "pdf":
                return "application/pdf";
            case "zip":
                return "application/zip";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default:
                return "application/octet-stream";
        }
    }
}
