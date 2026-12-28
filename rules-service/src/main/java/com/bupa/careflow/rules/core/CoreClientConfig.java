package com.bupa.careflow.rules.core;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/** Adds the internal key to every call. No @Configuration here, so only CoreClient uses it. */
public class CoreClientConfig {

    @Bean
    public RequestInterceptor internalKey(@Value("${careflow.internal-key}") String key) {
        return request -> request.header("X-Internal-Key", key);
    }
}
