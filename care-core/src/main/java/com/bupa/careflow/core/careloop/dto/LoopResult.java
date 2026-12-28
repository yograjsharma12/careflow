package com.bupa.careflow.core.careloop.dto;

import java.util.List;

/** What happened after a change: which gaps closed, and how many are still open. */
public record LoopResult(Long patientId, List<Long> closedGapIds, long openGaps) {
}
