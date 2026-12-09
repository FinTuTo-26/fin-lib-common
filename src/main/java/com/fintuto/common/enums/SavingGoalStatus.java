package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Estado de una meta de ahorro del usuario.
 */
public enum SavingGoalStatus {
    EN_CURSO("En curso"),
    CUMPLIDA("Cumplida"),
    CANCELADA("Cancelada");

    private final String value;

    SavingGoalStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static SavingGoalStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (SavingGoalStatus status : values()) {
            if (status.value.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Estado de meta de ahorro no valido: " + value);
    }
}
