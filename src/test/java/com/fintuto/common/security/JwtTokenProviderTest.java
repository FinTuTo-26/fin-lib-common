package com.fintuto.common.security;

import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;
import com.fintuto.common.exception.UnauthorizedException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private static final String SECRET = "0123456789ABCDEF0123456789ABCDEF";
    private static final String OTHER_SECRET = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";

    @Test
    void generaTokenYExtraeContextoConIdUsuarioInteger() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);

        String token = provider.generateToken(42, "user@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.FREE);
        UserContext context = provider.parseToken(token);

        assertThat(context.idUsuario()).isEqualTo(42);
        assertThat(context.idUsuario()).isInstanceOf(Integer.class);
        assertThat(context.correo()).isEqualTo("user@fintuto.com");
        assertThat(context.rol()).isEqualTo(UserRole.ESTUDIANTE);
        assertThat(context.plan()).isEqualTo(SubscriptionPlan.FREE);
        assertThat(provider.isValid(token)).isTrue();
    }

    @Test
    void tokenExpiradoEsRechazado() {
        JwtTokenProvider expiredProvider = new JwtTokenProvider(SECRET, 60);
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String expiredToken = Jwts.builder()
                .subject("user@fintuto.com")
                .claim("idUsuario", 1)
                .claim("rol", UserRole.ADMINISTRADOR.name())
                .claim("plan", SubscriptionPlan.PREMIUM.name())
                .issuedAt(Date.from(Instant.now().minusSeconds(7200)))
                .expiration(Date.from(Instant.now().minusSeconds(3600)))
                .signWith(key)
                .compact();

        assertThat(expiredProvider.isValid(expiredToken)).isFalse();
        assertThatThrownBy(() -> expiredProvider.parseToken(expiredToken))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void tokenConFirmaAlteradaEsRechazado() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
        String token = provider.generateToken(7, "a@b.com", UserRole.SOPORTE, SubscriptionPlan.FREE);
        String altered = token.substring(0, token.length() - 2) + "xx";

        assertThat(provider.isValid(altered)).isFalse();
        assertThatThrownBy(() -> provider.parseToken(altered))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void tokenFirmadoConOtraClaveEsRechazado() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
        JwtTokenProvider other = new JwtTokenProvider(OTHER_SECRET, 60);

        String otherToken = other.generateToken(9, "x@y.com", UserRole.PROFESOR, SubscriptionPlan.PREMIUM);

        assertThat(provider.isValid(otherToken)).isFalse();
    }

    @Test
    void secretCortoLanzaIllegalArgumentException() {
        assertThatThrownBy(() -> new JwtTokenProvider("corto", 60))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 bytes");
    }
}
