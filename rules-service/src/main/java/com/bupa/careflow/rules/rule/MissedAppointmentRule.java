package com.bupa.careflow.rules.rule;

import com.bupa.careflow.rules.core.CareEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** A visit that did not happen and has no replacement. */
@Component
public class MissedAppointmentRule implements GapRule {

    @Override
    public String code() {
        return "MISSED_APPOINTMENT";
    }

    @Override
    public boolean isProblem(CareEvent event, List<CareEvent> patientEvents, int limitDays, LocalDate today) {
        if (!event.isVisit()) {
            return false;
        }
        boolean missed = event.hasStatus("MISSED")
                || (event.hasStatus("BOOKED") && isOlderThan(event, limitDays, today));
        boolean replaced = patientEvents.stream().anyMatch(other ->
                other.isVisit()
                        && event.id().equals(other.relatedEventId())
                        && (other.hasStatus("BOOKED") || other.hasStatus("COMPLETED")));

        return missed && !replaced;
    }
}
