package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipo de actividad interactiva.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum ActivityType {
    QUIZ,
    SIMULACION;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static ActivityType fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (ActivityType type : values()) {
            if (type.name().equalsIgnoreCase(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de actividad no valido: " + value);
    }
}
