package com.bupa.careflow.core.careloop.dto;

import com.bupa.careflow.core.careevent.EventStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull EventStatus status) {
}
