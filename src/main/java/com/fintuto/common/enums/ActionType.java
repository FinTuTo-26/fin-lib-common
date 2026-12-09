package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipo de accion de gamificacion registrada en FinTuTo.
 */
public enum ActionType {
    LECCION_COMPLETADA("LECCION_COMPLETADA"),
    QUIZ_APROBADO("QUIZ_APROBADO"),
    SIMULACION_REALIZADA("SIMULACION_REALIZADA"),
    RETO_DIARIO("RETO_DIARIO"),
    RETO_SEMANAL("RETO_SEMANAL"),
    RACHA_MANTENIDA("RACHA_MANTENIDA");

    private final String value;

    ActionType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ActionType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (ActionType type : values()) {
            if (type.value.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de accion no valido: " + value);
    }
}
