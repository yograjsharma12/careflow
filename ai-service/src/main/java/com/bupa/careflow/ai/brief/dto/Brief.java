package com.bupa.careflow.ai.brief.dto;

import java.util.List;

/** Four short lists. Every statement names the events it is based on. */
public record Brief(
        String provider,
        List<Statement> whatHappened,
        List<Statement> pending,
        List<Statement> missing,
        List<Statement> nextSteps) {

    public record Statement(String text, List<Long> sourceEventIds) {
    }
}
