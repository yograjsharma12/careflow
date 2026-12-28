package com.bupa.careflow.core.brief.ai;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/** Adds the internal key to every call. No @Configuration here, so only AiClient uses it. */
public class AiClientConfig {

    @Bean
    public RequestInterceptor internalKey(@Value("${careflow.internal-key}") String key) {
        return request -> request.header("X-Internal-Key", key);
    }
}
