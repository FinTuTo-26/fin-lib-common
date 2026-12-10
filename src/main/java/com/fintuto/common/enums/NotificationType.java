package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipo de notificacion del sistema FinTuTo.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum NotificationType {
    RECORDATORIO,
    ALERTA,
    SISTEMA;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static NotificationType fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (NotificationType type : values()) {
            if (type.name().equalsIgnoreCase(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de notificacion no valido: " + value);
    }
}
