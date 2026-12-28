package com.bupa.careflow.core.internal.dto;

import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.EventType;

import java.time.LocalDate;

/** Only what the rules need. No name, no description, no doctor. */
public record EventForRules(
        Long id,
        Long patientId,
        EventType type,
        EventStatus status,
        LocalDate eventDate,
        Long relatedEventId) {

    public static EventForRules from(CareEvent event) {
        return new EventForRules(event.getId(), event.getPatientId(), event.getType(), event.getStatus(),
                event.getEventDate(), event.getRelatedEventId());
    }
}
