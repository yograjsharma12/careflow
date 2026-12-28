package com.bupa.careflow.core.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Which role may call which address. Anything not listed is refused. */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
                // CSRF attacks need a login cookie. We use a token in a header, and keep no session.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rules -> rules
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // Not open: InternalKeyInterceptor checks the key.
                        .requestMatchers("/internal/**").permitAll()
                        // AccessPolicy then checks whose timeline it is.
                        .requestMatchers(HttpMethod.GET, "/api/patients/*/timeline").authenticated()
                        .requestMatchers("/api/me/**").hasRole("PATIENT")
                        .requestMatchers("/api/**").hasRole("COORDINATOR")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(server -> server.jwt(Customizer.withDefaults()))
                .build();
    }
}
