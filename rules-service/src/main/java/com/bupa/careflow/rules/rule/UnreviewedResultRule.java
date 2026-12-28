package com.bupa.careflow.rules.rule;

import com.bupa.careflow.rules.core.CareEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** A test result with no consultation since it arrived. */
@Component
public class UnreviewedResultRule implements GapRule {

    @Override
    public String code() {
        return "UNREVIEWED_RESULT";
    }

    @Override
    public boolean isProblem(CareEvent event, List<CareEvent> patientEvents, int limitDays, LocalDate today) {
        boolean resultArrived = "TEST".equals(event.type()) && event.hasStatus("RESULT_AVAILABLE");
        boolean reviewed = patientEvents.stream().anyMatch(other ->
                "CONSULTATION".equals(other.type())
                        && other.hasStatus("COMPLETED")
                        && !other.eventDate().isBefore(event.eventDate()));

        return resultArrived && !reviewed && isOlderThan(event, limitDays, today);
    }
}
