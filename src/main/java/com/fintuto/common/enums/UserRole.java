package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Roles de usuario en la plataforma FinTuTo.
 */
public enum UserRole {
    ESTUDIANTE("estudiante"),
    PROFESOR("profesor"),
    SOPORTE("soporte"),
    ADMINISTRADOR("administrador");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static UserRole fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (UserRole role : values()) {
            if (role.value.equalsIgnoreCase(value) || role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Rol de usuario no valido: " + value);
    }
}
