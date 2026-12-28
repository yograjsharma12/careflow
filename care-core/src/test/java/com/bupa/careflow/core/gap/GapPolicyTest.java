package com.bupa.careflow.core.gap;

import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.EventType;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static com.bupa.careflow.core.careevent.EventStatus.BOOKED;
import static com.bupa.careflow.core.careevent.EventStatus.COMPLETED;
import static com.bupa.careflow.core.careevent.EventStatus.MISSED;
import static com.bupa.careflow.core.careevent.EventStatus.NOT_BOOKED;
import static com.bupa.careflow.core.careevent.EventStatus.RESULT_AVAILABLE;
import static com.bupa.careflow.core.careevent.EventType.APPOINTMENT;
import static com.bupa.careflow.core.careevent.EventType.CONSULTATION;
import static com.bupa.careflow.core.careevent.EventType.REFERRAL;
import static com.bupa.careflow.core.careevent.EventType.TEST;
import static org.assertj.core.api.Assertions.assertThat;

class GapPolicyTest {

    private final GapPolicy policy = new GapPolicy();

    @Test
    void referralIsFixedOnceBooked() {
        assertThat(isFixed(RuleCode.PENDING_REFERRAL, event(1, REFERRAL, NOT_BOOKED, 3, null))).isFalse();
        assertThat(isFixed(RuleCode.PENDING_REFERRAL, event(1, REFERRAL, BOOKED, 3, null))).isTrue();
    }

    @Test
    void missedVisitNeedsAReplacementThatPointsToIt() {
        CareEvent missed = event(1, APPOINTMENT, MISSED, 14, null);

        assertThat(isFixed(RuleCode.MISSED_APPOINTMENT, missed, event(2, APPOINTMENT, BOOKED, 25, null))).isFalse();
        assertThat(isFixed(RuleCode.MISSED_APPOINTMENT, missed, event(2, APPOINTMENT, MISSED, 18, 1L))).isFalse();
        assertThat(isFixed(RuleCode.MISSED_APPOINTMENT, missed, event(2, APPOINTMENT, BOOKED, 25, 1L))).isTrue();
    }

    @Test
    void resultNeedsAConsultationThatTookPlaceSinceItArrived() {
        CareEvent result = event(1, TEST, RESULT_AVAILABLE, 8, null);

        assertThat(isFixed(RuleCode.UNREVIEWED_RESULT, result, event(2, CONSULTATION, COMPLETED, 7, null))).isFalse();
        assertThat(isFixed(RuleCode.UNREVIEWED_RESULT, result, event(2, CONSULTATION, BOOKED, 9, null))).isFalse();
        assertThat(isFixed(RuleCode.UNREVIEWED_RESULT, result, event(2, CONSULTATION, COMPLETED, 8, null))).isTrue();
    }

    private boolean isFixed(RuleCode rule, CareEvent... events) {
        return policy.isFixed(rule, 1L, List.of(events));
    }

    private static CareEvent event(long id, EventType type, EventStatus status, int day, Long relatedId) {
        CareEvent event = new CareEvent(1L, type, status, "x", "x", null, LocalDate.of(2027, 1, day), relatedId);
        ReflectionTestUtils.setField(event, "id", id);
        return event;
    }
}
