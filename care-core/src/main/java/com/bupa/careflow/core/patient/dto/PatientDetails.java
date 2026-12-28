package com.bupa.careflow.core.patient.dto;

import com.bupa.careflow.core.patient.Patient;

import java.time.LocalDate;

public record PatientDetails(Long id, String code, String name, LocalDate dateOfBirth) {

    public static PatientDetails from(Patient patient) {
        return new PatientDetails(
                patient.getId(), patient.getCode(), patient.getName(), patient.getDateOfBirth());
    }
}
