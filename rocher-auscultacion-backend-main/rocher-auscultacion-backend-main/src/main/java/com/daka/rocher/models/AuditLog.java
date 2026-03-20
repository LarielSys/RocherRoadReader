package com.daka.rocher.models;

import com.daka.rocher.enums.LogAction;
import com.daka.rocher.security.models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bitacora_auditoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog extends BaseEntity {
    @Column(name = "accion")
    private LogAction action;

    @Column(name = "descripcion")
    private String description;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @Column(name = "usuario")
    private String username;

    @Column(name = "usuario_id_afectado")
    private Long affectedUserId;
}