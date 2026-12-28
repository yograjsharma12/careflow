package com.bupa.careflow.ai.brief.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/** Everything the AI is given: a code such as P1, and coded events. No name, birth date, doctor or free text. */
public record BriefRequest(
        @NotBlank String patientCode,
        @NotNull @Valid List<Event> events,
        @NotNull @Valid List<Gap> openGaps) {

    public record Event(@NotNull Long id, @NotBlank String type, @NotBlank String status, @NotNull LocalDate date) {
    }

    public record Gap(@NotBlank String ruleCode, @NotNull Long eventId) {
    }
}
