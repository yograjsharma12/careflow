package com.bupa.careflow.core.brief.ai;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Calls ai-service. */
@FeignClient(name = "ai-service", configuration = AiClientConfig.class)
public interface AiClient {

    @PostMapping("/internal/brief")
    AiBrief write(@RequestBody AiRequest request);
}
