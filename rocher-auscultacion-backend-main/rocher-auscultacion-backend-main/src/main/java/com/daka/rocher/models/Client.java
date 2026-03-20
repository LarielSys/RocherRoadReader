package com.daka.rocher.models;

import com.daka.rocher.security.models.BaseEntity;
import com.daka.rocher.enums.State;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Client extends BaseEntity {
    @Column(name = "clave_cliente")
    private String identifier;

    @Column(name = "nom_cliente")
    private String name;

    @Column(name = "rfc")
    private String rfc;

    @Column(name = "ciudad")
    private String city;

    @Column(name = "direccion")
    private String address;

    @Column(name = "estatus")
    private State state;

    @Column(name = "comentarios")
    private String comments;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Project> projects = new ArrayList<>();
}
