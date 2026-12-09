package com.fintuto.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Plan de suscripcion disponible en FinTuTo.
 */
public enum SubscriptionPlan {
    FREE("Free"),
    PREMIUM("Premium");

    private final String value;

    SubscriptionPlan(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static SubscriptionPlan fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (SubscriptionPlan plan : values()) {
            if (plan.value.equalsIgnoreCase(value) || plan.name().equalsIgnoreCase(value)) {
                return plan;
            }
        }
        throw new IllegalArgumentException("Plan de suscripcion no valido: " + value);
    }
}
