package com.daka.rocher.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Random;

@Getter
@AllArgsConstructor
public enum DamageTypes {
    AGRIETAMIENTO_POR_FATIGA_M2("Agrietamiento por fatiga"),
    AGRIETAMIENTO_POR_BLOQUE_M2("Agrietamiento en bloque"),
    GRIETAS_AISLADAS_M("Grietas aisladas"),
    GRIETA_DE_BORDE_M("Grieta de borde"),
    GRIETA_REFLEXION_JUNTA_LOSAS_M("Grieta de reflexión de junta de losas de concreto hidráulico"),
    GRIETAS_PARABOLICAS_DESLIZAMIENTO_M2("Grietas parabólicas por desplazamiento"),
    EXUDACION_M2("Exudación"),
    PULIMENTO_AGREGADOS_M2("Pulimiento de agregados"),
    DESPRENDIMIENTO_AGREGADOS_IDENTACION_M2("Desprendimiento de agregados e identación"),
    INTEMPERISMO_M2("Intemperismo"),
    ASENTAMIENTOS_M2("Asentamientos"),
    HUNDIMIENTO_TRANSVERSAL_M2("Hundimientos transversales"),
    ONDULACION_M2("Ondulación"),
    DESPLAZAMIENTO_M2("Desplazamiento"),
    ABULTAMIENTOS_M2("Abultamiento"),
    RODERAS_M2("Roderas"),
    BACHES_M2("Baches"),
    BACHES_REPARADOS_M2("Baches reparados"),
    DESNIVEL_CARRIL_ACOTAMIENTO_M("Desnivel entre carril y acotamient");

    private final String description;
    private static final Random RANDOM = new Random();

    public static DamageTypes getRandomDamageType() {
        DamageTypes[] values = DamageTypes.values();
        return values[RANDOM.nextInt(values.length)];
    }
}
