package com.daka.rocher.models;

import com.daka.rocher.enums.UploadStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reportes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "version")
    private Long version;

    @Column(name = "nombre_archivo")
    private String fileName;

    @Column(name = "carpeta")
    private String folder;

    @Column(name = "extension")
    private String fileExtension;

    @Column(name = "tipo_mime")
    private String fileMime;

    @Column(name = "tamanio_bytes")
    private Long fileSize;

    @Column(name = "tamanio_subido")
    private Long uploadedSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "estatus")
    private UploadStatusEnum status;

    @Column(name = "ruta")
    private String route;

    @CreationTimestamp
    @Column(name = "subido", updatable = false)
    private Long createdAt;

    @UpdateTimestamp
    @Column(name = "actualizado")
    private Long updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proyecto")
    @JsonIgnore
    private Project project;

    @Column(name = "project_snapshot", columnDefinition = "TEXT")
    private String projectSnapshotJson;

}
