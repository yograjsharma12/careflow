package com.bupa.careflow.rules.run;

import com.bupa.careflow.rules.config.RuleConfig;
import com.bupa.careflow.rules.config.RuleConfigRepository;
import com.bupa.careflow.rules.core.CareEvent;
import com.bupa.careflow.rules.core.CoreClient;
import com.bupa.careflow.rules.core.ProblemReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * One full run: read the limits, get the events, find the problems, report each one.
 * It is safe to run again at any time, because care-core ignores a gap it already has.
 */
@Service
public class RuleRunService {

    private static final Logger log = LoggerFactory.getLogger(RuleRunService.class);

    private final RuleConfigRepository configs;
    private final CoreClient coreClient;
    private final RuleEngine ruleEngine;
    private final Clock clock;

    public RuleRunService(RuleConfigRepository configs, CoreClient coreClient, RuleEngine ruleEngine, Clock clock) {
        this.configs = configs;
        this.coreClient = coreClient;
        this.ruleEngine = ruleEngine;
        this.clock = clock;
    }

    public RunSummary run() {
        Map<String, Integer> limits = configs.findByActiveTrue().stream()
                .collect(Collectors.toMap(RuleConfig::getRuleCode, RuleConfig::getLimitDays));
        List<CareEvent> events = coreClient.events();
        List<ProblemReport> problems = ruleEngine.findProblems(events, limits, LocalDate.now(clock));

        int created = 0;
        int known = 0;
        int fixed = 0;
        for (ProblemReport problem : problems) {
            String result = coreClient.report(problem).result();
            switch (result) {
                case "CREATED" -> created++;
                case "ALREADY_KNOWN" -> known++;
                case "ALREADY_FIXED" -> fixed++;
                default -> throw new IllegalStateException("Unknown answer from care-core: " + result);
            }
        }

        RunSummary summary = new RunSummary(events.size(), problems.size(), created, known, fixed);
        log.info("Rules finished: {}", summary);
        return summary;
    }
}
