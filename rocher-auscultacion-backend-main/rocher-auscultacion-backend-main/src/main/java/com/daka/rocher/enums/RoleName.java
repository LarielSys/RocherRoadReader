package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum RoleName {
    ROLE_SUPERUSER("Super User", "Full system access"),
    ROLE_ADMIN("Administrator", "Full system access without user management"),
    ROLE_SUPERVISOR("Supervisor", "Load images and read reports"),
    ROLE_USER("Standard User", "Read reports");

    private final String displayName;
    private final String description;

    RoleName(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    // Case-insensitive fromString method
    public static RoleName fromString(String text) {
        if (text == null) {
            return null;
        }
        for (RoleName role : RoleName.values()) {
            if (role.name().equalsIgnoreCase(text)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No constant with text " + text + " found");
    }

    // Alternative fromString that handles both with and without ROLE_ prefix
    public static RoleName fromFlexibleString(String text) {
        if (text == null) {
            return null;
        }
        String normalizedText = text.startsWith("ROLE_") ? text : "ROLE_" + text;
        for (RoleName role : RoleName.values()) {
            if (role.name().equalsIgnoreCase(normalizedText)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No role with name " + text + " found");
    }
}
