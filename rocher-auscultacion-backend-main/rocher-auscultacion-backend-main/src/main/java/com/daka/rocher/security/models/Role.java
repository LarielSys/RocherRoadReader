package com.daka.rocher.security.models;


import com.daka.rocher.enums.RoleName;
import com.daka.rocher.enums.State;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Entity
@Table(name = "roles", uniqueConstraints = {@UniqueConstraint(columnNames = "nombre_rol")})
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Role extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "nombre_rol", nullable = false)
    private RoleName name;

    @Column(name = "descripcion", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private State state;

    @OneToMany(mappedBy = "role", fetch = FetchType.EAGER) // Changed to EAGER loading
    private Set<Privilege> privileges;
}