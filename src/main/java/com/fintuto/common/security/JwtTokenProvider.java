package com.fintuto.common.security;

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
 * Proveedor JWT para generacion y validacion de tokens HMAC-SHA256.
 * Configuracion externalizada:
 * - fintuto.security.jwt.secret (env: JWT_SECRET)
 * - fintuto.security.jwt.expiration-minutes (env: JWT_EXPIRATION_MINUTES, default 60)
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
     * Genera un token JWT con los claims obligatorios de FinTuTo.
     */
    public String generateToken(Integer idUsuario, String correo, UserRole rol, SubscriptionPlan plan) {
        if (idUsuario == null || correo == null || rol == null || plan == null) {
            throw new IllegalArgumentException("Los claims obligatorios del JWT no pueden ser nulos");
        }
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(expirationMinutes * 60);
        return Jwts.builder()
                .subject(correo)
                .claim("idUsuario", idUsuario)
                .claim("rol", rol.name())
                .claim("plan", plan.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(key)
                .compact();
    }

    /**
     * Valida el token y extrae el contexto de usuario.
     */
    public UserContext parseToken(String token) {
        Claims claims = parseClaims(token);
        Integer idUsuario = extractIdUsuario(claims);
        String correo = claims.getSubject();
        UserRole rol = extractEnum(claims, "rol", UserRole.class);
        SubscriptionPlan plan = extractEnum(claims, "plan", SubscriptionPlan.class);
        if (correo == null || correo.isBlank()) {
            throw new UnauthorizedException("Token invalido o expirado.");
        }
        return new UserContext(idUsuario, correo, rol, plan);
    }

    public boolean isValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (UnauthorizedException ex) {
            return false;
        }
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }

    private Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Token invalido o expirado.");
        }
    }

    private Integer extractIdUsuario(Claims claims) {
        Object value = claims.get("idUsuario");
        if (value instanceof Integer i) {
            return i;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        if (value instanceof String s && !s.isBlank()) {
            try {
                return Integer.valueOf(s);
            } catch (NumberFormatException ignored) {
                throw new UnauthorizedException("Token invalido o expirado.");
            }
        }
        throw new UnauthorizedException("Token invalido o expirado.");
    }

    private <E extends Enum<E>> E extractEnum(Claims claims, String claim, Class<E> type) {
        Object value = claims.get(claim);
        if (value == null) {
            throw new UnauthorizedException("Token invalido o expirado.");
        }
        try {
            return Enum.valueOf(type, value.toString());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Token invalido o expirado.");
        }
    }
}
