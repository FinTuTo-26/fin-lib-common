package com.fintuto.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "0123456789ABCDEF0123456789ABCDEF";
    private final JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(provider, objectMapper);

    @AfterEach
    void cleanup() {
        UserContextHolder.clear();
    }

    @Test
    void loginEsPublico() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void registroEsPublico() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/register");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void recuperacionContrasenaEsPublica() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/recover-password");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void landingPublicaEsPublica() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/public/landing");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void rutaProtegidaSinHeaderResponde401Generico() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/core/lessons");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("\"errorCode\":\"UNAUTHORIZED\"");
        assertThat(response.getContentAsString()).contains("\"message\":\"No autorizado.\"");
        assertThat(response.getContentAsString()).doesNotContain("expirado");
        assertThat(response.getContentAsString()).doesNotContain("ausente");
    }

    @Test
    void tokenInvalidoResponde401Generico() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/core/lessons");
        request.addHeader("Authorization", "Bearer invalido");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("\"message\":\"No autorizado.\"");
    }

    @Test
    void tokenValidoPueblaContextoYSeLimpiaAlFinal() throws Exception {
        String token = provider.generateToken(15L, "user@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.PREMIUM);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/core/lessons");
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> {
            UserContext ctx = UserContextHolder.get();
            assertThat(ctx).isNotNull();
            assertThat(ctx.getIdUsuario()).isEqualTo(15L);
            assertThat(ctx.getCorreo()).isEqualTo("user@fintuto.com");
            assertThat(ctx.getRol()).isEqualTo(UserRole.ESTUDIANTE);
        };

        filter.doFilter(request, response, chain);

        assertThat(UserContextHolder.get()).isNull();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void contextoSeLimpiaAunqueElChainFalle() throws Exception {
        String token = provider.generateToken(15L, "user@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.PREMIUM);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/core/lessons");
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> { throw new RuntimeException("boom"); };

        try {
            filter.doFilter(request, response, chain);
        } catch (RuntimeException ignored) {
            // esperado
        }

        assertThat(UserContextHolder.get()).isNull();
    }
}
