package com.bupa.careflow.core;

import com.bupa.careflow.core.brief.ai.AiBrief;
import com.bupa.careflow.core.brief.ai.AiBrief.Statement;
import com.bupa.careflow.core.brief.ai.AiClient;
import com.bupa.careflow.core.brief.ai.AiRequest;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Uses a stand-in for ai-service, so we can make it give bad answers. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "COORDINATOR")
class BriefTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AiClient aiClient;

    @Test
    void aBriefWithRealSourcesIsShownWithItsLabel() throws Exception {
        aiAnswers(List.of(2L));

        briefForRavi()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("AI suggestion, coordinator review required"))
                .andExpect(jsonPath("$.brief.pending[0].sourceEventIds[0]").value(2));
    }

    @Test
    void theAiNeverGetsANameOrFreeText() throws Exception {
        aiAnswers(List.of(2L));
        briefForRavi();

        ArgumentCaptor<AiRequest> sent = ArgumentCaptor.forClass(AiRequest.class);
        verify(aiClient).write(sent.capture());
        assertThat(sent.getValue().patientCode()).isEqualTo("P1");
        assertThat(sent.getValue().events()).hasSize(5);
        assertThat(sent.getValue().toString()).doesNotContain("Ravi", "1978", "cardiology", "GP clinic");
    }

    @Test
    void aMadeUpSourceIsRejected() throws Exception {
        aiAnswers(List.of(999L));
        briefForRavi().andExpect(status().isBadGateway());
    }

    @Test
    void anotherPatientsEventIsRejected() throws Exception {
        aiAnswers(List.of(2L, 7L)); // event 7 is Meera's
        briefForRavi().andExpect(status().isBadGateway());
    }

    @Test
    void aStatementWithoutASourceIsRejected() throws Exception {
        aiAnswers(List.of());
        briefForRavi().andExpect(status().isBadGateway());
    }

    @Test
    void whenTheAiIsDownTheCoordinatorIsTold() throws Exception {
        when(aiClient.write(any())).thenThrow(mock(FeignException.class));

        briefForRavi()
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("The brief is not available. Try again."));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void aPatientCannotGetABrief() throws Exception {
        briefForRavi().andExpect(status().isForbidden());
        verifyNoInteractions(aiClient);
    }

    private void aiAnswers(List<Long> sources) {
        List<Statement> pending = List.of(new Statement("The referral is not booked.", sources));
        when(aiClient.write(any())).thenReturn(new AiBrief("test", List.of(), pending, List.of(), List.of()));
    }

    private ResultActions briefForRavi() throws Exception {
        return mvc.perform(post("/api/patients/1/brief"));
    }
}
