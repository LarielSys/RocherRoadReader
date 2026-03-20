package com.daka.rocher.service;

import com.daka.rocher.enums.LogAction;
import com.daka.rocher.models.AuditLog;
import com.daka.rocher.repository.AuditLogRepository;
import com.daka.rocher.security.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogService auditLogService;

    private User testUser;
    private String adminUsername;
    private ArgumentCaptor<AuditLog> auditLogCaptor;

    @BeforeEach
    void setUp() {
        // Initialize test data
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        adminUsername = "admin";
        auditLogCaptor = ArgumentCaptor.forClass(AuditLog.class);
    }

    @Test
    void logAction_CreateAction_ShouldSaveAuditLogWithCorrectDescription() {
        // Given
        LogAction action = LogAction.CREATE;
        LocalDateTime beforeExecution = LocalDateTime.now();

        // When
        auditLogService.logAction(adminUsername, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertNotNull(savedLog);
        assertEquals(action, savedLog.getAction());
        assertEquals("User testuser created by admin", savedLog.getDescription());
        assertEquals(adminUsername, savedLog.getUsername());
        assertEquals(testUser.getId(), savedLog.getAffectedUserId());
        assertNotNull(savedLog.getTimestamp());
        assertTrue(savedLog.getTimestamp().isAfter(beforeExecution) ||
                savedLog.getTimestamp().isEqual(beforeExecution));
        assertTrue(savedLog.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void logAction_UpdateAction_ShouldSaveAuditLogWithCorrectDescription() {
        // Given
        LogAction action = LogAction.UPDATE;
        LocalDateTime beforeExecution = LocalDateTime.now();

        // When
        auditLogService.logAction(adminUsername, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertNotNull(savedLog);
        assertEquals(action, savedLog.getAction());
        assertEquals("User testuser updated by admin", savedLog.getDescription());
        assertEquals(adminUsername, savedLog.getUsername());
        assertEquals(testUser.getId(), savedLog.getAffectedUserId());
        assertNotNull(savedLog.getTimestamp());
        assertTrue(savedLog.getTimestamp().isAfter(beforeExecution) ||
                savedLog.getTimestamp().isEqual(beforeExecution));
    }

    @Test
    void logAction_ReadAction_ShouldSaveAuditLogWithCorrectDescription() {
        // Given
        LogAction action = LogAction.READ;
        LocalDateTime beforeExecution = LocalDateTime.now();

        // When
        auditLogService.logAction(adminUsername, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertNotNull(savedLog);
        assertEquals(action, savedLog.getAction());
        assertEquals("User testuser read by admin", savedLog.getDescription());
        assertEquals(adminUsername, savedLog.getUsername());
        assertEquals(testUser.getId(), savedLog.getAffectedUserId());
        assertNotNull(savedLog.getTimestamp());
        assertTrue(savedLog.getTimestamp().isAfter(beforeExecution) ||
                savedLog.getTimestamp().isEqual(beforeExecution));
    }

    @Test
    void logAction_DeleteAction_ShouldSaveAuditLogWithCorrectDescription() {
        // Given
        LogAction action = LogAction.DELETE;
        LocalDateTime beforeExecution = LocalDateTime.now();

        // When
        auditLogService.logAction(adminUsername, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertNotNull(savedLog);
        assertEquals(action, savedLog.getAction());
        assertEquals("User testuser deleted by admin", savedLog.getDescription());
        assertEquals(adminUsername, savedLog.getUsername());
        assertEquals(testUser.getId(), savedLog.getAffectedUserId());
        assertNotNull(savedLog.getTimestamp());
        assertTrue(savedLog.getTimestamp().isAfter(beforeExecution) ||
                savedLog.getTimestamp().isEqual(beforeExecution));
    }

    @Test
    void logAction_WithDifferentAdminUsername_ShouldUseCorrectAdminInDescription() {
        // Given
        String differentAdmin = "superadmin";
        LogAction action = LogAction.CREATE;

        // When
        auditLogService.logAction(differentAdmin, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User testuser created by superadmin", savedLog.getDescription());
        assertEquals(differentAdmin, savedLog.getUsername());
    }

    @Test
    void logAction_WithDifferentUser_ShouldUseCorrectUserInformation() {
        // Given
        User anotherUser = new User();
        anotherUser.setId(2L);
        anotherUser.setUsername("anotheruser");
        LogAction action = LogAction.UPDATE;

        // When
        auditLogService.logAction(adminUsername, anotherUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User anotheruser updated by admin", savedLog.getDescription());
        assertEquals(anotherUser.getId(), savedLog.getAffectedUserId());
        assertEquals(adminUsername, savedLog.getUsername());
    }

    @Test
    void logAction_WithNullAdminUsername_ShouldHandleGracefully() {
        // Given
        LogAction action = LogAction.CREATE;

        // When
        auditLogService.logAction(null, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User testuser created by null", savedLog.getDescription());
        assertNull(savedLog.getUsername());
        assertEquals(testUser.getId(), savedLog.getAffectedUserId());
    }

    @Test
    void logAction_WithNullUser_ShouldThrowNullPointerException() {
        // Given
        LogAction action = LogAction.CREATE;

        // When & Then
        assertThrows(NullPointerException.class, () -> {
            auditLogService.logAction(adminUsername, null, action);
        });

        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void logAction_WithUserHavingNullUsername_ShouldHandleGracefully() {
        // Given
        User userWithNullUsername = new User();
        userWithNullUsername.setId(3L);
        userWithNullUsername.setUsername(null);
        LogAction action = LogAction.DELETE;

        // When
        auditLogService.logAction(adminUsername, userWithNullUsername, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User null deleted by admin", savedLog.getDescription());
        assertEquals(userWithNullUsername.getId(), savedLog.getAffectedUserId());
    }

    @Test
    void logAction_WithUserHavingNullId_ShouldHandleGracefully() {
        // Given
        User userWithNullId = new User();
        userWithNullId.setId(null);
        userWithNullId.setUsername("userwithoutid");
        LogAction action = LogAction.READ;

        // When
        auditLogService.logAction(adminUsername, userWithNullId, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User userwithoutid read by admin", savedLog.getDescription());
        assertNull(savedLog.getAffectedUserId());
    }

    @Test
    void logAction_WithEmptyAdminUsername_ShouldHandleGracefully() {
        // Given
        String emptyAdmin = "";
        LogAction action = LogAction.UPDATE;

        // When
        auditLogService.logAction(emptyAdmin, testUser, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User testuser updated by ", savedLog.getDescription());
        assertEquals(emptyAdmin, savedLog.getUsername());
    }

    @Test
    void logAction_WithEmptyUserUsername_ShouldHandleGracefully() {
        // Given
        User userWithEmptyUsername = new User();
        userWithEmptyUsername.setId(4L);
        userWithEmptyUsername.setUsername("");
        LogAction action = LogAction.CREATE;

        // When
        auditLogService.logAction(adminUsername, userWithEmptyUsername, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User  created by admin", savedLog.getDescription());
        assertEquals(userWithEmptyUsername.getId(), savedLog.getAffectedUserId());
    }

    @Test
    void logAction_MultipleCallsInSequence_ShouldSaveAllLogs() {
        // Given
        LogAction[] actions = {LogAction.CREATE, LogAction.READ, LogAction.UPDATE, LogAction.DELETE};

        // When
        for (LogAction action : actions) {
            auditLogService.logAction(adminUsername, testUser, action);
        }

        // Then
        verify(auditLogRepository, times(4)).save(any(AuditLog.class));
    }

    @Test
    void logAction_WithSpecialCharactersInUsernames_ShouldHandleCorrectly() {
        // Given
        String adminWithSpecialChars = "admin@domain.com";
        User userWithSpecialChars = new User();
        userWithSpecialChars.setId(5L);
        userWithSpecialChars.setUsername("user.name_123");
        LogAction action = LogAction.CREATE;

        // When
        auditLogService.logAction(adminWithSpecialChars, userWithSpecialChars, action);

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        assertEquals("User user.name_123 created by admin@domain.com", savedLog.getDescription());
        assertEquals(adminWithSpecialChars, savedLog.getUsername());
        assertEquals(userWithSpecialChars.getId(), savedLog.getAffectedUserId());
    }

    @Test
    void logAction_RepositoryThrowsException_ShouldPropagateException() {
        // Given
        LogAction action = LogAction.CREATE;
        RuntimeException repositoryException = new RuntimeException("Database error");
        when(auditLogRepository.save(any(AuditLog.class))).thenThrow(repositoryException);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            auditLogService.logAction(adminUsername, testUser, action);
        });

        assertEquals("Database error", exception.getMessage());
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    void logAction_TimestampAccuracy_ShouldSetCurrentTime() {
        // Given
        LogAction action = LogAction.CREATE;
        LocalDateTime beforeCall = LocalDateTime.now();

        // When
        auditLogService.logAction(adminUsername, testUser, action);
        LocalDateTime afterCall = LocalDateTime.now();

        // Then
        verify(auditLogRepository).save(auditLogCaptor.capture());

        AuditLog savedLog = auditLogCaptor.getValue();
        LocalDateTime logTimestamp = savedLog.getTimestamp();

        // Timestamp should be between before and after the method call
        assertTrue(logTimestamp.isAfter(beforeCall.minusSeconds(1)) &&
                        logTimestamp.isBefore(afterCall.plusSeconds(1)),
                "Timestamp should be set to current time");
    }
}
