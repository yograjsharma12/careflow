package com.bupa.careflow.auth.login;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginLimiterTest {

    private static final Instant START = Instant.parse("2027-01-14T09:00:00Z");

    private final Clock clock = mock(Clock.class);
    private final LoginLimiter limiter = new LoginLimiter(clock);

    LoginLimiterTest() {
        when(clock.instant()).thenReturn(START);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    @Test
    void blocksOneEmailAfterFiveWrongPasswords() {
        fail("anita@careflow.demo", 4);
        assertThatCode(() -> limiter.requireAllowed("anita@careflow.demo")).doesNotThrowAnyException();

        fail("ANITA@careflow.demo", 1);
        assertThatThrownBy(() -> limiter.requireAllowed("anita@careflow.demo"))
                .isInstanceOf(TooManyAttemptsException.class);
        assertThatCode(() -> limiter.requireAllowed("meera@careflow.demo")).doesNotThrowAnyException();
    }

    @Test
    void allowsTheEmailAgainAfterTheWait() {
        fail("anita@careflow.demo", 5);
        when(clock.instant()).thenReturn(START.plus(LoginLimiter.WAIT).plus(Duration.ofSeconds(1)));

        assertThatCode(() -> limiter.requireAllowed("anita@careflow.demo")).doesNotThrowAnyException();
    }

    @Test
    void aCorrectPasswordClearsTheCount() {
        fail("anita@careflow.demo", 4);
        limiter.succeeded("anita@careflow.demo");
        fail("anita@careflow.demo", 4);

        assertThatCode(() -> limiter.requireAllowed("anita@careflow.demo")).doesNotThrowAnyException();
    }

    private void fail(String email, int times) {
        for (int i = 0; i < times; i++) {
            limiter.failed(email);
        }
    }
}
