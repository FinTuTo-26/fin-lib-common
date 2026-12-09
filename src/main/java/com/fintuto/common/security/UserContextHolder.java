package com.fintuto.common.security;

import com.fintuto.common.exception.UnauthorizedException;

/**
 * Almacen del contexto de usuario autenticado por hilo de ejecucion.
 */
public final class UserContextHolder {

    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    private UserContextHolder() {
    }

    public static void set(UserContext context) {
        CONTEXT.set(context);
    }

    public static UserContext get() {
        return CONTEXT.get();
    }

    public static UserContext getRequired() {
        UserContext context = CONTEXT.get();
        if (context == null) {
            throw new UnauthorizedException("No hay un usuario autenticado en el contexto.");
        }
        return context;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
