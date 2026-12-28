package com.bupa.careflow.auth.token;

import com.bupa.careflow.auth.user.AppUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Creates the signed token. Anyone can read a token, so no medical data goes in it. */
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final Duration lifetime;

    public TokenService(JwtEncoder jwtEncoder, @Value("${careflow.token-minutes}") long minutes) {
        this.jwtEncoder = jwtEncoder;
        this.lifetime = Duration.ofMinutes(minutes);
    }

    public String create(AppUser user) {
        // The real time, not the demo date, or every token would be out of date.
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("name", user.getName())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(lifetime));
        if (user.getPatientId() != null) {
            claims.claim("patientId", user.getPatientId());
        }
        return jwtEncoder.encode(JwtEncoderParameters.from(claims.build())).getTokenValue();
    }

    public long lifetimeInSeconds() {
        return lifetime.toSeconds();
    }
}
