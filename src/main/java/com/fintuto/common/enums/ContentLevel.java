package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Nivel de dificultad de un contenido educativo.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum ContentLevel {
    BASICO,
    MEDIO,
    AVANZADO;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static ContentLevel fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (ContentLevel level : values()) {
            if (level.name().equalsIgnoreCase(normalized)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Nivel de contenido no valido: " + value);
    }
}
