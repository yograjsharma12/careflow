package com.bupa.careflow.auth;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoginTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RSAKey signingKey;

    @Test
    void meeraGetsASignedTokenWithHerRoleAndPatientId() throws Exception {
        String body = login("meera@careflow.demo", "Demo@123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andReturn().getResponse().getContentAsString();

        SignedJWT token = SignedJWT.parse(JsonPath.read(body, "$.token"));
        assertThat(token.verify(new RSASSAVerifier(signingKey.toPublicJWK()))).isTrue();
        assertThat(token.getJWTClaimsSet().getStringClaim("role")).isEqualTo("PATIENT");
        assertThat(token.getJWTClaimsSet().getLongClaim("patientId")).isEqualTo(2L);
        assertThat(token.getJWTClaimsSet().getExpirationTime()).isNotNull();
    }

    @Test
    void aCoordinatorHasNoPatientId() throws Exception {
        String body = login("anita@careflow.demo", "Demo@123").andReturn().getResponse().getContentAsString();

        SignedJWT token = SignedJWT.parse(JsonPath.read(body, "$.token"));
        assertThat(token.getJWTClaimsSet().getClaims()).doesNotContainKey("patientId");
    }

    @Test
    void wrongPasswordAndUnknownEmailGetTheSameAnswer() throws Exception {
        login("meera@careflow.demo", "wrong")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Wrong email or password"));
        login("nobody@careflow.demo", "Demo@123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Wrong email or password"));
    }

    @Test
    void anEmptyPasswordIsRefused() throws Exception {
        login("meera@careflow.demo", "").andExpect(status().isBadRequest());
    }

    @Test
    void onlyThePublicHalfOfTheKeyIsShared() throws Exception {
        mvc.perform(get("/.well-known/jwks.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].n").exists())
                .andExpect(jsonPath("$.keys[0].d").doesNotExist())
                .andExpect(jsonPath("$.keys[0].p").doesNotExist());
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
    }
}
