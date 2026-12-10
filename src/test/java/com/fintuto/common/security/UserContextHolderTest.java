package com.fintuto.common.security;

import com.fintuto.common.enums.SubscriptionPlan;
import com.fintuto.common.enums.UserRole;
import com.fintuto.common.exception.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserContextHolderTest {

    @AfterEach
    void cleanup() {
        UserContextHolder.clear();
    }

    @Test
    void setYGetExponenContextoEnMismoHilo() {
        UserContext context = new UserContext(10, "u@fintuto.com", UserRole.ESTUDIANTE, SubscriptionPlan.FREE);

        UserContextHolder.set(context);

        assertThat(UserContextHolder.get()).isSameAs(context);
        assertThat(UserContextHolder.getRequired()).isSameAs(context);
        assertThat(UserContextHolder.getRequired().idUsuario()).isEqualTo(10);
    }

    @Test
    void clearLimpiaContexto() {
        UserContextHolder.set(new UserContext(1, "a@b.com", UserRole.ADMINISTRADOR, SubscriptionPlan.PREMIUM));

        UserContextHolder.clear();

        assertThat(UserContextHolder.get()).isNull();
    }

    @Test
    void getRequiredSinContextoLanzaUnauthorized() {
        assertThatThrownBy(UserContextHolder::getRequired)
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void contextoNoSeFiltraEntreHilos() throws Exception {
        UserContextHolder.set(new UserContext(99, "main@fintuto.com", UserRole.SOPORTE, SubscriptionPlan.FREE));
        AtomicReference<UserContext> seenInOtherThread = new AtomicReference<>();

        Thread other = new Thread(() -> seenInOtherThread.set(UserContextHolder.get()));
        other.start();
        other.join();

        assertThat(seenInOtherThread.get()).isNull();
        assertThat(UserContextHolder.get()).isNotNull();
        assertThat(UserContextHolder.get().idUsuario()).isEqualTo(99);
    }
}
