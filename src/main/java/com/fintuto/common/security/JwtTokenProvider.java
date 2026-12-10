package com.fintuto.common.security;

import com.fintuto.common.constants.JwtConstants;
import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;
import com.fintuto.common.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Validador/parseador JWT (HMAC-SHA256) para los microservicios FinTuTo.
 *
 * <p>Responsabilidad (LC-01): validar firma, expiracion y estructura de claims del JWT emitido por
 * auth-service. Esta libreria NO emite tokens; la emision es responsabilidad exclusiva de
 * auth-service (RF01.03). El metodo {@link #generateToken} se conserva solo como utilidad de
 * compatibilidad para pruebas/escenarios controlados y NO debe usarse como flujo de emision en
 * microservicios consumidores.</p>
 *
 * <p>Configuracion externalizada:
 * - fintuto.security.jwt.secret (env: JWT_SECRET)
 * - fintuto.security.jwt.expiration-minutes (env: JWT_EXPIRATION_MINUTES, default 60)</p>
 *
 * <p>Contrato de IDs (LC-06): todo claim que represente un identificador (p. ej. {@code idUsuario})
 * debe ser numerico y compatible con {@link Integer}. Esta clase convierte el id a {@code Integer} y
 * rechaza el token si el valor no es parseable.</p>
 *
 * <p>DECISION PENDIENTE D07 (revocacion de tokens):
 * Actualmente se confia UNICAMENTE en la expiracion del token (claim {@code exp}) y en la validez
 * de la firma. NO existe lista de revocacion/blacklist ni consulta de estado de sesion.
 * Si el equipo decide implementar revocacion (p. ej. logout server-side CU06, bloqueo de cuenta,
 * eliminacion de cuenta HU-MVP-10), extender este punto:
 * - Opcion A: sobreescribir {@link #validateNotRevoked(Claims)} en una subclase/bean que consulte
 *   una blacklist (Redis/BD) por {@code jti} o por {@code idUsuario+iat}.
 * - Opcion B: agregar un validador inyectable (interfaz TokenRevocationChecker) invocado desde
 *   {@link #parseToken(String)}.
 * Mientras D07 no se resuelva, NO implementar revocacion aqui.</p>
 */
public class JwtTokenProvider {

    private final SecretKey key;
    private final long expirationMinutes;

    public JwtTokenProvider(String secret, long expirationMinutes) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("El secreto JWT debe tener al menos 32 bytes en UTF-8");
        }
        if (expirationMinutes <= 0) {
            throw new IllegalArgumentException("La expiracion del JWT debe ser mayor a 0 minutos");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = expirationMinutes;
    }

    /**
     * Utilidad de compatibilidad para construir un token con los claims de FinTuTo.
     * NOTA: la emision real de JWT pertenece a auth-service; no usar este metodo como
     * implementacion de login en otros microservicios.
     */
    public String generateToken(Integer idUsuario, String correo, UserRole rol, SubscriptionPlan plan) {
        if (idUsuario == null || correo == null || rol == null || plan == null) {
            throw new IllegalArgumentException("Los claims obligatorios del JWT no pueden ser nulos");
        }
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(expirationMinutes * 60);
        return Jwts.builder()
                .subject(correo)
                .claim(JwtConstants.CLAIM_USER_ID, idUsuario)
                .claim(JwtConstants.CLAIM_ROLE, rol.name())
                .claim(JwtConstants.CLAIM_PLAN, plan.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(key)
                .compact();
    }

    /**
     * Valida firma/expiracion/estructura y extrae el contexto de usuario.
     * Lanza {@link UnauthorizedException} ante cualquier token invalido (sin revelar detalle interno).
     */
    public UserContext parseToken(String token) {
        Claims claims = parseClaims(token);
        Integer idUsuario = extractUserId(claims);
        String correo = claims.getSubject();
        UserRole rol = extractEnum(claims, JwtConstants.CLAIM_ROLE, UserRole.class);
        if (correo == null || correo.isBlank()) {
            throw new UnauthorizedException();
        }
        // Plan es opcional en el contrato de validacion (LC-01 exige rol; plan puede no venir).
        SubscriptionPlan plan = extractEnumOptional(claims, JwtConstants.CLAIM_PLAN, SubscriptionPlan.class);
        validateNotRevoked(claims);
        return new UserContext(idUsuario, correo, rol, plan);
    }

    public boolean isValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (UnauthorizedException ex) {
            return false;
        }
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }

    /**
     * Punto de extension para D07 (revocacion). Implementacion por defecto: no-op (se confia en exp).
     * No implementar logica de blacklist aqui hasta que D07 este resuelto.
     */
    protected void validateNotRevoked(Claims claims) {
        // No-op intencional: revocacion/blacklist pendiente de decision D07.
    }

    private Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException();
        }
    }

    private Integer extractUserId(Claims claims) {
        Object value = claims.get(JwtConstants.CLAIM_USER_ID);
        if (value == null) {
            throw new UnauthorizedException();
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        if (value instanceof String s && !s.isBlank()) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
                throw new UnauthorizedException();
            }
        }
        throw new UnauthorizedException();
    }

    private <E extends Enum<E>> E extractEnum(Claims claims, String claim, Class<E> type) {
        Object value = claims.get(claim);
        if (value == null) {
            throw new UnauthorizedException();
        }
        try {
            return Enum.valueOf(type, value.toString());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException();
        }
    }

    private <E extends Enum<E>> E extractEnumOptional(Claims claims, String claim, Class<E> type) {
        Object value = claims.get(claim);
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.toString());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException();
        }
    }
}
