package com.fintuto.common.security;

import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Contexto del usuario autenticado extraido del JWT (LC-04).
 * Todos los identificadores se exponen como Long.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserContext {
    private Long idUsuario;
    private String correo;
    private UserRole rol;
    private SubscriptionPlan plan;
}
