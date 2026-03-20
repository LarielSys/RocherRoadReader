package com.daka.rocher.service;

import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.mappers.WkReportMapper;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.WkReport;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.WkReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WkReportService Tests")
class WkReportServiceTest {

    @Mock
    private WkReportRepository wkReportRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private WkReportMapper wkReportMapper;

    @InjectMocks
    private WkReportService wkReportService;

    private Project testProject;
    private WkReport testWkReport1;
    private WkReport testWkReport2;
    private WkReport existingWkReport;
    private WkReportDTO testWkReportDTO1;
    private WkReportDTO testWkReportDTO2;
    private final Long projectId = 1L;
    private final UUID wkReportId = UUID.randomUUID();
    private final Integer kilometer1 = 10;
    private final Integer kilometer2 = 200;

    @BeforeEach
    void setUp() {
        // Setup test project
        testProject = new Project();
        testProject.setId(projectId);

        // Setup test WkReport entities
        testWkReport1 = new WkReport();
        testWkReport1.setId(null); // New report
        testWkReport1.setKilometer(kilometer1);
        testWkReport1.setProject(testProject);

        testWkReport2 = new WkReport();
        testWkReport2.setId(null); // New report
        testWkReport2.setKilometer(kilometer2);
        testWkReport2.setProject(testProject);

        existingWkReport = new WkReport();
        existingWkReport.setId(wkReportId);
        existingWkReport.setKilometer(kilometer1);
        existingWkReport.setProject(testProject);

        // Setup test DTOs
        testWkReportDTO1 = new WkReportDTO();
        testWkReportDTO1.setKilometer(kilometer1);

        testWkReportDTO2 = new WkReportDTO();
        testWkReportDTO2.setKilometer(kilometer2);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create instance with required dependencies")
        void shouldCreateInstanceWithRequiredDependencies() {
            // When
            WkReportService service = new WkReportService(wkReportRepository, projectRepository, wkReportMapper);

            // Then
            assertNotNull(service);
        }
    }

    @Nested
    @DisplayName("updateOrCreate() Tests")
    class UpdateOrCreateTests {

        @Test
        @DisplayName("Should create new reports when no existing reports found")
        void shouldCreateNewReportsWhenNoExistingReportsFound() {
            // Given
            List<WkReportDTO> dtoList = Arrays.asList(testWkReportDTO1, testWkReportDTO2);
            List<WkReport> entityList = Arrays.asList(testWkReport1, testWkReport2);
            List<WkReport> savedReports = Arrays.asList(testWkReport1, testWkReport2);

            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(dtoList)).thenReturn(entityList);
            when(wkReportRepository.findByProjectIdAndKilometer(projectId, kilometer1)).thenReturn(Optional.empty());
            when(wkReportRepository.findByProjectIdAndKilometer(projectId, kilometer2)).thenReturn(Optional.empty());
            when(wkReportRepository.saveAll(entityList)).thenReturn(savedReports);

            // When
            List<WkReport> result = wkReportService.updateOrCreate(projectId, dtoList);

            // Then
            assertEquals(2, result.size());
            assertEquals(savedReports, result);

            // Verify that project was set on all reports
            verify(projectRepository).getReferenceById(projectId);
            verify(wkReportMapper).toEntityList(dtoList);
            verify(wkReportRepository).findByProjectIdAndKilometer(projectId, kilometer1);
            verify(wkReportRepository).findByProjectIdAndKilometer(projectId, kilometer2);
            verify(wkReportRepository).saveAll(entityList);

            // Verify project was set on entities
            entityList.forEach(report -> assertEquals(testProject, report.getProject()));
        }

        @Test
        @DisplayName("Should update existing reports when found by kilometer")
        void shouldUpdateExistingReportsWhenFoundByKilometer() {
            // Given
            List<WkReportDTO> dtoList = Arrays.asList(testWkReportDTO1);
            List<WkReport> entityList = Arrays.asList(testWkReport1);

            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(dtoList)).thenReturn(entityList);
            when(wkReportRepository.findByProjectIdAndKilometer(projectId, kilometer1))
                    .thenReturn(Optional.of(existingWkReport));
            when(wkReportRepository.saveAll(any(List.class))).thenReturn(entityList);

