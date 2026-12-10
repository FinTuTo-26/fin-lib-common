package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Estado de una meta de ahorro del usuario.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum SavingGoalStatus {
    EN_CURSO,
    CUMPLIDA,
    CANCELADA;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static SavingGoalStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (SavingGoalStatus status : values()) {
            if (status.name().equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Estado de meta de ahorro no valido: " + value);
    }
}
