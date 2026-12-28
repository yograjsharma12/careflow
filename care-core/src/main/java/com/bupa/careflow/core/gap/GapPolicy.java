package com.bupa.careflow.core.gap;

import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.EventType;
import org.springframework.stereotype.Component;

import java.util.List;

/** Answers one question: has the missed thing been put right? It changes nothing. */
@Component
public class GapPolicy {

    /** @param events all events of the gap's patient */
    public boolean isFixed(CareGap gap, List<CareEvent> events) {
        return isFixed(gap.getRuleCode(), gap.getEventId(), events);
    }

    public boolean isFixed(RuleCode rule, Long eventId, List<CareEvent> events) {
        CareEvent missed = events.stream()
                .filter(event -> event.getId().equals(eventId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Event " + eventId + " is not in the list"));

        return switch (rule) {
            case PENDING_REFERRAL -> isBookedOrDone(missed);
            case MISSED_APPOINTMENT -> missed.getStatus() == EventStatus.COMPLETED
                    || events.stream().anyMatch(event -> replaces(event, missed));
            case UNREVIEWED_RESULT -> events.stream().anyMatch(event -> reviews(event, missed));
        };
    }

    /** A new visit that points back to the missed one. */
    private static boolean replaces(CareEvent event, CareEvent missed) {
        boolean isVisit = event.getType() == EventType.APPOINTMENT || event.getType() == EventType.CONSULTATION;
        return isVisit && missed.getId().equals(event.getRelatedEventId()) && isBookedOrDone(event);
    }

    /** A consultation that took place on or after the day the result arrived. */
    private static boolean reviews(CareEvent event, CareEvent result) {
        return event.getType() == EventType.CONSULTATION
                && event.getStatus() == EventStatus.COMPLETED
                && !event.getEventDate().isBefore(result.getEventDate());
    }

    private static boolean isBookedOrDone(CareEvent event) {
        return event.getStatus() == EventStatus.BOOKED || event.getStatus() == EventStatus.COMPLETED;
    }
}
