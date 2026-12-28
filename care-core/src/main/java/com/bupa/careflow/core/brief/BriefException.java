package com.bupa.careflow.core.brief;

import org.springframework.http.HttpStatus;

/** The brief cannot be shown. Nothing else in CareFlow is affected. */
public class BriefException extends RuntimeException {

    private final HttpStatus status;

    private BriefException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    static BriefException unavailable(Throwable cause) {
        return new BriefException(HttpStatus.SERVICE_UNAVAILABLE, "The brief is not available. Try again.", cause);
    }

    static BriefException rejected(String why) {
        return new BriefException(HttpStatus.BAD_GATEWAY, "The brief was rejected. " + why, null);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
