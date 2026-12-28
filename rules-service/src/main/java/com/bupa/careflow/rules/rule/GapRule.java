package com.bupa.careflow.rules.rule;

import com.bupa.careflow.rules.core.CareEvent;

import java.time.LocalDate;
import java.util.List;

/** One rule. To add a rule, write one new class and add one row to rule_config. */
public interface GapRule {

    /** Must match rule_code in the rule_config table. */
    String code();

    /**
     * @param event         the event to check
     * @param patientEvents all events of the same patient
     * @param limitDays     a problem when more than this many days have passed
     */
    boolean isProblem(CareEvent event, List<CareEvent> patientEvents, int limitDays, LocalDate today);

    default boolean isOlderThan(CareEvent event, int limitDays, LocalDate today) {
        return event.eventDate().plusDays(limitDays).isBefore(today);
    }
}
