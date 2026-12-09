package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipo de reto de gamificacion.
 */
public enum ChallengeType {
    RETO_DIARIO("RETO_DIARIO"),
    RETO_SEMANAL("RETO_SEMANAL");

    private final String value;

    ChallengeType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ChallengeType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (ChallengeType type : values()) {
            if (type.value.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de reto no valido: " + value);
    }
}
