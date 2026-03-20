package com.daka.rocher.enums;

public enum LogAction {
    READ,
    CREATE,
    UPDATE,
    DELETE;

    public static LogAction fromString(String value) {
        if (value == null) {
            return null;
        }

        try {
            return LogAction.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Handle unknown values (optional)
            return null; // or throw an exception
        }
    }
}