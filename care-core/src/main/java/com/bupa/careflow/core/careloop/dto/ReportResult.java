package com.bupa.careflow.core.careloop.dto;

/** The answer to a problem reported by rules-service. */
public enum ReportResult {
    /** A new gap and its task were saved. */
    CREATED,
    /** We already have this gap, open or closed. */
    ALREADY_KNOWN,
    /** Someone fixed the event before the report arrived. */
    ALREADY_FIXED
}
