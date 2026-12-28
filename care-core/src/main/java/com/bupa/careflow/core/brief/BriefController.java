package com.bupa.careflow.core.brief;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Coordinators only. See SecurityConfig. */
@RestController
public class BriefController {

    private final BriefService briefService;

    public BriefController(BriefService briefService) {
        this.briefService = briefService;
    }

    @PostMapping("/api/patients/{patientId}/brief")
    public BriefView create(@PathVariable Long patientId) {
        return briefService.create(patientId);
    }
}
