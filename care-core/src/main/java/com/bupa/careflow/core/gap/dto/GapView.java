package com.bupa.careflow.core.gap.dto;

import com.bupa.careflow.core.gap.CareGap;
import com.bupa.careflow.core.gap.GapStatus;
import com.bupa.careflow.core.gap.RuleCode;

import java.time.LocalDate;

public record GapView(
        Long id,
        Long eventId,
        RuleCode ruleCode,
        GapStatus status,
        LocalDate openedOn,
        LocalDate closedOn,
        String closeReason) {

    public static GapView from(CareGap gap) {
        return new GapView(gap.getId(), gap.getEventId(), gap.getRuleCode(), gap.getStatus(),
                gap.getOpenedOn(), gap.getClosedOn(), gap.getCloseReason());
    }
}
