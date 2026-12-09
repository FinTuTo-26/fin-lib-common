package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Estado de la suscripcion del usuario.
 */
public enum SubscriptionStatus {
    ACTIVA("Activa"),
    VENCIDA("Vencida"),
    CANCELADA("Cancelada");

    private final String value;

    SubscriptionStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static SubscriptionStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (SubscriptionStatus status : values()) {
            if (status.value.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Estado de suscripcion no valido: " + value);
    }
}
