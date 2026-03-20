package com.daka.rocher.security.models;

import com.daka.rocher.enums.State;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "usuarios", uniqueConstraints = {@UniqueConstraint(columnNames = "correo_electronico")})
@Data
@NoArgsConstructor
@SuperBuilder
public class User extends BaseEntity {

    @Column(name = "nombre", nullable = false)
    private String firstName;

    @Column(name = "apellido_paterno")
    private String paternalLastName;

    @Column(name = "apellido_materno")
    private String maternalLastName;

    @Column(name = "telefono")
    private String phone;

    @Column(name = "nombre_usuario")
    private String username;

    @Column(name = "contraseña", nullable = false)
    private String password;

    @Column(name = "correo_electronico", nullable = false)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING) // Store the enum as a string in the database
    @Column(nullable = false)
    @NotNull
    @Builder.Default
    private State state = State.ACTIVE;

    @Column(name = "intentos_fallido_inicio_sesion")
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "ultimo_intento_fallido")
    private LocalDateTime lastFailedLogin;
}