            // When
            List<WkReport> result = wkReportService.updateOrCreate(projectId, dtoList);

            // Then
            assertEquals(1, result.size());

            // Verify that the existing report's ID was set on the new entity
            ArgumentCaptor<List<WkReport>> captor = ArgumentCaptor.forClass(List.class);
            verify(wkReportRepository).saveAll(captor.capture());

            List<WkReport> savedReports = captor.getValue();
            assertEquals(wkReportId, savedReports.get(0).getId()); // Should have existing ID
            assertEquals(testProject, savedReports.get(0).getProject());
        }

        @Test
        @DisplayName("Should handle mix of new and existing reports")
        void shouldHandleMixOfNewAndExistingReports() {
            // Given
            List<WkReportDTO> dtoList = Arrays.asList(testWkReportDTO1, testWkReportDTO2);
            List<WkReport> entityList = Arrays.asList(testWkReport1, testWkReport2);

            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(dtoList)).thenReturn(entityList);
            when(wkReportRepository.findByProjectIdAndKilometer(projectId, kilometer1))
                    .thenReturn(Optional.of(existingWkReport)); // Existing
            when(wkReportRepository.findByProjectIdAndKilometer(projectId, kilometer2))
                    .thenReturn(Optional.empty()); // New
            when(wkReportRepository.saveAll(any(List.class))).thenReturn(entityList);

            // When
            List<WkReport> result = wkReportService.updateOrCreate(projectId, dtoList);

            // Then
            assertEquals(2, result.size());

            ArgumentCaptor<List<WkReport>> captor = ArgumentCaptor.forClass(List.class);
            verify(wkReportRepository).saveAll(captor.capture());

            List<WkReport> savedReports = captor.getValue();

            // First report should have existing ID (update)
            assertEquals(wkReportId, savedReports.get(0).getId());
            // Second report should have null ID (create)
            assertNull(savedReports.get(1).getId());
        }

        @Test
        @DisplayName("Should handle reports with null kilometers")
        void shouldHandleReportsWithNullKilometers() {
            // Given
            WkReport reportWithNullKm = new WkReport();
            reportWithNullKm.setKilometer(null);
            reportWithNullKm.setProject(testProject);

            WkReportDTO dtoWithNullKm = new WkReportDTO();
            dtoWithNullKm.setKilometer(null);

            List<WkReportDTO> dtoList = Arrays.asList(dtoWithNullKm);
            List<WkReport> entityList = Arrays.asList(reportWithNullKm);

            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(dtoList)).thenReturn(entityList);
            when(wkReportRepository.saveAll(entityList)).thenReturn(entityList);

            // When
            List<WkReport> result = wkReportService.updateOrCreate(projectId, dtoList);

            // Then
            assertEquals(1, result.size());
            assertNull(result.get(0).getKilometer());

            // Verify that no lookup was performed for null kilometer
            verify(wkReportRepository, never()).findByProjectIdAndKilometer(anyLong(), any());
            verify(wkReportRepository).saveAll(entityList);
        }

        @Test
        @DisplayName("Should handle empty DTO list")
        void shouldHandleEmptyDTOList() {
            // Given
            List<WkReportDTO> emptyDtoList = Collections.emptyList();
            List<WkReport> emptyEntityList = Collections.emptyList();

            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(emptyDtoList)).thenReturn(emptyEntityList);
            when(wkReportRepository.saveAll(emptyEntityList)).thenReturn(emptyEntityList);

            // When
            List<WkReport> result = wkReportService.updateOrCreate(projectId, emptyDtoList);

            // Then
            assertTrue(result.isEmpty());
            verify(wkReportRepository).saveAll(emptyEntityList);
            verify(wkReportRepository, never()).findByProjectIdAndKilometer(anyLong(), any());
        }

        @Test
        @DisplayName("Should propagate repository exceptions")
        void shouldPropagateRepositoryExceptions() {
            // Given
            List<WkReportDTO> dtoList = Arrays.asList(testWkReportDTO1);
            RuntimeException repositoryException = new RuntimeException("Database error");

            when(projectRepository.getReferenceById(projectId)).thenThrow(repositoryException);

            // When & Then
            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> wkReportService.updateOrCreate(projectId, dtoList)
            );

            assertEquals("Database error", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("findByProjectId() Tests")
    class FindByProjectIdTests {

        @Test
        @DisplayName("Should return DTOs for given project ID")
        void shouldReturnDTOsForGivenProjectId() {
            // Given
            List<WkReportDTO> expectedDtos = Arrays.asList(testWkReportDTO1, testWkReportDTO2);
            when(wkReportRepository.findByProjectId(projectId)).thenReturn(expectedDtos);

            // When
            List<WkReportDTO> result = wkReportService.findByProjectId(projectId);

            // Then
            assertEquals(expectedDtos, result);
            assertEquals(2, result.size());
            verify(wkReportRepository).findByProjectId(projectId);
        }

        @Test
        @DisplayName("Should return empty list when no reports found")
        void shouldReturnEmptyListWhenNoReportsFound() {
            // Given
            List<WkReportDTO> emptyList = Collections.emptyList();
            when(wkReportRepository.findByProjectId(projectId)).thenReturn(emptyList);

            // When
            List<WkReportDTO> result = wkReportService.findByProjectId(projectId);

            // Then
            assertTrue(result.isEmpty());
            verify(wkReportRepository).findByProjectId(projectId);
        }

        @Test
        @DisplayName("Should handle null project ID gracefully")
        void shouldHandleNullProjectIdGracefully() {
            // Given
            when(wkReportRepository.findByProjectId(null)).thenReturn(Collections.emptyList());

            // When
            List<WkReportDTO> result = wkReportService.findByProjectId(null);

            // Then
            assertTrue(result.isEmpty());
            verify(wkReportRepository).findByProjectId(null);
        }
    }

    @Nested
    @DisplayName("deleteAllByProjectId() Tests")
    class DeleteAllByProjectIdTests {

        @Test
        @DisplayName("Should delete all reports for existing project")
        void shouldDeleteAllReportsForExistingProject() {
            // Given
            List<WkReport> reportsToDelete = new ArrayList<>(Arrays.asList(testWkReport1, testWkReport2));
            testProject.setWkReports(reportsToDelete);

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));

            // When
            wkReportService.deleteAllByProjectId(projectId);

            // Then
            verify(projectRepository).findById(projectId);
            verify(wkReportRepository).deleteAll(reportsToDelete);
            assertTrue(testProject.getWkReports().isEmpty()); // Should be cleared
        }

        @Test
        @DisplayName("Should handle project with empty reports list")
        void shouldHandleProjectWithEmptyReportsList() {
            // Given
            testProject.setWkReports(new ArrayList<>());
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));

            // When
            wkReportService.deleteAllByProjectId(projectId);

            // Then
            verify(projectRepository).findById(projectId);
            verify(wkReportRepository).deleteAll(new ArrayList<>());
            assertTrue(testProject.getWkReports().isEmpty());
        }

        @Test
        @DisplayName("Should handle project with null reports list")
        void shouldHandleProjectWithNullReportsList() {
            // Given
            testProject.setWkReports(null);
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));

            // When & Then
            assertThrows(
                    NullPointerException.class,
                    () -> wkReportService.deleteAllByProjectId(projectId)
            );

            verify(projectRepository).findById(projectId);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when project not found")
        void shouldThrowIllegalArgumentExceptionWhenProjectNotFound() {
            // Given
            when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> wkReportService.deleteAllByProjectId(projectId)
            );

            assertEquals("Proyecto no encontrado con ID: " + projectId, exception.getMessage());
            verify(projectRepository).findById(projectId);
            verify(wkReportRepository, never()).deleteAll(any());
        }

        @Test
        @DisplayName("Should handle repository exceptions during deletion")
        void shouldHandleRepositoryExceptionsDuringDeletion() {
            // Given
            List<WkReport> reportsToDelete = new ArrayList<>(Arrays.asList(testWkReport1));
            testProject.setWkReports(reportsToDelete);

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            doThrow(new RuntimeException("Delete failed")).when(wkReportRepository).deleteAll(reportsToDelete);

            // When & Then
            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> wkReportService.deleteAllByProjectId(projectId)
            );

            assertEquals("Delete failed", exception.getMessage());
            verify(wkReportRepository).deleteAll(reportsToDelete);
        }

        @Test
        @DisplayName("Should clear project reports list even if deletion fails")
        void shouldClearProjectReportsListEvenIfDeletionFails() {
            // Given
            List<WkReport> reportsToDelete = new ArrayList<>(Arrays.asList(testWkReport1));
            testProject.setWkReports(reportsToDelete);

            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
            doThrow(new RuntimeException("Delete failed")).when(wkReportRepository).deleteAll(reportsToDelete);

            // When & Then
            assertThrows(RuntimeException.class, () -> wkReportService.deleteAllByProjectId(projectId));

            // The list should still be cleared due to the order of operations
            assertFalse(testProject.getWkReports().isEmpty());
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should perform complete CRUD cycle")
        void shouldPerformCompleteCrudCycle() {
            // Given
            List<WkReportDTO> dtoList = Arrays.asList(testWkReportDTO1);
            List<WkReport> entityList = Arrays.asList(testWkReport1);
            List<WkReportDTO> resultDtos = Arrays.asList(testWkReportDTO1);

            // Setup mocks for create/update
            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(dtoList)).thenReturn(entityList);
            when(wkReportRepository.findByProjectIdAndKilometer(projectId, kilometer1)).thenReturn(Optional.empty());
            when(wkReportRepository.saveAll(entityList)).thenReturn(entityList);

            // Setup mocks for find
            when(wkReportRepository.findByProjectId(projectId)).thenReturn(resultDtos);

            // Setup mocks for delete
            testProject.setWkReports(new ArrayList<>(entityList));
            when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));

            // When - Create/Update
            List<WkReport> createdReports = wkReportService.updateOrCreate(projectId, dtoList);

            // When - Find
            List<WkReportDTO> foundReports = wkReportService.findByProjectId(projectId);

            // When - Delete
            wkReportService.deleteAllByProjectId(projectId);

            // Then
            assertEquals(1, createdReports.size());
            assertEquals(1, foundReports.size());
            assertTrue(testProject.getWkReports().isEmpty());

            // Verify all operations were called
            verify(wkReportRepository).saveAll(entityList);
            verify(wkReportRepository).findByProjectId(projectId);
            verify(wkReportRepository).deleteAll(any());
        }

        @Test
        @DisplayName("Should handle large batch operations")
        void shouldHandleLargeBatchOperations() {
            // Given - Create large list of DTOs
            List<WkReportDTO> largeDtoList = new ArrayList<>(Collections.nCopies(100, testWkReportDTO1));
            List<WkReport> largeEntityList = new ArrayList<>(Collections.nCopies(100, testWkReport1));

            when(projectRepository.getReferenceById(projectId)).thenReturn(testProject);
            when(wkReportMapper.toEntityList(largeDtoList)).thenReturn(largeEntityList);
            when(wkReportRepository.findByProjectIdAndKilometer(anyLong(), any())).thenReturn(Optional.empty());
            when(wkReportRepository.saveAll(largeEntityList)).thenReturn(largeEntityList);

            // When
            List<WkReport> result = wkReportService.updateOrCreate(projectId, largeDtoList);

            // Then
            assertEquals(100, result.size());
            verify(wkReportRepository).saveAll(largeEntityList);
            // Should check for existing reports 100 times
            verify(wkReportRepository, times(100)).findByProjectIdAndKilometer(anyLong(), any());
        }
    }
}