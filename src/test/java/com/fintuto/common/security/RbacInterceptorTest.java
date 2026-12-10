package com.fintuto.common.security;

import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;
import com.fintuto.common.exception.ForbiddenException;
import com.fintuto.common.exception.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RbacInterceptorTest {

    private final RbacInterceptor interceptor = new RbacInterceptor();

    @AfterEach
    void cleanup() {
        UserContextHolder.clear();
    }

    static class TestController {
        @RequireRole({UserRole.ADMINISTRADOR, UserRole.SOPORTE})
        public void adminOrSoporte() { }

        @RequireRole(UserRole.ESTUDIANTE)
        public void soloEstudiante() { }

        @RequireRole(UserRole.PROFESOR)
        public void soloProfesor() { }

        public void open() { }
    }

    @RequireRole(UserRole.ADMINISTRADOR)
    static class AdminController {
        public void inherited() { }
    }

    @Test
    void permiteAccesoARolAutorizado() throws Exception {
        UserContextHolder.set(new UserContext(1L, "admin@fintuto.com", UserRole.ADMINISTRADOR, SubscriptionPlan.PREMIUM));
        HandlerMethod handler = handler(TestController.class, "adminOrSoporte");

        boolean allowed = interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler);

        assertThat(allowed).isTrue();
    }

    @Test
    void permiteAccesoCuandoRolEstaEntreMultiplesPermitidos() throws Exception {
        UserContextHolder.set(new UserContext(2L, "soporte@fintuto.com", UserRole.SOPORTE, SubscriptionPlan.FREE));
        HandlerMethod handler = handler(TestController.class, "adminOrSoporte");

        assertThat(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler)).isTrue();
    }

    @Test
    void permiteAccesoAProfesor() throws Exception {
        UserContextHolder.set(new UserContext(3L, "prof@fintuto.com", UserRole.PROFESOR, SubscriptionPlan.FREE));
        HandlerMethod handler = handler(TestController.class, "soloProfesor");

        assertThat(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler)).isTrue();
    }

    @Test
    void permiteAccesoAEstudiante() throws Exception {
        UserContextHolder.set(new UserContext(4L, "est@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.FREE));
        HandlerMethod handler = handler(TestController.class, "soloEstudiante");

        assertThat(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler)).isTrue();
    }

    @Test
    void lanzaForbiddenParaRolNoAutorizado() throws Exception {
        UserContextHolder.set(new UserContext(2L, "student@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.FREE));
        HandlerMethod handler = handler(TestController.class, "adminOrSoporte");

        assertThatThrownBy(() -> interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler))
                .isInstanceOf(ForbiddenException.class)
                .satisfies(ex -> assertThat(((ForbiddenException) ex).getStatus().value()).isEqualTo(403));
    }

    @Test
    void sinAnotacionPermitePaso() throws Exception {
        HandlerMethod handler = handler(TestController.class, "open");

        boolean allowed = interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler);

        assertThat(allowed).isTrue();
    }

    @Test
    void anotacionEnClaseSeAplica() throws Exception {
        UserContextHolder.set(new UserContext(1L, "admin@fintuto.com", UserRole.ADMINISTRADOR, SubscriptionPlan.PREMIUM));
        HandlerMethod handler = handler(AdminController.class, "inherited");

        assertThat(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler)).isTrue();
    }

    @Test
    void sinContextoLanzaUnauthorized() throws Exception {
        HandlerMethod handler = handler(TestController.class, "adminOrSoporte");

        assertThatThrownBy(() -> interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler))
                .isInstanceOf(UnauthorizedException.class);
    }

    private HandlerMethod handler(Class<?> type, String methodName) throws Exception {
        Method method = type.getMethod(methodName);
        return new HandlerMethod(type.getDeclaredConstructor().newInstance(), method);
    }
}
