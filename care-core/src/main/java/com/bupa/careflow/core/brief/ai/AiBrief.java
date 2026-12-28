package com.bupa.careflow.core.brief.ai;

import java.util.List;
import java.util.stream.Stream;

/** The answer from ai-service. Do not trust it until BriefService has checked it. */
public record AiBrief(
        String provider,
        List<Statement> whatHappened,
        List<Statement> pending,
        List<Statement> missing,
        List<Statement> nextSteps) {

    public record Statement(String text, List<Long> sourceEventIds) {
    }

    public Stream<Statement> allStatements() {
        return Stream.of(whatHappened, pending, missing, nextSteps).flatMap(List::stream);
    }
}
