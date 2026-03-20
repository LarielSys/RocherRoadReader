package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum FillDirection {
    ASCENDENTE("ASCENDENTE"),
    DESCENDENTE("DESCENDENTE");

    private final String dbValue;

    FillDirection(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }
}

