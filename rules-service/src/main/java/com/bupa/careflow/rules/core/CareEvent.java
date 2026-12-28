package com.bupa.careflow.rules.core;

import java.time.LocalDate;

/** An event as care-core sends it. rules-service never sees a name. */
public record CareEvent(
        Long id,
        Long patientId,
        String type,
        String status,
        LocalDate eventDate,
        Long relatedEventId) {

    public boolean isVisit() {
        return "APPOINTMENT".equals(type) || "CONSULTATION".equals(type);
    }

    public boolean hasStatus(String wanted) {
        return wanted.equals(status);
    }
}
