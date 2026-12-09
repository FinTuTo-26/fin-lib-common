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
        public void adminOnly() { }

        public void open() { }
    }

    @Test
    void permiteAccesoARolAutorizado() throws Exception {
        UserContextHolder.set(new UserContext(1, "admin@fintuto.com", UserRole.ADMINISTRADOR, SubscriptionPlan.PREMIUM));
        HandlerMethod handler = handler("adminOnly");

        boolean allowed = interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler);

        assertThat(allowed).isTrue();
    }

    @Test
    void lanzaForbiddenParaRolNoAutorizado() throws Exception {
        UserContextHolder.set(new UserContext(2, "student@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.FREE));
        HandlerMethod handler = handler("adminOnly");

        assertThatThrownBy(() -> interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler))
                .isInstanceOf(ForbiddenException.class)
                .satisfies(ex -> assertThat(((ForbiddenException) ex).getStatus().value()).isEqualTo(403));
    }

    @Test
    void sinAnotacionPermitePaso() throws Exception {
        HandlerMethod handler = handler("open");

        boolean allowed = interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler);

        assertThat(allowed).isTrue();
    }

    @Test
    void sinContextoLanzaUnauthorized() throws Exception {
        HandlerMethod handler = handler("adminOnly");

        assertThatThrownBy(() -> interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler))
                .isInstanceOf(UnauthorizedException.class);
    }

    private HandlerMethod handler(String methodName) throws Exception {
        Method method = TestController.class.getMethod(methodName);
        return new HandlerMethod(new TestController(), method);
    }
}
