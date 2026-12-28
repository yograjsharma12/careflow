package com.bupa.careflow.auth.login;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Stops password guessing: after 5 wrong passwords for one email, that email must wait 15 minutes.
 * The counts are kept in memory, so they are lost on a restart and not shared between copies.
 */
@Component
public class LoginLimiter {

    static final int MAX_FAILURES = 5;
    static final Duration WAIT = Duration.ofMinutes(15);

    private final Map<String, Failures> failuresByEmail = new HashMap<>();
    private final Clock clock;

    @Autowired
    public LoginLimiter() {
        this(Clock.systemUTC());
    }

    LoginLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized void requireAllowed(String email) {
        forgetOldFailures();
        Failures failures = failuresByEmail.get(key(email));
        if (failures != null && failures.count() >= MAX_FAILURES) {
            throw new TooManyAttemptsException();
        }
    }

    public synchronized void failed(String email) {
        failuresByEmail.merge(key(email), new Failures(1, clock.instant()),
                (old, latest) -> new Failures(old.count() + 1, latest.last()));
    }

    public synchronized void succeeded(String email) {
        failuresByEmail.remove(key(email));
    }

    private void forgetOldFailures() {
        Instant limit = clock.instant().minus(WAIT);
        failuresByEmail.values().removeIf(failures -> failures.last().isBefore(limit));
    }

    /** MySQL finds an email whatever its upper or lower case, so we count them as one too. */
    private static String key(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private record Failures(int count, Instant last) {
    }
}
