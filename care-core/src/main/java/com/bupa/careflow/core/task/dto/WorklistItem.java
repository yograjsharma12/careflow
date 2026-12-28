package com.bupa.careflow.core.task.dto;

import com.bupa.careflow.core.gap.RuleCode;

import java.time.LocalDate;

/** One line of the coordinator's worklist. */
public record WorklistItem(
        Long taskId,
        String title,
        Long patientId,
        String patientName,
        Long gapId,
        RuleCode ruleCode,
        LocalDate openedOn,
        String ownerName) {
}
