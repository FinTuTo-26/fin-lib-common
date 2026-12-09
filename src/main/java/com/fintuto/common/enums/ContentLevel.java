package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Nivel de dificultad de un contenido educativo.
 */
public enum ContentLevel {
    BASICO("Básico"),
    MEDIO("Medio"),
    AVANZADO("Avanzado");

    private final String value;

    ContentLevel(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ContentLevel fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (ContentLevel level : values()) {
            if (level.value.equalsIgnoreCase(value) || level.name().equalsIgnoreCase(value)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Nivel de contenido no valido: " + value);
    }
}
