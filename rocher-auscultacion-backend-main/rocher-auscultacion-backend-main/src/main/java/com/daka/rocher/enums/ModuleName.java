package com.daka.rocher.enums;

import lombok.Getter;

@Getter
public enum ModuleName {
    USERS_MANAGEMENT_MODULE("USERS_MANAGEMENT_MODULE", "Module for users management (create, update, read and delete)"),
    MEDIA_MANAGEMENT_MODULE("MEDIA_MANAGEMENT_MODULE", "Module for media management (images and documents)"),
    REPORTS_MANAGEMENT_MODULE("REPORTS_MANAGEMENT_MODULE", "Module for reports management"),
    CLIENTS_MANAGEMENT_MODULE("CLIENTS_MANAGEMENT_MODULE", "Module for clients management"),
    PROJECTS_MANAGEMENT_MODULE("PROJECTS_MANAGEMENT_MODULE", "Module for projects management");


    private final String displayName;
    private final String description;

    ModuleName(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public static ModuleName fromString(String text) {
        if (text == null) {
            return null;
        }
        for (ModuleName module : ModuleName.values()) {
            if (module.name().equalsIgnoreCase(text)) {
                return module;
            }
        }
        throw new IllegalArgumentException("No constant with text " + text + " found");
    }
}
