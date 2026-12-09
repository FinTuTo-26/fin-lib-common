package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Nivel de conocimiento financiero del usuario.
 */
public enum KnowledgeLevel {
    BASICO("Básico"),
    MEDIO("Medio"),
    AVANZADO("Avanzado");

    private final String value;

    KnowledgeLevel(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static KnowledgeLevel fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (KnowledgeLevel level : values()) {
            if (level.value.equalsIgnoreCase(value) || level.name().equalsIgnoreCase(value)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Nivel de conocimiento no valido: " + value);
    }
}
