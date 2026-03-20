package com.daka.rocher.service;

import com.daka.rocher.models.AuditLog;
import com.daka.rocher.enums.LogAction;
import com.daka.rocher.repository.AuditLogRepository;
import com.daka.rocher.security.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    @Autowired
    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAction(String adminUsername, User user, LogAction action) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        switch (action) {
            case LogAction.CREATE -> log.setDescription(String.format("User %s created by %s",
                    user.getUsername(), adminUsername));
            case LogAction.UPDATE -> log.setDescription(String.format("User %s updated by %s",
                    user.getUsername(), adminUsername));
            case LogAction.READ -> log.setDescription(String.format("User %s read by %s",
                    user.getUsername(), adminUsername));
            case LogAction.DELETE -> log.setDescription(String.format("User %s deleted by %s",
                    user.getUsername(), adminUsername));
        }
        log.setTimestamp(LocalDateTime.now());
        log.setUsername(adminUsername);
        log.setAffectedUserId(user.getId());
        auditLogRepository.save(log);
    }
}
