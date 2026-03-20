package com.daka.rocher.models;

import java.math.BigDecimal;

import com.daka.rocher.converter.DirectionConverter;
import com.daka.rocher.converter.LaneTypeConverter;
import com.daka.rocher.enums.Direction;
import com.daka.rocher.enums.LaneType;
import com.daka.rocher.security.models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "cat_carril")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Lane extends BaseEntity {
    @Column(name = "clave_carril", length = 20)
    private String laneKey;

    @Column(name = "descripcion")
    private String description;

    @Convert(converter = LaneTypeConverter.class)
    @Column(name = "tipo_carril", length = 20)
    private LaneType laneType;

    @Convert(converter = DirectionConverter.class)
    @Column(name = "sentido_cuerpo", length = 20)
    private Direction direction;

    @Column(name = "ancho_metros", precision = 5, scale = 2)
    private BigDecimal widthMeters;

    @Column(name = "tipo_superficie", length = 50)
    private String surfaceType;

    @Column(name = "capa_analisis", length = 50)
    private String analysisLayer;

    @Column(name = "uso_carril", length = 20)
    private String laneUsage;

    @Column(name = "km_inicio_c")
    private Integer startKm;

    @Column(name = "km_fin_c")
    private Integer endKm;

    @Column(name = "estatus", length = 20)
    private String status;

    @Column(name = "observaciones")
    private String observations;

    @Column(name = "id_cliente")
    private Short clientId;

    @Column(name = "cliente", length = 20)
    private String client;

    @Column(name = "id_autopista")
    private Short highwayId;

    @Column(name = "id_tramo")
    private Short sectionId;

    @Column(name = "acotamiento")
    private Boolean hasShoulder;

    @Column(name = "ancho_acotamiento", precision = 5, scale = 2)
    private BigDecimal shoulderWidth;

    @Column(name = "usr_registro", length = 50)
    private String registeredUser;
}
