package com.daka.rocher.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Severidad {
    LEVE("Leve"),
    MODERADO("Moderado"),
    SEVERO("Severo"),
    NA("N/A"),
    SIN_DETERIORO("Sin deterioro");
    private String description;
}
