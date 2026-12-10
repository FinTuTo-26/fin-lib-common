package com.fintuto.common.constants;

/**
 * Contrato de nombres de claims JWT compartido entre microservicios FinTuTo.
 *
 * <p>IMPORTANTE (LC-06): auth-service es el UNICO responsable de emitir el JWT.
 * Esta libreria solo lo valida/parsea. Los nombres y tipos de claims definidos aqui
 * son el contrato que auth-service DEBE respetar al emitir tokens, y que los demas
 * microservicios asumen al validarlos.</p>
 *
 * <p>Claims obligatorios esperados en el payload:</p>
 * <ul>
 *   <li>{@link #CLAIM_USER_ID} (numerico, compatible con {@code Integer}) - identificador del usuario autenticado.</li>
 *   <li>{@link #CLAIM_ROLE} (String) - rol del usuario; debe corresponder a {@code UserRole.name()}.</li>
 *   <li>{@code sub} (String, claim estandar JWT) - correo electronico del usuario.</li>
 *   <li>{@code exp}/{@code iat} (claims estandar JWT) - expiracion y emision.</li>
 * </ul>
 *
 * <p>Claim opcional (si el ecosistema lo emite):</p>
 * <ul>
 *   <li>{@link #CLAIM_PLAN} (String) - plan de suscripcion; corresponde a {@code SubscriptionPlan.name()}.</li>
 * </ul>
 *
 * <p>Regla de IDs: todo claim que represente un identificador debe ser numerico y parseable a {@code Integer}.</p>
 */
public final class JwtConstants {

    /** Claim JWT con el identificador del usuario (numerico/Integer). */
    public static final String CLAIM_USER_ID = "idUsuario";
    /** Claim JWT con el rol del usuario (String, valor de {@code UserRole.name()}). */
    public static final String CLAIM_ROLE = "rol";
    /** Claim JWT con el plan de suscripcion (String, valor de {@code SubscriptionPlan.name()}). */
    public static final String CLAIM_PLAN = "plan";

    /** Prefijo esperado en el header Authorization. */
    public static final String BEARER_PREFIX = "Bearer ";

    private JwtConstants() {
    }
}
