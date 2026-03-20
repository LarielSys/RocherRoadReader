package com.daka.rocher.service;

import com.daka.rocher.dto.ProjectDTO;
import com.daka.rocher.exception.EntityNotFoundException;
import com.daka.rocher.mappers.ProjectMapper;
import com.daka.rocher.mappers.UploadLogMapper;
import com.daka.rocher.mappers.WkReportMapper;
import com.daka.rocher.models.Client;
import com.daka.rocher.models.Project;
import com.daka.rocher.models.UploadLog;
import com.daka.rocher.repository.ClientRepository;
import com.daka.rocher.repository.ProjectRepository;
import com.daka.rocher.repository.ReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ProjectMapper projectMapper;

    @Mock
    private UploadLogMapper uploadLogMapper;

    @Mock
    private WkReportMapper wkReportMapper;

    @Mock
    private ClientService clientService;

    @Mock
    private OracleObjectStorageService storageService;

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private ProjectService projectService;

    private Project project;
    private ProjectDTO projectDTO;
    private Client client;
    private Pageable pageable;
    private UploadLog projectFile;

    @BeforeEach
    void setUp() {
        // Initialize test data
        client = new Client();
        client.setId(1L);
        client.setName("Test Client");

        project = new Project();
        project.setId(1L);
        project.setClient(client);
        project.setWork("Test Work");
        project.setSection("Test Section");
        project.setHighwayRoad("Test Highway");
        project.setInspectionType("Test Inspection");
        project.setDirection("North");

        projectFile = new UploadLog();
        projectFile.setId(1L);
        projectFile.setUuid(UUID.randomUUID());
        projectFile.setFileName("test-file.pdf");
        project.setFiles(List.of(projectFile));

        projectDTO = new ProjectDTO();
        projectDTO.setId(1L);
        projectDTO.setClientId(1L);
        projectDTO.setWork("Test Work");
        projectDTO.setSection("Test Section");
        projectDTO.setHighwayRoad("Test Highway");
        projectDTO.setInspectionType("Test Inspection");
        projectDTO.setDirection("North");

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void findAll_WithFilters_ShouldReturnPagedResults() {
        // Given
        List<Project> projects = Collections.singletonList(project);
        Page<Project> projectPage = new PageImpl<>(projects, pageable, 1);

        when(projectRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(projectPage);
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        Page<ProjectDTO> result = projectService.findAll(1L, "Test Work",
                "Test Section", "Test Highway", "Test Inspection", "North", pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(projectDTO, result.getContent().get(0));

        verify(projectRepository).findAll(any(Specification.class), eq(pageable));
        verify(projectMapper).toDTO(project);
    }

    @Test
    void findAll_WithNullFilters_ShouldReturnPagedResults() {
        // Given
        List<Project> projects = Arrays.asList(project);
        Page<Project> projectPage = new PageImpl<>(projects, pageable, 1);

        when(projectRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(projectPage);
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        Page<ProjectDTO> result = projectService.findAll(null, null, null, null, null, null, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(projectRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void findById_ExistingId_ShouldReturnProjectDTO() {
        // Given
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        ProjectDTO result = projectService.findById(1L);

        // Then
        assertNotNull(result);
        assertEquals(projectDTO, result);
        verify(projectRepository).findById(1L);
        verify(projectMapper).toDTO(project);
    }

    @Test
    void findById_NonExistingId_ShouldThrowEntityNotFoundException() {
        // Given
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.findById(999L));

        assertEquals("Project not found with id: 999", exception.getMessage());
        verify(projectRepository).findById(999L);
        verify(projectMapper, never()).toDTO(any());
    }

    @Test
    void getEntityById_ExistingId_ShouldReturnProject() {
        // Given
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        // When
        Project result = projectService.getEntityById(1L);

        // Then
        assertNotNull(result);
        assertEquals(project, result);
        verify(projectRepository).findById(1L);
    }

    @Test
    void getEntityById_NonExistingId_ShouldThrowEntityNotFoundException() {
        // Given
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.getEntityById(999L));

        assertEquals("Project not found with id: 999", exception.getMessage());
        verify(projectRepository).findById(999L);
    }

    @Test
    void create_ValidProjectDTO_ShouldReturnCreatedProjectDTO() {
        // Given
        when(clientService.findById(1L)).thenReturn(new com.daka.rocher.dto.ClientDTO());
        when(projectMapper.toEntity(projectDTO)).thenReturn(project);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        ProjectDTO result = projectService.create(projectDTO);

        // Then
        assertNotNull(result);
        assertEquals(projectDTO, result);
        verify(clientService).findById(1L);
        verify(projectMapper).toEntity(projectDTO);
        verify(clientRepository).findById(1L);
        verify(projectRepository).save(project);
        verify(projectMapper).toDTO(project);
    }

    @Test
    void create_ProjectDTOWithNullClientId_ShouldCreateProject() {
        // Given
        projectDTO.setClientId(null);
        when(projectMapper.toEntity(projectDTO)).thenReturn(project);
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        ProjectDTO result = projectService.create(projectDTO);

        // Then
        assertNotNull(result);
        assertEquals(projectDTO, result);
        verify(clientService, never()).findById(any());
        verify(clientRepository, never()).findById(any());
        verify(projectRepository).save(project);
    }

    @Test
    void create_InvalidClientId_ShouldThrowEntityNotFoundException() {
        // Given
        when(clientService.findById(1L)).thenThrow(new EntityNotFoundException("Client not found"));

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.create(projectDTO));

        assertEquals("Client not found", exception.getMessage());
        verify(clientService).findById(1L);
        verify(projectRepository, never()).save(any());
    }

    @Test
    void update_ExistingProject_ShouldReturnUpdatedProjectDTO() {
        // Given
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(clientService.findById(1L)).thenReturn(new com.daka.rocher.dto.ClientDTO());
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        ProjectDTO result = projectService.update(1L, projectDTO);

        // Then
        assertNotNull(result);
        assertEquals(projectDTO, result);
        verify(projectRepository).findById(1L);
        verify(clientService).findById(1L);
        verify(projectMapper).updateEntity(project, projectDTO);
        verify(clientRepository).findById(1L);
        verify(projectRepository).save(project);
        verify(projectMapper).toDTO(project);
    }

    @Test
    void update_NonExistingProject_ShouldThrowEntityNotFoundException() {
        // Given
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.update(999L, projectDTO));

        assertEquals("Project not found with id: 999", exception.getMessage());
        verify(projectRepository).findById(999L);
        verify(projectRepository, never()).save(any());
    }

    @Test
    void update_InvalidClientId_ShouldThrowEntityNotFoundException() {
        // Given
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(clientService.findById(1L)).thenThrow(new EntityNotFoundException("Client not found"));

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.update(1L, projectDTO));

        assertEquals("Client not found", exception.getMessage());
        verify(projectRepository).findById(1L);
        verify(clientService).findById(1L);
        verify(projectRepository, never()).save(any());
    }

    @Test
    void delete_ExistingProject_ShouldDeleteProjectAndFiles() {
        // Given
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        // When
        projectService.delete(1L);

        // Then
        verify(projectRepository).findById(1L);
        verify(storageService).deleteObject(projectFile);
        verify(projectRepository).deleteById(1L);
    }

    @Test
    void delete_ProjectWithNoFiles_ShouldDeleteProject() {
        // Given
        project.setFiles(Collections.emptyList());
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        // When
        projectService.delete(1L);

        // Then
        verify(projectRepository).findById(1L);
        verify(storageService, never()).deleteObject((UploadLog) any());
        verify(projectRepository).deleteById(1L);
    }

    @Test
    void delete_NonExistingProject_ShouldThrowEntityNotFoundException() {
        // Given
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.delete(999L));

        assertEquals("Project not found with id: 999", exception.getMessage());
        verify(projectRepository).findById(999L);
        verify(projectRepository, never()).deleteById(any());
    }

    @Test
    void findByClientId_ExistingClient_ShouldReturnPagedResults() {
        // Given
        List<Project> projects = Arrays.asList(project);
        Page<Project> projectPage = new PageImpl<>(projects, pageable, 1);

        when(clientService.findById(1L)).thenReturn(new com.daka.rocher.dto.ClientDTO());
        when(projectRepository.findByClientId(1L, pageable)).thenReturn(projectPage);
        when(projectMapper.toDTO(project)).thenReturn(projectDTO);

        // When
        Page<ProjectDTO> result = projectService.findByClientId(1L, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().getFirst().getClientId());

        verify(clientService).findById(1L);
        verify(projectRepository).findByClientId(1L, pageable);
        verify(projectMapper).toDTO(project);
    }

    @Test
    void findByClientId_NonExistingClient_ShouldThrowEntityNotFoundException() {
        // Given
        when(clientService.findById(999L)).thenThrow(new EntityNotFoundException("Client not found"));

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> projectService.findByClientId(999L, pageable));

        assertEquals("Client not found", exception.getMessage());
        verify(clientService).findById(999L);
        verify(projectRepository, never()).findByClientId(any(), any());
    }

    @Test
    void findByClientId_EmptyResults_ShouldReturnEmptyPage() {
        // Given
        Page<Project> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(clientService.findById(1L)).thenReturn(new com.daka.rocher.dto.ClientDTO());
        when(projectRepository.findByClientId(1L, pageable)).thenReturn(emptyPage);

        // When
        Page<ProjectDTO> result = projectService.findByClientId(1L, pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());

        verify(clientService).findById(1L);
        verify(projectRepository).findByClientId(1L, pageable);
        verify(projectMapper, never()).toDTO(any());
    }
}
