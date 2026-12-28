package com.bupa.careflow.core.internal;

import com.bupa.careflow.core.careevent.CareEventService;
import com.bupa.careflow.core.careloop.CareLoopService;
import com.bupa.careflow.core.internal.dto.EventForRules;
import com.bupa.careflow.core.internal.dto.ProblemAnswer;
import com.bupa.careflow.core.internal.dto.ProblemReport;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** For rules-service only. The gateway has no route here, and InternalKeyInterceptor checks the key. */
@RestController
@RequestMapping("/internal")
public class InternalController {

    private final CareEventService careEventService;
    private final CareLoopService careLoopService;

    public InternalController(CareEventService careEventService, CareLoopService careLoopService) {
        this.careEventService = careEventService;
        this.careLoopService = careLoopService;
    }

    @GetMapping("/events")
    public List<EventForRules> events() {
        return careEventService.all().stream().map(EventForRules::from).toList();
    }

    @PostMapping("/gaps")
    public ProblemAnswer report(@Valid @RequestBody ProblemReport report) {
        return new ProblemAnswer(careLoopService.openGap(report.ruleCode(), report.eventId()));
    }
}
