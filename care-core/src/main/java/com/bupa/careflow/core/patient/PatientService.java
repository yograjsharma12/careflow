package com.bupa.careflow.core.patient;

import com.bupa.careflow.core.common.NotFoundException;
import com.bupa.careflow.core.gap.GapService;
import com.bupa.careflow.core.patient.dto.PatientDetails;
import com.bupa.careflow.core.patient.dto.PatientSummary;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PatientService {

    private final PatientRepository patients;
    private final GapService gapService;

    public PatientService(PatientRepository patients, GapService gapService) {
        this.patients = patients;
        this.gapService = gapService;
    }

    @Transactional(readOnly = true)
    public List<PatientSummary> list() {
        Map<Long, Long> openGaps = gapService.countOpenByPatient();
        return patients.findAll(Sort.by("id")).stream()
                .map(patient -> PatientSummary.from(patient, openGaps.getOrDefault(patient.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientDetails get(Long id) {
        return patients.findById(id)
                .map(PatientDetails::from)
                .orElseThrow(() -> new NotFoundException("Patient " + id + " not found"));
    }

    /**
     * Makes other changes to the same patient wait for this one.
     * MANDATORY: it refuses to run unless the caller already started a transaction.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock(Long id) {
        patients.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Patient " + id + " not found"));
    }
}
