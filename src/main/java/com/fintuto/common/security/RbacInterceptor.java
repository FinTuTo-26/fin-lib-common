package com.fintuto.common.security;

import com.fintuto.common.enums.UserRole;
import com.fintuto.common.exception.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Interceptor RBAC que valida la anotacion {@link RequireRole} en controladores (LC-03).
 * Soporta multiples roles por endpoint y los 4 roles del sistema.
 */
public class RbacInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RequireRole methodRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        RequireRole classRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        RequireRole required = methodRole != null ? methodRole : classRole;
        if (required == null) {
            return true;
        }
        UserContext context = UserContextHolder.getRequired();
        Set<UserRole> allowed = new HashSet<>(Arrays.asList(required.value()));
        if (!allowed.contains(context.getRol())) {
            throw new ForbiddenException("No tienes permisos para realizar esta accion.");
        }
        return true;
    }
}
