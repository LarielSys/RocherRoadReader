package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum Direction {
    IZQUIERDO("Izquierdo"),
    DERECHO("Derecho"),
    AMBOS("Ambos"),
    ASCENDENTE("ASCENDENTE"),
    DESCENDENTE("DESCENDENTE");

    private final String dbValue;

    Direction(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }
}
