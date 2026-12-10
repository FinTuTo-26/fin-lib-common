package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipo de accion de gamificacion registrada en FinTuTo.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum ActionType {
    LECCION_COMPLETADA,
    QUIZ_APROBADO,
    SIMULACION_REALIZADA,
    RETO_DIARIO,
    RETO_SEMANAL,
    RACHA_MANTENIDA;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static ActionType fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (ActionType type : values()) {
            if (type.name().equalsIgnoreCase(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de accion no valido: " + value);
    }
}
