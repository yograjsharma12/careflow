package com.bupa.careflow.rules;

import com.bupa.careflow.rules.core.CareEvent;
import com.bupa.careflow.rules.core.ProblemReport;
import com.bupa.careflow.rules.rule.MissedAppointmentRule;
import com.bupa.careflow.rules.rule.PendingReferralRule;
import com.bupa.careflow.rules.rule.UnreviewedResultRule;
import com.bupa.careflow.rules.run.RuleEngine;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RuleEngineTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 20);
    private static final Map<String, Integer> LIMITS =
            Map.of("MISSED_APPOINTMENT", 0, "PENDING_REFERRAL", 7, "UNREVIEWED_RESULT", 5);

    private final RuleEngine engine = new RuleEngine(
            List.of(new MissedAppointmentRule(), new PendingReferralRule(), new UnreviewedResultRule()));

    @Test
    void raviHasThreeProblems() {
        assertThat(problems(
                event(1, "CONSULTATION", "COMPLETED", 3, null),
                event(2, "REFERRAL", "NOT_BOOKED", 3, 1L),
                event(3, "TEST", "RESULT_AVAILABLE", 8, 1L),
                event(4, "PHARMACY", "COMPLETED", 7, 1L),
                event(5, "APPOINTMENT", "MISSED", 14, 1L)))
                .containsExactlyInAnyOrder(
                        new ProblemReport("PENDING_REFERRAL", 2L),
                        new ProblemReport("UNREVIEWED_RESULT", 3L),
                        new ProblemReport("MISSED_APPOINTMENT", 5L));
    }

    @Test
    void meeraHasNoProblems() {
        assertThat(problems(
                event(6, "CONSULTATION", "COMPLETED", 2, null),
                event(7, "REFERRAL", "BOOKED", 2, 6L),
                event(8, "TEST", "RESULT_AVAILABLE", 6, 6L),
                event(9, "CONSULTATION", "COMPLETED", 8, 8L),
                event(10, "APPOINTMENT", "COMPLETED", 9, 7L)))
                .isEmpty();
    }

    @Test
    void aReferralIsLateOnlyAfterTheLimit() {
        assertThat(problems(event(1, "REFERRAL", "NOT_BOOKED", 13, null))).isEmpty();  // exactly 7 days
        assertThat(problems(event(1, "REFERRAL", "NOT_BOOKED", 12, null))).hasSize(1); // 8 days
    }

    @Test
    void aBookedVisitIsMissedOnceItsDateHasPassed() {
        assertThat(problems(event(1, "APPOINTMENT", "BOOKED", 20, null))).isEmpty();  // today
        assertThat(problems(event(1, "APPOINTMENT", "BOOKED", 19, null))).hasSize(1); // yesterday
    }

    @Test
    void aReplacementMeansTheVisitIsNoLongerAProblem() {
        assertThat(problems(
                event(1, "APPOINTMENT", "MISSED", 14, null),
                event(2, "APPOINTMENT", "BOOKED", 25, 1L)))
                .isEmpty();
    }

    @Test
    void anotherPatientsConsultationDoesNotCount() {
        CareEvent result = event(1, "TEST", "RESULT_AVAILABLE", 8, null);
        CareEvent someoneElse = new CareEvent(2L, 2L, "CONSULTATION", "COMPLETED", LocalDate.of(2027, 1, 10), null);

        assertThat(problems(result, someoneElse)).hasSize(1);
    }

    private List<ProblemReport> problems(CareEvent... events) {
        return engine.findProblems(List.of(events), LIMITS, TODAY);
    }

    private static CareEvent event(long id, String type, String status, int day, Long relatedId) {
        return new CareEvent(id, 1L, type, status, LocalDate.of(2027, 1, day), relatedId);
    }
}
