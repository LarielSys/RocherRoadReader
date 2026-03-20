package com.daka.rocher.models;

import com.daka.rocher.security.models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;

@Entity
@Table(name = "cat_tipo_inspeccion")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class InspectionType extends BaseEntity {

    @Column(name = "tipo_inspeccion", length = 50)
    private String inspectionType;

    @Column(name = "ubicación")
    private String location;

    @Column(name = "normativa", length = 30)
    private String regulation;

    @Column(name = "fecha_baja")
    @Temporal(TemporalType.TIMESTAMP)
    private Date terminationDate;

    @Column(name = "estatus", length = 10)
    private String status;

    @Column(name = "descripción", length = 100)
    private String description;

    @Column(name = "observaciones")
    private String observations;

    @Column(name = "usr_registro", length = 50)
    private String registeredUser;
}