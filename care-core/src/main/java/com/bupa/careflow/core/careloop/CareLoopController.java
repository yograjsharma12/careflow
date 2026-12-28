package com.bupa.careflow.core.careloop;

import com.bupa.careflow.core.careevent.dto.NewEventRequest;
import com.bupa.careflow.core.careloop.dto.ChangeStatusRequest;
import com.bupa.careflow.core.careloop.dto.CloseGapRequest;
import com.bupa.careflow.core.careloop.dto.LoopResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Every request that changes an event, gap or task comes in here. */
@RestController
public class CareLoopController {

    private final CareLoopService careLoopService;

    public CareLoopController(CareLoopService careLoopService) {
        this.careLoopService = careLoopService;
    }

    @PatchMapping("/api/events/{eventId}")
    public LoopResult changeStatus(@PathVariable Long eventId, @Valid @RequestBody ChangeStatusRequest request) {
        return careLoopService.changeEventStatus(eventId, request.status());
    }

    @PostMapping("/api/patients/{patientId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public LoopResult addEvent(@PathVariable Long patientId, @Valid @RequestBody NewEventRequest request) {
        return careLoopService.addEvent(patientId, request);
    }

    @PostMapping("/api/gaps/{gapId}/close")
    public LoopResult closeWithReason(@PathVariable Long gapId, @Valid @RequestBody CloseGapRequest request) {
        return careLoopService.closeWithReason(gapId, request.reason());
    }

    /** Takes the task for the person who is logged in. Who that is comes from the token. */
    @PatchMapping("/api/tasks/{taskId}/assign")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignToMe(@PathVariable Long taskId, @AuthenticationPrincipal Jwt user) {
        careLoopService.assignTask(taskId, Long.valueOf(user.getSubject()), user.getClaimAsString("name"));
    }
}
