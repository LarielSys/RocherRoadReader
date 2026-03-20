package com.daka.rocher.enums;

public enum UploadStatusEnum {
    INITIATED("INICIALIZADO"),
    PROCESSING("PROCESANDO"),
    IN_PROGRESS("EN_PROCESO"),
    COMPLETED("COMPLETADO"),
    FAILED("FALLIDO"),
    CANCELLED("CANCELADO");

    private final String value;

    UploadStatusEnum(String value) {
        this.value = value;
    }

    public String getDbValue() {
        return value;
    }
}