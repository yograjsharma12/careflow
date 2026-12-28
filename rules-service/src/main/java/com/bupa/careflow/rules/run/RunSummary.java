package com.bupa.careflow.rules.run;

/** What one run did. */
public record RunSummary(int eventsChecked, int problemsFound, int newGaps, int alreadyKnown, int alreadyFixed) {
}
