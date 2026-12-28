package com.bupa.careflow.core.brief.ai;

import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.EventType;
import com.bupa.careflow.core.gap.CareGap;
import com.bupa.careflow.core.gap.RuleCode;

import java.time.LocalDate;
import java.util.List;

/**
 * Everything that leaves care-core for the AI. The patient is only a code, such as P1.
 * Descriptions are left out too, because free text could contain a name.
 */
public record AiRequest(String patientCode, List<Event> events, List<Gap> openGaps) {

    public record Event(Long id, EventType type, EventStatus status, LocalDate date) {
    }

    public record Gap(RuleCode ruleCode, Long eventId) {
    }

    public static AiRequest from(String patientCode, List<CareEvent> events, List<CareGap> openGaps) {
        return new AiRequest(
                patientCode,
                events.stream()
                        .map(event -> new Event(event.getId(), event.getType(), event.getStatus(), event.getEventDate()))
                        .toList(),
                openGaps.stream()
                        .map(gap -> new Gap(gap.getRuleCode(), gap.getEventId()))
                        .toList());
    }
}
