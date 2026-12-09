package com.fintuto.common.security;

import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;

/**
 * Contexto inmutable del usuario autenticado extraido del JWT.
 */
public record UserContext(Integer idUsuario, String correo, UserRole rol, SubscriptionPlan plan) {
}
