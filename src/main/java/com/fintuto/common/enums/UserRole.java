package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Roles de usuario en la plataforma FinTuTo.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum UserRole {
    ESTUDIANTE,
    PROFESOR,
    SOPORTE,
    ADMINISTRADOR;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static UserRole fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (UserRole role : values()) {
            if (role.name().equalsIgnoreCase(normalized)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Rol de usuario no valido: " + value);
    }
}
