package com.daka.rocher.service;


import com.daka.rocher.enums.UploadStatusEnum;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.Report;
import com.daka.rocher.repository.ReportRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService Tests")
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private ReportService reportService;

    private Report testReport;
    private Project testProject;
    private UUID testId;
    private final long testTimestamp = LocalDateTime.now()
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli();

    @BeforeEach
    void setUp() {
        testProject = new Project();
        testProject.setId(1L);

        testReport = new Report();
        testReport.setId(testId);
        testReport.setFileName("test-report.pdf");
        testReport.setFileSize(1024L);
        testReport.setStatus(UploadStatusEnum.COMPLETED);
        testReport.setProject(testProject);
        testReport.setCreatedAt(testTimestamp);
        testReport.setUpdatedAt(testTimestamp);
    }

    @Nested
    @DisplayName("createReport() Tests")
    class CreateReportTests {

        @Test
        @DisplayName("Should create new report with timestamps and default status")
        void shouldCreateNewReportWithTimestampsAndDefaultStatus() {
            // Given
            Report newReport = new Report();
            newReport.setId(UUID.randomUUID()); // This should be nullified
            newReport.setFileName("new-report.pdf");

            Report savedReport = new Report();
            savedReport.setId(UUID.randomUUID());
            savedReport.setFileName("new-report.pdf");
            savedReport.setStatus(UploadStatusEnum.IN_PROGRESS);

            when(reportRepository.save(any(Report.class))).thenReturn(savedReport);

            // When
            Report result = reportService.createReport(newReport);

            // Then
            ArgumentCaptor<Report> reportCaptor = ArgumentCaptor.forClass(Report.class);
            verify(reportRepository).save(reportCaptor.capture());

            Report capturedReport = reportCaptor.getValue();
            assertNull(capturedReport.getId()); // Should be nullified
            assertEquals(UploadStatusEnum.IN_PROGRESS, capturedReport.getStatus());
            assertNotNull(capturedReport.getCreatedAt());
            assertNotNull(capturedReport.getUpdatedAt());
            assertEquals(result, savedReport);
        }

        @Test
        @DisplayName("Should preserve existing status when creating report")
        void shouldPreserveExistingStatusWhenCreatingReport() {
            // Given
            Report newReport = new Report();
            newReport.setFileName("new-report.pdf");
            newReport.setStatus(UploadStatusEnum.COMPLETED);

            when(reportRepository.save(any(Report.class))).thenReturn(newReport);

            // When
            reportService.createReport(newReport);

            // Then
            ArgumentCaptor<Report> reportCaptor = ArgumentCaptor.forClass(Report.class);
            verify(reportRepository).save(reportCaptor.capture());

            Report capturedReport = reportCaptor.getValue();
            assertEquals(UploadStatusEnum.COMPLETED, capturedReport.getStatus());
        }

        @Test
        @DisplayName("Should set timestamps correctly when creating report")
        void shouldSetTimestampsCorrectlyWhenCreatingReport() {
            // Given
            Report newReport = new Report();
            newReport.setFileName("new-report.pdf");

            long beforeCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            when(reportRepository.save(any(Report.class))).thenReturn(newReport);

            // When
            reportService.createReport(newReport);

            // Then
            long afterCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            ArgumentCaptor<Report> reportCaptor = ArgumentCaptor.forClass(Report.class);
            verify(reportRepository).save(reportCaptor.capture());

            Report capturedReport = reportCaptor.getValue();
            assertTrue(capturedReport.getCreatedAt() >= beforeCall);
            assertTrue(capturedReport.getCreatedAt() <= afterCall);
            assertTrue(capturedReport.getUpdatedAt() >= beforeCall);
            assertTrue(capturedReport.getUpdatedAt() <= afterCall);
        }
    }

    @Nested
    @DisplayName("getReportById() Tests")
    class GetReportByIdTests {

        @Test
        @DisplayName("Should return report when found")
        void shouldReturnReportWhenFound() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));

            // When
            Report result = reportService.getReportById(testId);

            // Then
            assertEquals(testReport, result);
            verify(reportRepository).findById(testId);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when report not found")
        void shouldThrowEntityNotFoundExceptionWhenReportNotFound() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.empty());

            // When & Then
            EntityNotFoundException exception = assertThrows(
                    EntityNotFoundException.class,
                    () -> reportService.getReportById(testId)
            );

            assertEquals("Report not found with id: " + testId, exception.getMessage());
            verify(reportRepository).findById(testId);
        }
    }

    @Nested
    @DisplayName("getAllReports() Tests")
    class GetAllReportsTests {

        @Test
        @DisplayName("Should return all reports without pagination")
        void shouldReturnAllReportsWithoutPagination() {
            // Given
            List<Report> reports = Arrays.asList(testReport, new Report());
            when(reportRepository.findAll()).thenReturn(reports);

            // When
            List<Report> result = reportService.getAllReports();

            // Then
            assertEquals(reports, result);
            verify(reportRepository).findAll();
        }

        @Test
        @DisplayName("Should return paginated reports")
        void shouldReturnPaginatedReports() {
            // Given
            List<Report> reports = Arrays.asList(testReport, new Report());
            Page<Report> page = new PageImpl<>(reports);
            Pageable pageable = PageRequest.of(0, 10);
            when(reportRepository.findAll(pageable)).thenReturn(page);

            // When
            Page<Report> result = reportService.getAllReports(pageable);

            // Then
            assertEquals(page, result);
            verify(reportRepository).findAll(pageable);
        }
    }

    @Nested
    @DisplayName("getReportsByProject() Tests")
    class GetReportsByProjectTests {

        @Test
        @DisplayName("Should return reports filtered by project")
        void shouldReturnReportsFilteredByProject() {
            // Given
            List<Report> reports = Collections.singletonList(testReport);
            when(reportRepository.findByProject(testProject)).thenReturn(reports);

            // When
            List<Report> result = reportService.getReportsByProject(testProject);

            // Then
            assertEquals(reports, result);
            verify(reportRepository).findByProject(testProject);
        }
    }

    @Nested
    @DisplayName("getReportsByStatus() Tests")
    class GetReportsByStatusTests {

        @Test
        @DisplayName("Should return reports filtered by status")
        void shouldReturnReportsFilteredByStatus() {
            // Given
            List<Report> reports = Collections.singletonList(testReport);
            UploadStatusEnum status = UploadStatusEnum.COMPLETED;
            when(reportRepository.findByStatus(status)).thenReturn(reports);

            // When
            List<Report> result = reportService.getReportsByStatus(status);

            // Then
            assertEquals(reports, result);
            verify(reportRepository).findByStatus(status);
        }
    }

    @Nested
    @DisplayName("updateReport() Tests")
    class UpdateReportTests {

        @Test
        @DisplayName("Should update all report fields when provided")
        void shouldUpdateAllReportFieldsWhenProvided() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));

            Report updateDetails = new Report();
            updateDetails.setVersion(2L);
            updateDetails.setFileName("updated-report.pdf");
            updateDetails.setFolder("/updated/folder");
            updateDetails.setFileExtension("pdf");
            updateDetails.setFileMime("application/pdf");
            updateDetails.setFileSize(2048L);
            updateDetails.setUploadedSize(2048L);
            updateDetails.setStatus(UploadStatusEnum.FAILED);
            updateDetails.setRoute("/updated/route");

            Project newProject = new Project();
            newProject.setId(1L);
            updateDetails.setProject(newProject);

            when(reportRepository.save(any(Report.class))).thenReturn(testReport);

            // When
            Report result = reportService.updateReport(testId, updateDetails);

            // Then
            ArgumentCaptor<Report> reportCaptor = ArgumentCaptor.forClass(Report.class);
            verify(reportRepository).save(reportCaptor.capture());

            Report savedReport = reportCaptor.getValue();
            assertEquals(2L, savedReport.getVersion());
            assertEquals("updated-report.pdf", savedReport.getFileName());
            assertEquals("/updated/folder", savedReport.getFolder());
            assertEquals("pdf", savedReport.getFileExtension());
            assertEquals("application/pdf", savedReport.getFileMime());
            assertEquals(2048L, savedReport.getFileSize());
            assertEquals(2048L, savedReport.getUploadedSize());
            assertEquals(UploadStatusEnum.FAILED, savedReport.getStatus());
            assertEquals("/updated/route", savedReport.getRoute());
            assertEquals(newProject, savedReport.getProject());
            assertNotNull(savedReport.getUpdatedAt());
        }

        @Test
        @DisplayName("Should preserve existing values when update fields are null")
        void shouldPreserveExistingValuesWhenUpdateFieldsAreNull() {
            // Given
            testReport.setVersion(1L);
            testReport.setFileName("original.pdf");
            testReport.setFileSize(1024L);

            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));

            Report updateDetails = new Report();
            // All fields are null

            when(reportRepository.save(any(Report.class))).thenReturn(testReport);

            // When
            reportService.updateReport(testId, updateDetails);

            // Then
            ArgumentCaptor<Report> reportCaptor = ArgumentCaptor.forClass(Report.class);
            verify(reportRepository).save(reportCaptor.capture());

            Report savedReport = reportCaptor.getValue();
            assertEquals(1L, savedReport.getVersion());
            assertEquals("original.pdf", savedReport.getFileName());
            assertEquals(1024L, savedReport.getFileSize());
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when report not found for update")
        void shouldThrowEntityNotFoundExceptionWhenReportNotFoundForUpdate() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.empty());
            Report updateDetails = new Report();

            // When & Then
            EntityNotFoundException exception = assertThrows(
                    EntityNotFoundException.class,
                    () -> reportService.updateReport(testId, updateDetails)
            );

            assertEquals("Report not found with id: " + testId, exception.getMessage());
            verify(reportRepository, never()).save(any(Report.class));
        }

        @Test
        @DisplayName("Should update timestamp when updating report")
        void shouldUpdateTimestampWhenUpdatingReport() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));
            when(reportRepository.save(any(Report.class))).thenReturn(testReport);

            long beforeCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            // When
            reportService.updateReport(testId, new Report());

            // Then
            long afterCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            ArgumentCaptor<Report> reportCaptor = ArgumentCaptor.forClass(Report.class);
            verify(reportRepository).save(reportCaptor.capture());

            Report savedReport = reportCaptor.getValue();
            assertTrue(savedReport.getUpdatedAt() >= beforeCall);
            assertTrue(savedReport.getUpdatedAt() <= afterCall);
        }
    }

    @Nested
    @DisplayName("updateReportStatus() Tests")
    class UpdateReportStatusTests {

        @Test
        @DisplayName("Should update report status and timestamp")
        void shouldUpdateReportStatusAndTimestamp() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));
            when(reportRepository.save(testReport)).thenReturn(testReport);

            UploadStatusEnum newStatus = UploadStatusEnum.FAILED;
            long beforeCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            // When
            Report result = reportService.updateReportStatus(testId, newStatus);

            // Then
            long afterCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            assertEquals(newStatus, testReport.getStatus());
            assertTrue(testReport.getUpdatedAt() >= beforeCall);
            assertTrue(testReport.getUpdatedAt() <= afterCall);
            assertEquals(testReport, result);
            verify(reportRepository).save(testReport);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when report not found for status update")
        void shouldThrowEntityNotFoundExceptionWhenReportNotFoundForStatusUpdate() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.empty());

            // When & Then
            EntityNotFoundException exception = assertThrows(
                    EntityNotFoundException.class,
                    () -> reportService.updateReportStatus(testId, UploadStatusEnum.FAILED)
            );

            assertEquals("Report not found with id: " + testId, exception.getMessage());
            verify(reportRepository, never()).save(any(Report.class));
        }
    }

    @Nested
    @DisplayName("updateUploadedSize() Tests")
    class UpdateUploadedSizeTests {

        @Test
        @DisplayName("Should update uploaded size and timestamp")
        void shouldUpdateUploadedSizeAndTimestamp() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));
            when(reportRepository.save(testReport)).thenReturn(testReport);

            Long newUploadedSize = 2048L;
            long beforeCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            // When
            Report result = reportService.updateUploadedSize(testId, newUploadedSize);

            // Then
            long afterCall = LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

            assertEquals(newUploadedSize, testReport.getUploadedSize());
            assertTrue(testReport.getUpdatedAt() >= beforeCall);
            assertTrue(testReport.getUpdatedAt() <= afterCall);
            assertEquals(testReport, result);
            verify(reportRepository).save(testReport);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when report not found for uploaded size update")
        void shouldThrowEntityNotFoundExceptionWhenReportNotFoundForUploadedSizeUpdate() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.empty());

            // When & Then
            EntityNotFoundException exception = assertThrows(
                    EntityNotFoundException.class,
                    () -> reportService.updateUploadedSize(testId, 2048L)
            );

            assertEquals("Report not found with id: " + testId, exception.getMessage());
            verify(reportRepository, never()).save(any(Report.class));
        }
    }

    @Nested
    @DisplayName("deleteReport() Tests")
    class DeleteReportTests {

        @Test
        @DisplayName("Should delete report when found")
        void shouldDeleteReportWhenFound() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));

            // When
            reportService.deleteReport(testId);

            // Then
            verify(reportRepository).delete(testReport);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when report not found for deletion")
        void shouldThrowEntityNotFoundExceptionWhenReportNotFoundForDeletion() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.empty());

            // When & Then
            EntityNotFoundException exception = assertThrows(
                    EntityNotFoundException.class,
                    () -> reportService.deleteReport(testId)
            );

            assertEquals("Report not found with id: " + testId, exception.getMessage());
            verify(reportRepository, never()).delete(any(Report.class));
        }
    }

    @Nested
    @DisplayName("existsById() Tests")
    class ExistsByIdTests {

        @Test
        @DisplayName("Should return true when report exists")
        void shouldReturnTrueWhenReportExists() {
            // Given
            when(reportRepository.existsById(testId)).thenReturn(true);

            // When
            boolean result = reportService.existsById(testId);

            // Then
            assertTrue(result);
            verify(reportRepository).existsById(testId);
        }

        @Test
        @DisplayName("Should return false when report does not exist")
        void shouldReturnFalseWhenReportDoesNotExist() {
            // Given
            when(reportRepository.existsById(testId)).thenReturn(false);

            // When
            boolean result = reportService.existsById(testId);

            // Then
            assertFalse(result);
            verify(reportRepository).existsById(testId);
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should handle null values gracefully in update operations")
        void shouldHandleNullValuesGracefullyInUpdateOperations() {
            // Given
            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));
            when(reportRepository.save(any(Report.class))).thenReturn(testReport);

            // When & Then - Should not throw any exceptions
            assertDoesNotThrow(() -> {
                reportService.updateReportStatus(testId, null);
                reportService.updateUploadedSize(testId, null);
            });
        }

        @Test
        @DisplayName("Should maintain data integrity during multiple updates")
        void shouldMaintainDataIntegrityDuringMultipleUpdates() {
            // Given
            testReport.setFileName("original.pdf");
            testReport.setFileSize(1024L);
            testReport.setStatus(UploadStatusEnum.IN_PROGRESS);

            when(reportRepository.findById(testId)).thenReturn(Optional.of(testReport));
            when(reportRepository.save(any(Report.class))).thenReturn(testReport);

            // When
            reportService.updateReportStatus(testId, UploadStatusEnum.COMPLETED);
            reportService.updateUploadedSize(testId, 1024L);

            // Then
            verify(reportRepository, times(2)).findById(testId);
            verify(reportRepository, times(2)).save(testReport);
            assertEquals(UploadStatusEnum.COMPLETED, testReport.getStatus());
            assertEquals(1024L, testReport.getUploadedSize());
        }
    }
}
