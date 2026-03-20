package com.daka.rocher.models;

import com.daka.rocher.converter.IntegerListConverter;
import com.daka.rocher.security.models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "proyectos")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Project extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(name = "obra")
    private String work;

    @Column(name = "tramo")
    private String section;

    @Column(name = "km_inicio")
    private Integer kmStart;

    @Column(name = "km_final")
    private Integer kmEnd;

    @Column(name = "autopista_carretera")
    private String highwayRoad;

    @Column(name = "tipo_inspeccion")
    private String inspectionType;

    @Column(name = "tipo_carril")
    private String lane;

    @Column(name = "cuerpo_sentido")
    private String direction;

    @Column(name = "apertura_grieta_maxima")
    private Double maximumCrackOpening;

    @Column(name = "capa_analizada")
    private String analyzedLayer;

    @Column(name = "ejecutora")
    private String executor;

    @Column(name = "contrato")
    private String contract;

    @Column(name = "fecha_calculo")
    private LocalDateTime calculationDate;

    @Column(name = "medidas_a_evaluar")
    private String measuresToBeEvaluated;

    @Column(name = "acotamiento")
    private String dimensioning;

    @Column(name = "ancho")
    private Double width;

    @Column(name = "ancho_carril")
    private Double laneWidth;

    @Column(name = "seccionamiento")
    @Convert(converter = IntegerListConverter.class)
    private List<Integer> sectioning;

    @Column(name = "creado_por")
    private String createdBy;

    @Column(name = "actualizado_por")
    private String updatedBy;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UploadLog> files;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<WkReport> wkReports;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Report> reports;
}