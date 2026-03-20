package com.daka.rocher.security.models;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Table(name = "privilegios", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id_rol", "id_modulo"})
})
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Privilege extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_modulo", nullable = false)
    private Module module;

    @Column(name = "leer", nullable = false)
    @Builder.Default
    private Boolean isReadable = false;

    @Column(name = "crear", nullable = false)
    @Builder.Default
    private Boolean isCreatable = false;

    @Column(name = "actualizar", nullable = false)
    @Builder.Default
    private Boolean isUpdatable = false;

    @Column(name = "eliminar", nullable = false)
    @Builder.Default
    private Boolean isDeletable = false;
}
