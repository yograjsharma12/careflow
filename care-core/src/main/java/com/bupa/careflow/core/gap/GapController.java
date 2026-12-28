package com.bupa.careflow.core.gap;

import com.bupa.careflow.core.gap.dto.GapView;
import com.bupa.careflow.core.patient.PatientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GapController {

    private final GapService gapService;
    private final PatientService patientService;

    public GapController(GapService gapService, PatientService patientService) {
        this.gapService = gapService;
        this.patientService = patientService;
    }

    @GetMapping("/api/patients/{patientId}/gaps")
    public List<GapView> list(@PathVariable Long patientId) {
        patientService.get(patientId); // answers 404 if there is no such patient
        return gapService.list(patientId);
    }
}
