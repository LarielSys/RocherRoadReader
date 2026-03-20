package com.daka.rocher.models;

import com.daka.rocher.converter.UUIDConverter;
import com.daka.rocher.enums.UploadStatusEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bitacora_carga")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "varchar(36)", unique = true, nullable = false)
    @Convert(converter = UUIDConverter.class)
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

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

    @Column(name = "porcentaje")
    private Double percentage;

    @Enumerated(EnumType.STRING)
    @Column(name = "estatus")
    private UploadStatusEnum status;

    @Column(name = "ruta")
    private String route;

    @Column(name = "total_lineas")
    private Integer totalLines;

    @Column(name = "total_fotos")
    private Integer totalImages;

    @Column(name = "modulo_origen")
    private String rootModule;

    @Column(name = "comentarios")
    private String comments;

    @Column(name = "multipart_upload_id")
    private String multipartUploadId;

    @ManyToOne
    @JoinColumn(name = "id_client")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proyecto")
    private Project project;

    @CreationTimestamp
    @Column(name = "fecha_subida", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "fecha_carga_finalizada")
    private LocalDateTime updatedAt;

    public double getProgressPercentage() {
        if (fileSize == null || fileSize == 0) return 0.0;
        double percentage = (double) uploadedSize / fileSize * 100.0;
        DecimalFormat df = new DecimalFormat("#.##");
        return Double.parseDouble(df.format(percentage));
    }
}