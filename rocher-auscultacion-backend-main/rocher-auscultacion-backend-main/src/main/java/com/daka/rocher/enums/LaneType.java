package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum LaneType {
    CARRIL("Carril"),
    ACOTAMIENTO("Acotamiento");

    private final String dbValue;

    LaneType(String value) {
        this.dbValue = value;
    }
}
