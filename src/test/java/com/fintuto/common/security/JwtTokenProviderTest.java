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
    void generaTokenYExtraeContextoConClaimsObligatorios() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);

        String token = provider.generateToken(42L, "user@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.FREE);
        UserContext context = provider.parseToken(token);

        assertThat(context.getIdUsuario()).isEqualTo(42L);
        assertThat(context.getIdUsuario()).isInstanceOf(Long.class);
        assertThat(context.getCorreo()).isEqualTo("user@fintuto.com");
        assertThat(context.getRol()).isEqualTo(UserRole.ESTUDIANTE);
        assertThat(context.getPlan()).isEqualTo(SubscriptionPlan.FREE);
        assertThat(provider.isValid(token)).isTrue();
    }

    @Test
    void tokenValidoSinPlanEsAceptado() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("user@fintuto.com")
                .claim("idUsuario", 7)
                .claim("rol", UserRole.ESTUDIANTE.name())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();

        UserContext context = new JwtTokenProvider(SECRET, 60).parseToken(token);

        assertThat(context.getIdUsuario()).isEqualTo(7L);
        assertThat(context.getRol()).isEqualTo(UserRole.ESTUDIANTE);
        assertThat(context.getPlan()).isNull();
    }

    @Test
    void tokenExpiradoEsRechazado() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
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

        assertThat(provider.isValid(expiredToken)).isFalse();
        assertThatThrownBy(() -> provider.parseToken(expiredToken))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void tokenMalformadoEsRechazado() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);

        assertThat(provider.isValid("esto-no-es-un-jwt")).isFalse();
        assertThatThrownBy(() -> provider.parseToken("esto-no-es-un-jwt"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void tokenConFirmaAlteradaEsRechazado() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
        String token = provider.generateToken(7L, "a@b.com", UserRole.SOPORTE, SubscriptionPlan.FREE);
        String altered = token.substring(0, token.length() - 2) + "xx";

        assertThat(provider.isValid(altered)).isFalse();
        assertThatThrownBy(() -> provider.parseToken(altered))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void tokenFirmadoConOtraClaveEsRechazado() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
        JwtTokenProvider other = new JwtTokenProvider(OTHER_SECRET, 60);

        String otherToken = other.generateToken(9L, "x@y.com", UserRole.PROFESOR, SubscriptionPlan.PREMIUM);

        assertThat(provider.isValid(otherToken)).isFalse();
    }

    @Test
    void tokenSinRolEsRechazado() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("user@fintuto.com")
                .claim("idUsuario", 1)
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();

        assertThatThrownBy(() -> new JwtTokenProvider(SECRET, 60).parseToken(token))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void tokenSinSubjectEsRechazado() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .claim("idUsuario", 1)
                .claim("rol", UserRole.ESTUDIANTE.name())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();

        assertThatThrownBy(() -> new JwtTokenProvider(SECRET, 60).parseToken(token))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void claimIdUsuarioNoNumericoEsRechazado() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("user@fintuto.com")
                .claim("idUsuario", "abc")
                .claim("rol", UserRole.ESTUDIANTE.name())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();

        assertThatThrownBy(() -> new JwtTokenProvider(SECRET, 60).parseToken(token))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void claimIdUsuarioAusenteEsRechazado() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("user@fintuto.com")
                .claim("rol", UserRole.ESTUDIANTE.name())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();

        assertThatThrownBy(() -> new JwtTokenProvider(SECRET, 60).parseToken(token))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void secretCortoLanzaIllegalArgumentException() {
        assertThatThrownBy(() -> new JwtTokenProvider("corto", 60))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 bytes");
    }
}
