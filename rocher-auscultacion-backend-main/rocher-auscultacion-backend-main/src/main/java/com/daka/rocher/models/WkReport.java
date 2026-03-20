package com.daka.rocher.models;

import com.daka.rocher.enums.Severidad;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "wk_reporte",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_wk_report_project_kilometer",
                columnNames = {"id_proyecto", "kilometro"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WkReport {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proyecto")
    private Project project;

    @Column(name = "kilometro")
    private Integer kilometer;

    @Column(name = "latitud")
    private String latitude;

    @Column(name = "longitud")
    private String longitude;

    @Column(name = "altitud")
    private String altitude;

    @Column(name = "agrietamiento_por_fatiga_m2")
    private Double agrietamientoPorFatigaM2;

    @Column(name = "agrietamiento_en_bloque_m2")
    private Double agrietamientoPorBloqueM2;

    @Column(name = "grietas_aisladas_m")
    private Double grietasAisladasM;

    @Column(name = "grietas_de_borde_m")
    private Double grietaDeBordeM;

    @Column(name = "grieta_de_reflexion_de_junta_losas_de_concreto_hidraulico_m")
    private Double grietaDeReflexionM;

    @Column(name = "grietas_parabolicas_por_deslizamiento_m2")
    private Double grietasParabolicasM2;

    @Column(name = "exudacion_m2")
    private Double exudacionM2;

    @Column(name = "pulimetro_de_agregados_m")
    private Double pulimetroDeAgregadosM2;

    @Column(name = "desprendimiento_de_agregados_m2")
    private Double desprendimientoDeAgregadosM2;

    @Column(name = "intemperismo_m2")
    private Double intemperismoM2;

    @Column(name = "asentamientos_m2")
    private Double asentamientosM2;

    @Column(name = "hundimiento_transversal_m2")
    private Double hundimientoTransversalM2;

    @Column(name = "ondulacion_m2")
    private Double ondulacionM2;

    @Column(name = "desplazamiento_m2")
    private Double desplazamientoM2;

    @Column(name = "abultamientos_m2")
    private Double abultamientosM2;

    @Column(name = "roderas_m2")
    private Double roderasM2;

    @Column(name = "baches_m2")
    private Double bachesM2;

    @Column(name = "baches_reparados_m2")
    private Double bachesReparadosM2;

    @Column(name = "desnivel_entre_carril_acotamiento_m")
    private Double desnivelCarrilAcotamientoM;

    @Enumerated(EnumType.STRING)
    private Severidad severidad;
}
