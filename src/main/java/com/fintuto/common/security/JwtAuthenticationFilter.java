package com.fintuto.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintuto.common.constants.HeaderConstants;
import com.fintuto.common.dto.ErrorResponse;
import com.fintuto.common.exception.UnauthorizedException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Filtro de autenticacion JWT stateless (LC-02, RNF06, HU-MVP-02).
 *
 * <p>Regla: exige JWT valido en toda peticion, excepto endpoints publicos explicitos
 * (login, registro, recuperacion de contrasena, landing page, health, documentacion OpenAPI).
 * Criterio transversal MVP: "Los flujos requieren autenticacion salvo registro e inicio de sesion."</p>
 *
 * <p>Seguridad (CU03 3.A): ante cualquier falla de autenticacion responde 401 con mensaje generico,
 * sin revelar si el token estaba ausente, malformado, expirado o con firma invalida.</p>
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final List<String> DEFAULT_PUBLIC_PATHS = List.of(
            "/actuator/health",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/recover-password",
            "/api/v1/public/**"
    );

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;
    private final List<String> publicPaths;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this(jwtTokenProvider, objectMapper.copy().findAndRegisterModules(), DEFAULT_PUBLIC_PATHS);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        for (String pattern : publicPaths) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader(HeaderConstants.AUTHORIZATION_HEADER);
            if (header == null || !header.startsWith(HeaderConstants.BEARER_PREFIX)) {
                writeUnauthorized(response, request);
                return;
            }
            String token = header.substring(HeaderConstants.BEARER_PREFIX.length()).trim();
            if (token.isEmpty()) {
                writeUnauthorized(response, request);
                return;
            }
            UserContext context = jwtTokenProvider.parseToken(token);
            UserContextHolder.set(context);
            filterChain.doFilter(request, response);
        } catch (UnauthorizedException ex) {
            // Mensaje generico deliberado (CU03 3.A): no exponer detalle del fallo.
            writeUnauthorized(response, request);
        } finally {
            UserContextHolder.clear();
        }
    }

    private void writeUnauthorized(HttpServletResponse response, HttpServletRequest request) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ErrorResponse body = ErrorResponse.of(401, "UNAUTHORIZED", UnauthorizedException.DEFAULT_MESSAGE, request.getRequestURI());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
