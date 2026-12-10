package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Estado de la suscripcion del usuario.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum SubscriptionStatus {
    ACTIVA,
    VENCIDA,
    CANCELADA;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static SubscriptionStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (SubscriptionStatus status : values()) {
            if (status.name().equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Estado de suscripcion no valido: " + value);
    }
}
