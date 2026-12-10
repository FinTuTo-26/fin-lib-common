package com.fintuto.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintuto.common.exception.GlobalExceptionHandler;
import com.fintuto.common.security.JwtAuthenticationFilter;
import com.fintuto.common.security.JwtTokenProvider;
import com.fintuto.common.security.RbacInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Auto-configuracion base reutilizable por microservicios FinTuTo (LC-05).
 *
 * <p>Expone beans de seguridad/contexto solo si el consumidor no define los suyos
 * ({@code @ConditionalOnMissingBean}), para no romper configuraciones propias de cada microservicio.
 * Registra {@link RbacInterceptor} como {@link WebMvcConfigurer} separado; no define reglas de
 * seguridad HTTP propias ni esquema OpenAPI, de modo que no interfiere con Swagger/OpenAPI (RNF14).</p>
 *
 * <p>Nota: {@link JwtAuthenticationFilter} se expone como bean. Spring Boot puede registrarlo
 * automaticamente como filtro servlet; sus rutas publicas por defecto excluyen health, OpenAPI,
 * login/registro/recuperacion y landing publica. Un microservicio puede sobrescribir el bean.</p>
 */
@AutoConfiguration
public class CommonAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtTokenProvider jwtTokenProvider(
            @Value("${fintuto.security.jwt.secret:${JWT_SECRET:change-me-change-me-change-me-32b}}") String secret,
            @Value("${fintuto.security.jwt.expiration-minutes:${JWT_EXPIRATION_MINUTES:60}}") long expirationMinutes) {
        return new JwtTokenProvider(secret, expirationMinutes);
    }

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public RbacInterceptor rbacInterceptor() {
        return new RbacInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean(name = "fintutoRbacWebMvcConfigurer")
    public WebMvcConfigurer fintutoRbacWebMvcConfigurer(RbacInterceptor rbacInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(rbacInterceptor);
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        return new JwtAuthenticationFilter(jwtTokenProvider, objectMapper);
    }
}
