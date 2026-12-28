package com.bupa.careflow.core.patient.dto;

import com.bupa.careflow.core.patient.Patient;

/** One line of the patient list. It leaves out the date of birth, which the list does not need. */
public record PatientSummary(Long id, String code, String name, long openGaps) {

    public static PatientSummary from(Patient patient, long openGaps) {
        return new PatientSummary(patient.getId(), patient.getCode(), patient.getName(), openGaps);
    }
}
