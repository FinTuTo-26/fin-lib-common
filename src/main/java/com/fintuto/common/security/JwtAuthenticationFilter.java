package com.fintuto.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintuto.common.constants.HeaderConstants;
import com.fintuto.common.dto.ErrorResponse;
import com.fintuto.common.exception.UnauthorizedException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Filtro de autenticacion JWT stateless. Carga y limpia el contexto de usuario por request.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final List<String> DEFAULT_PUBLIC_PATHS = List.of(
            "/actuator/health",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/recover-password"
    );

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;
    private final List<String> publicPaths;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this(jwtTokenProvider, objectMapper, DEFAULT_PUBLIC_PATHS);
    }

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper, List<String> publicPaths) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper.copy().findAndRegisterModules();
        this.publicPaths = publicPaths == null || publicPaths.isEmpty() ? DEFAULT_PUBLIC_PATHS : List.copyOf(publicPaths);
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
                writeUnauthorized(response, request, "No autorizado. Token invalido o expirado.");
                return;
            }
            String token = header.substring(HeaderConstants.BEARER_PREFIX.length()).trim();
            if (token.isEmpty()) {
                writeUnauthorized(response, request, "No autorizado. Token invalido o expirado.");
                return;
            }
            UserContext context = jwtTokenProvider.parseToken(token);
            UserContextHolder.set(context);
            filterChain.doFilter(request, response);
        } catch (UnauthorizedException ex) {
            writeUnauthorized(response, request, ex.getMessage());
        } finally {
            UserContextHolder.clear();
        }
    }

    private void writeUnauthorized(HttpServletResponse response, HttpServletRequest request, String message) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ErrorResponse body = ErrorResponse.of(401, "UNAUTHORIZED", message, request.getRequestURI());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
