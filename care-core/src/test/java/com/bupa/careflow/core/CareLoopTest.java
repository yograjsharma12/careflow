package com.bupa.careflow.core;

import com.bupa.careflow.core.task.TaskService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Not @Transactional: these tests must see what was really saved. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "COORDINATOR")
class CareLoopTest {

    private static final int REFERRAL_GAP = 1;
    private static final int RESULT_GAP = 2;
    private static final int APPOINTMENT_GAP = 3;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoSpyBean
    private TaskService taskService;

    @BeforeEach
    void giveRaviThreeGaps() {
        cleanUp();
        addGap(REFERRAL_GAP, 2, "PENDING_REFERRAL");
        addGap(RESULT_GAP, 3, "UNREVIEWED_RESULT");
        addGap(APPOINTMENT_GAP, 5, "MISSED_APPOINTMENT");
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM task");
        jdbc.update("DELETE FROM care_gap");
        jdbc.update("DELETE FROM care_event WHERE id >= 100");
        jdbc.update("UPDATE care_event SET status = 'NOT_BOOKED' WHERE id = 2");
    }

    @Test
    void bookingTheReferralClosesItsGapAndTask() throws Exception {
        send(patch("/api/events/2"), "{\"status\":\"BOOKED\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closedGapIds", contains(REFERRAL_GAP)))
                .andExpect(jsonPath("$.openGaps").value(2));

        assertThat(gapStatus(REFERRAL_GAP)).isEqualTo("CLOSED");
        assertThat(taskStatus(REFERRAL_GAP)).isEqualTo("RESOLVED");
        assertThat(gapStatus(RESULT_GAP)).isEqualTo("OPEN");
        assertThat(taskStatus(RESULT_GAP)).isEqualTo("OPEN");
    }

    @Test
    void ifTheTaskFailsNothingIsSaved() {
        doThrow(new IllegalStateException("forced failure")).when(taskService).resolveForGap(anyLong());

        assertThatThrownBy(() -> send(patch("/api/events/2"), "{\"status\":\"BOOKED\"}"))
                .hasRootCauseMessage("forced failure");

        assertThat(eventStatus(2)).isEqualTo("NOT_BOOKED");
        assertThat(gapStatus(REFERRAL_GAP)).isEqualTo("OPEN");
        assertThat(taskStatus(REFERRAL_GAP)).isEqualTo("OPEN");
    }

    @Test
    void rebookingTheMissedVisitClosesOnlyThatGap() throws Exception {
        send(post("/api/patients/1/events"), """
                {"type":"APPOINTMENT","status":"BOOKED","description":"Follow-up visit",
                 "source":"GP clinic","eventDate":"2027-01-25","relatedEventId":5}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.closedGapIds", contains(APPOINTMENT_GAP)));
    }

    @Test
    void anUnrelatedEventClosesNothing() throws Exception {
        send(post("/api/patients/1/events"), """
                {"type":"PHARMACY","status":"COMPLETED","description":"Prescription collected",
                 "source":"Pharmacy","eventDate":"2027-01-20"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.closedGapIds", empty()))
                .andExpect(jsonPath("$.openGaps").value(3));
    }

    @Test
    void anEventCannotPointToAnotherPatient() throws Exception {
        send(post("/api/patients/1/events"), """
                {"type":"APPOINTMENT","status":"BOOKED","description":"Visit",
                 "source":"GP clinic","eventDate":"2027-01-25","relatedEventId":7}
                """)
                .andExpect(status().isConflict());
    }

    @Test
    void closingWithAReasonKeepsTheReasonAndLeavesTheEvent() throws Exception {
        send(post("/api/gaps/1/close"), "{\"reason\":\"Patient declined\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openGaps").value(2));

        assertThat(jdbc.queryForObject("SELECT close_reason FROM care_gap WHERE id = 1", String.class))
                .isEqualTo("Patient declined");
        assertThat(taskStatus(REFERRAL_GAP)).isEqualTo("RESOLVED");
        assertThat(eventStatus(2)).isEqualTo("NOT_BOOKED");
    }

    @Test
    void closingWithoutAReasonIsRefused() throws Exception {
        send(post("/api/gaps/1/close"), "{\"reason\":\" \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("reason: must not be blank"));

        assertThat(gapStatus(REFERRAL_GAP)).isEqualTo("OPEN");
    }

    @Test
    void bookingTwiceIsRefused() throws Exception {
        send(patch("/api/events/2"), "{\"status\":\"BOOKED\"}").andExpect(status().isOk());
        send(patch("/api/events/2"), "{\"status\":\"BOOKED\"}").andExpect(status().isConflict());
    }

    @Test
    void worklistShowsUnassignedTasksFirst() throws Exception {
        jdbc.update("UPDATE task SET owner_id = 9, owner_name = 'Anita' WHERE gap_id = 1");

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].gapId", contains(RESULT_GAP, APPOINTMENT_GAP, REFERRAL_GAP)))
                .andExpect(jsonPath("$[0].patientName").value("Ravi"));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private void addGap(int id, int eventId, String rule) {
        jdbc.update("""
                INSERT INTO care_gap (id, patient_id, event_id, rule_code, status, opened_on)
                VALUES (?, 1, ?, ?, 'OPEN', '2027-01-20')
                """, id, eventId, rule);
        jdbc.update("INSERT INTO task (gap_id, title, status) VALUES (?, 'Fix it', 'OPEN')", id);
    }

    private String eventStatus(int id) {
        return jdbc.queryForObject("SELECT status FROM care_event WHERE id = ?", String.class, id);
    }

    private String gapStatus(int id) {
        return jdbc.queryForObject("SELECT status FROM care_gap WHERE id = ?", String.class, id);
    }

    private String taskStatus(int gapId) {
        return jdbc.queryForObject("SELECT status FROM task WHERE gap_id = ?", String.class, gapId);
    }
}
