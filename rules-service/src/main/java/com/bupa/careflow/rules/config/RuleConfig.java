package com.bupa.careflow.rules.config;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The day limit of one rule. Stored in a table, so it can change without changing the code. */
@Entity
@Table(name = "rule_config")
public class RuleConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ruleCode;

    private int limitDays;

    private boolean active;

    /** Needed by JPA. */
    protected RuleConfig() {
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public int getLimitDays() {
        return limitDays;
    }
}
