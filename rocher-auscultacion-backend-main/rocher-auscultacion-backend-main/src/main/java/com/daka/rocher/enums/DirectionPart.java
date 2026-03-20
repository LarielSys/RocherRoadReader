package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum DirectionPart {
    UNIDIRECCIONAL("Unidireccional"),
    BIDIRECCIONAL("Bidireccional");

    private final String dbValue;

    DirectionPart(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }
}
