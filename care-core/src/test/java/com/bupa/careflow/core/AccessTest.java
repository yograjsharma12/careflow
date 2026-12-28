package com.bupa.careflow.core;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Who may see and do what. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // each test's changes are undone afterwards
class AccessTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void withoutATokenNothingIsShown() throws Exception {
        mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/patients/1/timeline")).andExpect(status().isUnauthorized());
    }

    @Test
    void aCoordinatorSeesAnyTimelineInDateOrder() throws Exception {
        mvc.perform(get("/api/patients/1/timeline").with(anita()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(1, 2, 4, 3, 5)));
    }

    @Test
    void aPatientSeesTheirOwnTimeline() throws Exception {
        mvc.perform(get("/api/patients/2/timeline").with(meera())).andExpect(status().isOk());
        mvc.perform(get("/api/me/journey").with(meera()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(6, 7, 8, 9, 10)));
    }

    @Test
    void aPatientCannotSeeAnotherPatient() throws Exception {
        mvc.perform(get("/api/patients/1/timeline").with(meera())).andExpect(status().isForbidden());
        // The same answer for an id that does not exist, so nothing is given away.
        mvc.perform(get("/api/patients/999/timeline").with(meera())).andExpect(status().isForbidden());
    }

    @Test
    void aPatientCannotUseCoordinatorPages() throws Exception {
        mvc.perform(get("/api/patients").with(meera())).andExpect(status().isForbidden());
        mvc.perform(get("/api/patients/2/gaps").with(meera())).andExpect(status().isForbidden());
        mvc.perform(get("/api/tasks").with(meera())).andExpect(status().isForbidden());
        mvc.perform(patch("/api/events/2").with(meera())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"BOOKED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void aTaskIsAssignedToTheLoggedInCoordinator() throws Exception {
        long taskId = addTask();

        mvc.perform(patch("/api/tasks/" + taskId + "/assign").with(anita())).andExpect(status().isNoContent());

        mvc.perform(get("/api/tasks").with(anita())).andExpect(jsonPath("$[0].ownerName").value("Anita"));
    }

    @Test
    void aTaskCannotBeTakenFromSomeoneElse() throws Exception {
        long taskId = addTask();
        mvc.perform(patch("/api/tasks/" + taskId + "/assign").with(anita())).andExpect(status().isNoContent());

        mvc.perform(patch("/api/tasks/" + taskId + "/assign").with(user("8", "Vikram", "COORDINATOR", null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Task " + taskId + " already belongs to Anita"));
    }

    private long addTask() {
        jdbc.update("""
                INSERT INTO care_gap (patient_id, event_id, rule_code, status, opened_on)
                VALUES (1, 2, 'PENDING_REFERRAL', 'OPEN', '2027-01-20')
                """);
        jdbc.update("INSERT INTO task (gap_id, title, status) SELECT id, 'Fix it', 'OPEN' FROM care_gap");
        Long id = jdbc.queryForObject("SELECT id FROM task", Long.class);
        assertThat(id).isNotNull();
        return id;
    }

    private static JwtRequestPostProcessor anita() {
        return user("7", "Anita", "COORDINATOR", null);
    }

    private static JwtRequestPostProcessor meera() {
        return user("3", "Meera", "PATIENT", 2);
    }

    private static JwtRequestPostProcessor user(String id, String name, String role, Integer patientId) {
        return jwt()
                .jwt(token -> token.subject(id).claim("name", name).claim("role", role)
                        .claims(claims -> {
                            if (patientId != null) {
                                claims.put("patientId", patientId);
                            }
                        }))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
