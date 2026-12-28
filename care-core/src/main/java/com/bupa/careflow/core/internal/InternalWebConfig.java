package com.bupa.careflow.core.internal;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Puts the key check in front of everything under /internal. */
@Configuration
public class InternalWebConfig implements WebMvcConfigurer {

    private final InternalKeyInterceptor internalKeyInterceptor;

    public InternalWebConfig(InternalKeyInterceptor internalKeyInterceptor) {
        this.internalKeyInterceptor = internalKeyInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(internalKeyInterceptor).addPathPatterns("/internal/**");
    }
}
