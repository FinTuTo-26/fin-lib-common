package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Plan de suscripcion disponible en FinTuTo.
 * Serializa/deserializa por {@code name()} de forma case-insensitive.
 */
public enum SubscriptionPlan {
    FREE,
    PREMIUM;

    @JsonValue
    public String getValue() {
        return name();
    }

    @JsonCreator
    public static SubscriptionPlan fromValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (SubscriptionPlan plan : values()) {
            if (plan.name().equalsIgnoreCase(normalized)) {
                return plan;
            }
        }
        throw new IllegalArgumentException("Plan de suscripcion no valido: " + value);
    }
}
