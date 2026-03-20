package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum State {
    ACTIVE("ACTIVO"),
    INACTIVE("INACTIVO"),
    BLOCKED("BLOQUEADO"),
    DELETED("ELIMINADO");

    private final String description;

    State(String description) {
        this.description = description;
    }

}
