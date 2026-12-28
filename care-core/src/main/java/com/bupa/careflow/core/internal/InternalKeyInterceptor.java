package com.bupa.careflow.core.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Refuses a call to /internal that does not carry the right key. */
@Component
public class InternalKeyInterceptor implements HandlerInterceptor {

    private static final String HEADER = "X-Internal-Key";

    private final byte[] expectedKey;

    public InternalKeyInterceptor(@Value("${careflow.internal-key}") String expectedKey) {
        this.expectedKey = expectedKey.getBytes(StandardCharsets.UTF_8);
    }

    /** Runs before the controller. Returning false stops the request. */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String key = request.getHeader(HEADER);
        // isEqual does not stop at the first wrong letter, so its timing gives nothing away.
        if (key != null && MessageDigest.isEqual(expectedKey, key.getBytes(StandardCharsets.UTF_8))) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
