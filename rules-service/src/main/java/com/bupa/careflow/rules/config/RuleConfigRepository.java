package com.bupa.careflow.rules.config;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RuleConfigRepository extends JpaRepository<RuleConfig, Long> {

    List<RuleConfig> findByActiveTrue();
}
