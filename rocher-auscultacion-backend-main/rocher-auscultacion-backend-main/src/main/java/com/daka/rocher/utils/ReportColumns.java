package com.daka.rocher.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReportColumns {
    // Columnas originales (now 0-9)
    KM_INICIAL(0, "Kilometro Inicial"),
    KM_FINAL(1, "Kilometro final"),
    LATITUD_INICIAL(2, "Latitud inicial"),
    LONGITUD_INICIAL(3, "Longitud inicial"),
    LATITUD_FINAL(4, "Latitud final"),
    LONGITUD_FINAL(5, "Longitud final"),
    AGRIETAMIENTO_POR_FATIGA_M2(6, "1. Agrietamiento \npor fatiga\n (m2)"),
    AGRIETAMIENTO_POR_BLOQUE_M2(8, "2. Agrietamiento \nen bloque\n (m2)"),
    GRIETAS_AISLADAS_M(10, "3. Grietas \naisladas\n(m)"),
    GRIETA_DE_BORDE_M(12, "4. Grieta \nde borde\n (m)"),
    GRIETA_REFLEXION_JUNTA_LOSAS_M(14, "5. Grieta de reflexión \nde junta de losas \nde concreto hidráulico\n (m)"),
    GRIETAS_PARABOLICAS_DESLIZAMIENTO_M2(16, "6. Grietas parabólicas\n por desplazamiento\n (m2)"),
    EXUDACION_M2(18, "7. Exudación\n (m2)"),
    PULIMENTO_AGREGADOS_M2(20, "8. Pulimiento\n de agregados\n (m2)"),
    DESPRENDIMIENTO_AGREGADOS_IDENTACION_M2(22, "9. Desprendimiento\n de agregados e identación\n (m2)"),
    INTEMPERISMO_M2(24, "10. Intemperismo\n (m2)"),
    ASENTAMIENTOS_M2(26, "11. Asentamientos\n (m2)"),
    HUNDIMIENTO_TRANSVERSAL_M2(28, "12. Hundimientos transversales\n (m2)"),
    ONDULACION_M2(30, "13. Ondulación\n (m2)"),
    DESPLAZAMIENTO_M2(32, "14. Desplazamiento\n (m2)"),
    ABULTAMIENTOS_M2(34, "15. Abultamiento\n (m2)"),
    RODERAS_M2(36, "16. Roderas\n (m2)"),
    BACHES_M2(38, "17. Baches\n (m2)"),
    BACHES_REPARADOS_M2(40, "18. Baches reparados\n (m2)"),
    DESNIVEL_CARRIL_ACOTAMIENTO_M(42, "19. Desnivel entre\n carril y acotamiento\n (m)"),
    SEVERIDAD(44, "20. Severidad");

    private final int column;
    private final String description;

    public static int getColumnByDescription(String searchDescription) {
        // Normalize the search string (remove newlines and trim)
        String normalizedSearch = searchDescription.replace("\n", " ").trim();

        for (ReportColumns column : values()) {
            // Normalize the enum description for comparison
            String normalizedEnumDesc = column.getDescription().replace("\n", " ").trim();

            if (normalizedEnumDesc.equalsIgnoreCase(normalizedSearch)) {
                return column.getColumn();
            }
        }
        throw new IllegalArgumentException("No column found with description: " + searchDescription);
    }
}