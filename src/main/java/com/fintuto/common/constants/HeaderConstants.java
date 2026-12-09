package com.fintuto.common.constants;

/**
 * Constantes de cabeceras HTTP usadas en FinTuTo.
 */
public final class HeaderConstants {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String INTERNAL_SERVICE_KEY_HEADER = "X-Internal-Service-Key";

    private HeaderConstants() {
    }
}
