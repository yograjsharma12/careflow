package com.bupa.careflow.core.careevent.dto;

import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record NewEventRequest(
        @NotNull EventType type,
        @NotNull EventStatus status,
        @NotBlank @Size(max = 200) String description,
        @NotBlank @Size(max = 100) String source,
        @Size(max = 100) String doctorName,
        @NotNull LocalDate eventDate,
        Long relatedEventId) {
}
