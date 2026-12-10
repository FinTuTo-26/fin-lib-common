package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Nivel de conocimiento financiero del usuario.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum KnowledgeLevel {
    BASICO,
    MEDIO,
    AVANZADO;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static KnowledgeLevel fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (KnowledgeLevel level : values()) {
            if (level.name().equalsIgnoreCase(normalized)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Nivel de conocimiento no valido: " + value);
    }
}
