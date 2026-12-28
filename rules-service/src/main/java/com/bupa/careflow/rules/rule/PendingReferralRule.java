package com.bupa.careflow.rules.rule;

import com.bupa.careflow.rules.core.CareEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** A referral that nobody has booked. */
@Component
public class PendingReferralRule implements GapRule {

    @Override
    public String code() {
        return "PENDING_REFERRAL";
    }

    @Override
    public boolean isProblem(CareEvent event, List<CareEvent> patientEvents, int limitDays, LocalDate today) {
        return "REFERRAL".equals(event.type())
                && event.hasStatus("NOT_BOOKED")
                && isOlderThan(event, limitDays, today);
    }
}
