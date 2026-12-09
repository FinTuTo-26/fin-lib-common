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
 * Auto-configuracion de componentes comunes de FinTuTo.
 */
@AutoConfiguration
public class CommonAutoConfiguration implements WebMvcConfigurer {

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
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        return new JwtAuthenticationFilter(jwtTokenProvider, objectMapper);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rbacInterceptor());
    }
}
