package com.bupa.careflow.rules.run;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** The "Run rules" button. */
@RestController
public class RuleController {

    private final RuleRunService ruleRunService;

    public RuleController(RuleRunService ruleRunService) {
        this.ruleRunService = ruleRunService;
    }

    @PostMapping("/api/rules/run")
    public RunSummary run() {
        return ruleRunService.run();
    }
}
