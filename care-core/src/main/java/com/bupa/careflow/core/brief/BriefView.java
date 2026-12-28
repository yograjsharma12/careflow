package com.bupa.careflow.core.brief;

import com.bupa.careflow.core.brief.ai.AiBrief;

/** A checked brief, always shown with its label. */
public record BriefView(String label, AiBrief brief) {
}
