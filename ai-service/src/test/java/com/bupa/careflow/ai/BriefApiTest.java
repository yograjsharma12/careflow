package com.bupa.careflow.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class BriefApiTest {

    private static final String REQUEST = """
            {"patientCode":"P1",
             "events":[{"id":2,"type":"REFERRAL","status":"NOT_BOOKED","date":"2027-01-03"},
                       {"id":3,"type":"TEST","status":"RESULT_AVAILABLE","date":"2027-01-08"}],
             "openGaps":[{"ruleCode":"PENDING_REFERRAL","eventId":2},
                         {"ruleCode":"UNREVIEWED_RESULT","eventId":3}]}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void everyStatementNamesItsSource() throws Exception {
        mvc.perform(post("/internal/brief").header("X-Internal-Key", "internal_local_only")
                        .contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.whatHappened.length()").value(2))
                .andExpect(jsonPath("$.pending[0].text").value("The referral made on 3 Jan 2027 is not booked."))
                .andExpect(jsonPath("$.pending[0].sourceEventIds[0]").value(2))
                .andExpect(jsonPath("$.missing[0].sourceEventIds[0]").value(3))
                .andExpect(jsonPath("$.nextSteps.length()").value(2));
    }

    @Test
    void nothingIsPendingWithoutOpenGaps() throws Exception {
        mvc.perform(post("/internal/brief").header("X-Internal-Key", "internal_local_only")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientCode\":\"P2\",\"events\":[],\"openGaps\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending", empty()))
                .andExpect(jsonPath("$.nextSteps", empty()));
    }

    @Test
    void refusesACallWithoutTheKey() throws Exception {
        mvc.perform(post("/internal/brief").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isUnauthorized());
    }
}
