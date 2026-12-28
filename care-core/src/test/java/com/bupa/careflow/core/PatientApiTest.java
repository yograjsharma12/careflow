package com.bupa.careflow.core;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "COORDINATOR")
@Transactional // each test's changes are undone afterwards
class PatientApiTest {

    private static final String INSERT_GAP = """
            INSERT INTO care_gap (patient_id, event_id, rule_code, status, opened_on)
            VALUES (1, 2, 'PENDING_REFERRAL', 'OPEN', '2027-01-20')
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void listsPatientsWithoutDateOfBirth() throws Exception {
        mvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Ravi", "Meera", "Kabir")))
                .andExpect(jsonPath("$[0].dateOfBirth").doesNotExist());
    }

    @Test
    void countsOpenGapsForEachPatient() throws Exception {
        jdbc.update(INSERT_GAP);

        mvc.perform(get("/api/patients"))
                .andExpect(jsonPath("$[*].openGaps", contains(1, 0, 0)));
    }

    @Test
    void retrievesPatientProfile() throws Exception {
        mvc.perform(get("/api/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi"))
                .andExpect(jsonPath("$.dateOfBirth").value("1978-04-12"));
    }

    @Test
    void unknownPatientReturns404() throws Exception {
        mvc.perform(get("/api/patients/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Patient 999 not found"));
    }

    @Test
    void databaseRefusesTheSameGapTwice() {
        jdbc.update(INSERT_GAP);

        assertThatThrownBy(() -> jdbc.update(INSERT_GAP))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
