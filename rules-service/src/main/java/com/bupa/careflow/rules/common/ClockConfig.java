package com.bupa.careflow.rules.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/** One place that decides what "today" is. */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock(@Value("${careflow.today:}") String today) {
        ZoneId zone = ZoneId.systemDefault();
        if (today.isBlank()) {
            return Clock.system(zone);
        }
        return Clock.fixed(LocalDate.parse(today).atTime(9, 0).atZone(zone).toInstant(), zone);
    }
}
