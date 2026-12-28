package com.bupa.careflow.core.careevent;

import com.bupa.careflow.core.careevent.dto.TimelineEvent;
import com.bupa.careflow.core.patient.PatientService;
import com.bupa.careflow.core.security.AccessPolicy;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CareEventController {

    private final CareEventService careEventService;
    private final PatientService patientService;
    private final AccessPolicy accessPolicy;

    public CareEventController(CareEventService careEventService, PatientService patientService,
                               AccessPolicy accessPolicy) {
        this.careEventService = careEventService;
        this.patientService = patientService;
        this.accessPolicy = accessPolicy;
    }

    @GetMapping("/api/patients/{patientId}/timeline")
    public List<TimelineEvent> timeline(@PathVariable Long patientId, @AuthenticationPrincipal Jwt user) {
        // First, so a patient cannot find out which other ids exist.
        accessPolicy.requireCanView(user, patientId);
        patientService.get(patientId); // answers 404 if there is no such patient
        return careEventService.timeline(patientId);
    }

    /** My Journey. There is no id in the address, so there is nothing to change. */
    @GetMapping("/api/me/journey")
    public List<TimelineEvent> myJourney(@AuthenticationPrincipal Jwt user) {
        return careEventService.timeline(accessPolicy.ownPatientId(user));
    }
}
