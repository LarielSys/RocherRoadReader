package com.daka.rocher.controller;

import com.daka.rocher.dto.*;
import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.exception.CoordinatesFileNotFound;
import com.daka.rocher.exception.EntityNotFoundException;
import com.daka.rocher.mappers.ReportMapper;
import com.daka.rocher.mappers.UploadLogMapper;
import com.daka.rocher.mappers.WkReportMapper;
import com.daka.rocher.models.*;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.ReportRepository;
import com.daka.rocher.repository.WkReportRepository;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import com.daka.rocher.service.OracleObjectStorageService;
import com.daka.rocher.service.ProjectService;
import com.daka.rocher.service.ReportService;
import com.daka.rocher.service.WkReportService;
import com.daka.rocher.utils.DataLookup;
import com.daka.rocher.utils.ReportGeneratorService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@RestController
@Slf4j
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ReportGeneratorService reportGeneratorService;
    private final OracleObjectStorageService storageService;
    private final WkReportService wkReportService;
    private final WkReportMapper wkReportMapper;
    private final UploadLogMapper uploadLogMapper;
    private final ReportRepository reportRepository;
    private final ProjectRepository projectRepository;
    private final ApiResponseBuilder apiResponseBuilder;
    private final UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ReportMapper reportMapper;


    public ProjectController(ProjectService projectService, ReportGeneratorService reportGeneratorService,
                             OracleObjectStorageService storageService, UploadLogMapper uploadLogMapper,
                             WkReportMapper wkReportMapper, WkReportRepository wkReportRepository,
                             ReportRepository reportRepository, ReportMapper reportMapper, ReportService reportService, ProjectRepository projectRepository,
                             WkReportService wkReportService, WkReportMapper wkReportMapper1, ApiResponseBuilder apiResponseBuilder, UserRepository userRepository) {
        this.projectService = projectService;
        this.reportGeneratorService = reportGeneratorService;
        this.storageService = storageService;
        this.uploadLogMapper = uploadLogMapper;
        this.reportRepository = reportRepository;
        this.reportMapper = reportMapper;
        this.projectRepository = projectRepository;
        this.wkReportService = wkReportService;
        this.wkReportMapper = wkReportMapper;
        this.apiResponseBuilder = apiResponseBuilder;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Page<ProjectDTO>> getAllProjects(
            @RequestParam(name = "clientId", required = false) Long clientId,
            @RequestParam(name = "work", required = false) String work,
            @RequestParam(name = "section", required = false) String section,
            @RequestParam(name = "highwayRoad", required = false) String highwayRoad,
            @RequestParam(name = "inspectionType", required = false) String inspectionType,
            @RequestParam(name = "direction", required = false) String direction,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<ProjectDTO> projects = projectService.findAll(clientId, work, section,
                highwayRoad, inspectionType, direction, pageable);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDTO> getProjectById(@PathVariable(name = "id") Long id) {
        ProjectDTO project = projectService.findById(id);
        return ResponseEntity.ok(project);
    }

    @PostMapping
    public ResponseEntity<ProjectDTO> createProject(
            @Valid @RequestBody ProjectDTO projectDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getName() != null) {
            Optional<User> optional = userRepository.findByEmail(authentication.getName());
            optional.ifPresent(user -> {
                projectDTO.setCreatedBy(user.getUsername());
                projectDTO.setUpdatedBy(user.getUsername());
            });
        }


        ProjectDTO createdProject = projectService.create(projectDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdProject.getId())
                .toUri();
        return ResponseEntity.created(location).body(createdProject);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectDTO> updateProject(
            @PathVariable(name = "id") Long id,
            @Valid @RequestBody ProjectDTO projectDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getName() != null) {
            Optional<User> optional = userRepository.findByEmail(authentication.getName());
            optional.ifPresent(user -> {
                projectDTO.setUpdatedBy(user.getUsername());
            });
        }
        ProjectDTO updatedProject = projectService.update(id, projectDTO);
        return ResponseEntity.ok(updatedProject);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable(name = "id") Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<Page<ProjectDTO>> getProjectsByClient(
            @PathVariable(name = "clientId") Long clientId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ProjectDTO> projects = projectService.findByClientId(clientId, pageable);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/report/download/{id}")
    public ResponseEntity<?> downloadReport(@PathVariable(name = "id") String id) {
        Optional<Report> report = reportRepository.findById(UUID.fromString(id));

        if (report.isPresent()) {
            InputStream stream = storageService.downloadObject(report.get());
            InputStreamResource resource = new InputStreamResource(stream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + report.get().getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(report.get().getFileMime()))
                    .body(resource);
        } else {
            return ResponseEntity.noContent().build();
        }
    }

    @PostMapping("/report/{id}")
    public ResponseEntity<ReportDTO> generateReport(@PathVariable(name = "id") Long id) {
        try {
            ProjectDTO dto = projectService.findById(id);
            boolean hasTextFile = false;
            List<String> fileContent = new ArrayList<>();
            List<byte[]> images = new ArrayList<>();

            if (!dto.getFiles().isEmpty()) {
                List<UploadLogDTO> zipFiles = dto.getFiles().stream()
                        .filter(file -> file.getFileExtension() != null && "zip".equalsIgnoreCase(file.getFileExtension()))
                        .filter(file -> UploadStatusEnum.COMPLETED.equals(file.getStatus()))
                        .sorted(Comparator.comparingLong((UploadLogDTO file) -> {
                            if (file.getUpdatedAt() != null) {
                                return file.getUpdatedAt();
                            }
                            if (file.getCreatedAt() != null) {
                                return file.getCreatedAt();
                            }
                            return 0L;
                        }).reversed())
                        .toList();

                for (UploadLogDTO uploadLogDTO : zipFiles) {
                    String extension = uploadLogDTO.getFileExtension().toLowerCase();
                    log.info("Processing file with extension: {}", extension);

                    if (extension.equals("zip")) {
                        try (InputStream stream = storageService.downloadObject(uploadLogMapper.toEntity(uploadLogDTO));
                             ZipInputStream zipStream = new ZipInputStream(stream)) {

                            ZipEntry entry;
                            while ((entry = zipStream.getNextEntry()) != null) {
                                String entryName = entry.getName().toLowerCase();
                                log.info("Processing zip entry: {}", entryName);

                                if (entryName.endsWith(".txt")) {
                                    hasTextFile = true;
                                    // Read text content into byte array first, then convert to string
                                    ByteArrayOutputStream textBuffer = new ByteArrayOutputStream();
                                    byte[] buffer = new byte[1024];
                                    int len;
                                    while ((len = zipStream.read(buffer)) > -1) {
                                        textBuffer.write(buffer, 0, len);
                                    }

                                    // Convert bytes to string and split into lines
                                    String textContent = textBuffer.toString(StandardCharsets.UTF_8);
                                    String[] lines = textContent.split("\\r?\\n");
                                    for (String line : lines) {
                                        if (!line.trim().isEmpty()) { // Skip empty lines
                                            fileContent.add(line.trim());
                                        }
                                    }
                                    textBuffer.close();

                                } else if (entryName.matches(".*\\.(jpg|jpeg|png|gif)$")) {
                                    // Read image data
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    byte[] buffer = new byte[1024];
                                    int len;
                                    while ((len = zipStream.read(buffer)) > -1) {
                                        baos.write(buffer, 0, len);
                                    }
                                    images.add(baos.toByteArray());
                                    baos.close(); // Close the ByteArrayOutputStream
                                }

                                zipStream.closeEntry(); // Explicitly close the entry
                            }
                        }
                        if (hasTextFile) break;
                    }
                }
            }

            if (hasTextFile && !fileContent.isEmpty()) { // Check if fileContent is not empty
                List<WkReportDTO> newData = DataLookup.getAll(id, fileContent);
                List<WkReport> reports = wkReportService.updateOrCreate(id, newData);
                dto.setWkReports(wkReportMapper.toDTOList(reports));

                ByteArrayOutputStream reportStream = reportGeneratorService.generateReport(dto, images);
                byte[] fileBytes = reportStream.toByteArray();
                long fileSize = fileBytes.length;

                String snapshotJson = objectMapper.writeValueAsString(dto.toSnapshotView());

                Project projectEntity = projectService.getEntityById(id);

                List<Report> previousReports = projectEntity.getReports();
                // Always create a new report version, even when snapshot content is unchanged.

                // 1. Guardamos el Report sin route para obtener su UUID
                Report report = Report.builder()
                        .version((long) (previousReports.size() + 1))
                        .folder("reportes")
                        .fileExtension("xlsx")
                        .fileMime("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                        .fileSize(fileSize)
                        .uploadedSize(0L)
                        .status(UploadStatusEnum.INITIATED)
                        .projectSnapshotJson(snapshotJson)
                        .project(projectEntity)
                        .build();

                Report savedReport = reportRepository.save(report);

                // 2. Usamos el UUID como nombre de archivo
                String fileName = "V" + ((long) (previousReports.size() + 1)) + "_" + savedReport.getId().toString() + ".xlsx";
                String objectPath = savedReport.getFolder() + "/" + fileName;

                // 3. Subimos al bucket
                String fileUrl = storageService.uploadDirectlySimple(
                        objectPath,
                        new ByteArrayInputStream(fileBytes),
                        savedReport.getFileMime(),
                        fileSize
                );

                // 4. Actualizamos el Report con los datos finales
                savedReport.setFileName(fileName);
                savedReport.setRoute(fileUrl);
                savedReport.setUploadedSize(fileSize);
                savedReport.setStatus(UploadStatusEnum.COMPLETED);

                reportRepository.save(savedReport);

                return ResponseEntity.ok(reportMapper.toDTO(savedReport));
            } else {
                throw new CoordinatesFileNotFound("The zip file doesn't contain any .txt file with valid content");
            }
        } catch (IOException e) {
            throw new CoordinatesFileNotFound("Error procesando el archivo ZIP.");
        }
    }


    @DeleteMapping("/{projectId}/reports/{reportId}")
    public ResponseEntity<?> deleteOrCancelUploadReport(
            @PathVariable(name = "projectId") Long projectId,
            @PathVariable(name = "reportId") String reportId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));

        Report report = reportRepository.findById(UUID.fromString(reportId))
                .orElseThrow(() -> new EntityNotFoundException("Report not found"));

        // 1. Eliminar archivo del bucket
        storageService.deleteObject(report);

        // 2. Eliminar WkReports del proyecto
        wkReportService.deleteAllByProjectId(projectId);
        project.getWkReports().clear();

        // 3. Eliminar Report
        project.getReports().remove(report);
        reportRepository.delete(report);

        // 4. Respuesta
        return ResponseEntity.ok(Map.of(
                "message", apiResponseBuilder.getMessage("message.file-deleted"),
                "id", report.getId().toString()
        ));
    }
}