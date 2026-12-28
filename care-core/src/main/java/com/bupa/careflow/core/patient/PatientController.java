package com.bupa.careflow.core.patient;

import com.bupa.careflow.core.patient.dto.PatientDetails;
import com.bupa.careflow.core.patient.dto.PatientSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<PatientSummary> list() {
        return patientService.list();
    }

    @GetMapping("/{id}")
    public PatientDetails get(@PathVariable Long id) {
        return patientService.get(id);
    }
}
