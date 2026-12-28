package com.bupa.careflow.rules;

import com.bupa.careflow.rules.core.CareEvent;
import com.bupa.careflow.rules.core.CoreClient;
import com.bupa.careflow.rules.core.ProblemAnswer;
import com.bupa.careflow.rules.core.ProblemReport;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Uses the real limits from rule_config, and a stand-in for care-core. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "COORDINATOR")
class RuleRunTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CoreClient coreClient;

    @Test
    void reportsEachProblemAndCountsTheAnswers() throws Exception {
        when(coreClient.events()).thenReturn(List.of(referral(1), referral(2)));
        when(coreClient.report(new ProblemReport("PENDING_REFERRAL", 1L))).thenReturn(new ProblemAnswer("CREATED"));
        when(coreClient.report(new ProblemReport("PENDING_REFERRAL", 2L))).thenReturn(new ProblemAnswer("ALREADY_KNOWN"));

        mvc.perform(post("/api/rules/run"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventsChecked").value(2))
                .andExpect(jsonPath("$.newGaps").value(1))
                .andExpect(jsonPath("$.alreadyKnown").value(1));
    }

    @Test
    void answers503WhenCareCoreIsDown() throws Exception {
        when(coreClient.events()).thenThrow(mock(FeignException.class));

        mvc.perform(post("/api/rules/run")).andExpect(status().isServiceUnavailable());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void aPatientCannotRunTheRules() throws Exception {
        mvc.perform(post("/api/rules/run")).andExpect(status().isForbidden());
    }

    private static CareEvent referral(long id) {
        return new CareEvent(id, id, "REFERRAL", "NOT_BOOKED", LocalDate.of(2027, 1, 3), null);
    }
}
