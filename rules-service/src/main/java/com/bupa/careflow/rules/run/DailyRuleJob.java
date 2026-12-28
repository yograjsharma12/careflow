package com.bupa.careflow.rules.run;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** A late referral sends no signal, so we must check every day. */
@Component
public class DailyRuleJob {

    private final RuleRunService ruleRunService;

    public DailyRuleJob(RuleRunService ruleRunService) {
        this.ruleRunService = ruleRunService;
    }

    @Scheduled(cron = "${careflow.daily-run}")
    public void run() {
        ruleRunService.run();
    }
}
