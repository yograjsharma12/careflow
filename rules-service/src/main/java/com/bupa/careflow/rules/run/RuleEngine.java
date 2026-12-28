package com.bupa.careflow.rules.run;

import com.bupa.careflow.rules.core.CareEvent;
import com.bupa.careflow.rules.core.ProblemReport;
import com.bupa.careflow.rules.rule.GapRule;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Runs the rules on the events. It calls no database and no other service, so it is easy to test. */
@Component
public class RuleEngine {

    private final Map<String, GapRule> rulesByCode;

    /** Spring passes in every class that implements GapRule. */
    public RuleEngine(List<GapRule> rules) {
        this.rulesByCode = rules.stream().collect(Collectors.toMap(GapRule::code, rule -> rule));
    }

    /** @param limits rule code to day limit, for the active rules only */
    public List<ProblemReport> findProblems(List<CareEvent> events, Map<String, Integer> limits, LocalDate today) {
        Map<Long, List<CareEvent>> eventsByPatient = events.stream()
                .collect(Collectors.groupingBy(CareEvent::patientId));

        List<ProblemReport> problems = new ArrayList<>();
        for (CareEvent event : events) {
            List<CareEvent> patientEvents = eventsByPatient.get(event.patientId());
            limits.forEach((code, limitDays) -> {
                if (rule(code).isProblem(event, patientEvents, limitDays, today)) {
                    problems.add(new ProblemReport(code, event.id()));
                }
            });
        }
        return problems;
    }

    private GapRule rule(String code) {
        GapRule rule = rulesByCode.get(code);
        if (rule == null) {
            throw new IllegalStateException("rule_config has " + code + ", but no class implements it");
        }
        return rule;
    }
}
