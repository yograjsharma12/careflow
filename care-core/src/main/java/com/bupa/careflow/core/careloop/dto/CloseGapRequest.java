package com.bupa.careflow.core.careloop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CloseGapRequest(@NotBlank @Size(max = 300) String reason) {
}
