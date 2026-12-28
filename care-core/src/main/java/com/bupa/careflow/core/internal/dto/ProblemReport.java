package com.bupa.careflow.core.internal.dto;

import com.bupa.careflow.core.gap.RuleCode;
import jakarta.validation.constraints.NotNull;

public record ProblemReport(@NotNull RuleCode ruleCode, @NotNull Long eventId) {
}
