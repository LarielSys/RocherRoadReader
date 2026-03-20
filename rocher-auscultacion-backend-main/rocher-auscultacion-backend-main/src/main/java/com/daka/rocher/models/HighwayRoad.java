package com.daka.rocher.models;

import com.daka.rocher.enums.DirectionPart;
import com.daka.rocher.security.models.BaseEntity;
import com.daka.rocher.enums.State;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "cat_autopista_carretera")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class HighwayRoad extends BaseEntity {
    @Column(name = "clave_autopista")
    private String identifier;

    @Column(name = "tipo_autopista")
    private String type;

    @Column(name = "nom_autopista")
    private String name;

    @Column(name = "descripcion")
    private String description;

    @Column(name = "longitud_km")
    private Integer lengthKm;

    @Column(name = "num_carriles")
    private Integer lanesNumber;

    @Column(name = "sentido_cuerpo")
    private DirectionPart directionPart;

    @Column(name = "entidad_federativa")
    private String federalEntity;

    @Column(name = "subtramo_km_ini")
    private String sectionInitialKm;

    @Column(name = "subtramo_km_fin")
    private String sectionEndKm;

    @Column(name = "concesionada")
    private Boolean isConceded;

    @Column(name = "acotamiento")
    private Boolean limitation;

    @Column(name = "responsable_mantenimiento")
    private String maintenanceResponsible;

    @Column(name = "estatus")
    private State state;

    @Column(name = "observaciones")
    private String observations;

    @Column(name = "usr_registro")
    private String userRegister;
}
