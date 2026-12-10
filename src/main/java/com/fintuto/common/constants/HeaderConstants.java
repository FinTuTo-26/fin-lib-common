package com.fintuto.common.constants;

/**
 * Constantes de cabeceras HTTP usadas en FinTuTo.
 */
public final class HeaderConstants {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";
    public static final String USER_PLAN_HEADER = "X-User-Plan";

    private HeaderConstants() {
    }
}
