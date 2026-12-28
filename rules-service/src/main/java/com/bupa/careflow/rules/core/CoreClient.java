package com.bupa.careflow.rules.core;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** Calls care-core. Feign writes the code, and Eureka supplies the address. */
@FeignClient(name = "care-core", configuration = CoreClientConfig.class)
public interface CoreClient {

    @GetMapping("/internal/events")
    List<CareEvent> events();

    @PostMapping("/internal/gaps")
    ProblemAnswer report(@RequestBody ProblemReport report);
}
