package com.daka.rocher.dto;

import com.daka.rocher.enums.Severidad;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WkReportRequestDTO {
    private UUID id;
    private Long projectId;
    @NotNull(message = "Kilometer is required")
    private Integer kilometer;
    private String latitude;
    private String longitude;
    private String altitude;
    private Double agrietamientoPorFatigaM2;
    private Double agrietamientoPorBloqueM2;
    private Double grietasAisladasM;
    private Double grietaDeBordeM;
    private Double grietaDeReflexionM;
    private Double grietasParabolicasM2;
    private Double exudacionM2;
    private Double pulimetroDeAgregadosM2;
    private Double desprendimientoDeAgregadosM2;
    private Double intemperismoM2;
    private Double asentamientosM2;
    private Double hundimientoTransversalM2;
    private Double ondulacionM2;
    private Double desplazamientoM2;
    private Double abultamientosM2;
    private Double roderasM2;
    private Double bachesM2;
    private Double bachesReparadosM2;
    private Double desnivelCarrilAcotamientoM;
    private Severidad severidad;
}