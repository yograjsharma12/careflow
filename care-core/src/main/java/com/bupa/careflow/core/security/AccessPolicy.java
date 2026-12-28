package com.bupa.careflow.core.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Answers: may this user see this patient? */
@Component
public class AccessPolicy {

    /** A coordinator may see every patient. A patient may see only their own record. Otherwise 403. */
    public void requireCanView(Jwt user, Long patientId) {
        boolean isCoordinator = "COORDINATOR".equals(user.getClaimAsString("role"));
        if (!isCoordinator && !ownPatientId(user).equals(patientId)) {
            throw new AccessDeniedException("This record belongs to another patient");
        }
    }

    /** The id comes from the signed token, never from what the browser sends. */
    public Long ownPatientId(Jwt user) {
        Number patientId = user.getClaim("patientId");
        if (patientId == null) {
            throw new AccessDeniedException("This user is not a patient");
        }
        return patientId.longValue();
    }
}
