package com.bupa.careflow.core.careevent.dto;

import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.EventType;

import java.time.LocalDate;

public record TimelineEvent(
        Long id,
        EventType type,
        EventStatus status,
        String description,
        String source,
        String doctorName,
        LocalDate eventDate,
        Long relatedEventId) {

    public static TimelineEvent from(CareEvent event) {
        return new TimelineEvent(
                event.getId(),
                event.getType(),
                event.getStatus(),
                event.getDescription(),
                event.getSource(),
                event.getDoctorName(),
                event.getEventDate(),
                event.getRelatedEventId());
    }
}
