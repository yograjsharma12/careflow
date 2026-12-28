package com.bupa.careflow.core;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // each test's changes are undone afterwards
class InternalApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void refusesACallWithoutTheRightKey() throws Exception {
        mvc.perform(get("/internal/events")).andExpect(status().isUnauthorized());
        mvc.perform(get("/internal/events").header("X-Internal-Key", "wrong")).andExpect(status().isUnauthorized());
    }

    @Test
    void eventsForRulesHoldNoPersonalDetails() throws Exception {
        mvc.perform(get("/internal/events").header("X-Internal-Key", "internal_local_only"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(13))
                .andExpect(jsonPath("$[0].description").doesNotExist())
                .andExpect(jsonPath("$[0].doctorName").doesNotExist());
    }

    @Test
    void aReportCreatesOneGapAndOneTaskEvenIfSentTwice() throws Exception {
        report("PENDING_REFERRAL", 2).andExpect(jsonPath("$.result").value("CREATED"));
        report("PENDING_REFERRAL", 2).andExpect(jsonPath("$.result").value("ALREADY_KNOWN"));

        assertThat(count("care_gap")).isEqualTo(1);
        assertThat(count("task")).isEqualTo(1);
    }

    @Test
    void aProblemThatIsAlreadyFixedCreatesNothing() throws Exception {
        report("PENDING_REFERRAL", 7).andExpect(jsonPath("$.result").value("ALREADY_FIXED"));

        assertThat(count("care_gap")).isZero();
    }

    private ResultActions report(String rule, int eventId) throws Exception {
        return mvc.perform(post("/internal/gaps")
                        .header("X-Internal-Key", "internal_local_only")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ruleCode\":\"%s\",\"eventId\":%d}".formatted(rule, eventId)))
                .andExpect(status().isOk());
    }

    private Integer count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }
}
