package com.daka.rocher.security.models;


import com.daka.rocher.enums.State;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "modulos", uniqueConstraints = {@UniqueConstraint(columnNames = "nombre_modulo")})
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Module extends BaseEntity {
    @Column(name = "nombre_modulo", nullable = false)
    private String name;

    @Column(name = "descripcion")
    private String description;

    @Column(name = "ruta")
    private String route;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private State state;
}
