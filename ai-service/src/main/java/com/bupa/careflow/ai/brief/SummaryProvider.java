package com.bupa.careflow.ai.brief;

import com.bupa.careflow.ai.brief.dto.Brief;
import com.bupa.careflow.ai.brief.dto.BriefRequest;

/**
 * Writes the brief. To use a real model, add one class that implements this
 * and change the careflow.ai-provider setting. Nothing else changes.
 */
public interface SummaryProvider {

    Brief write(BriefRequest request);
}
