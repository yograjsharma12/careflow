package com.bupa.careflow.core.careloop;

import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.CareEventService;
import com.bupa.careflow.core.careevent.EventStatus;
import com.bupa.careflow.core.careevent.dto.NewEventRequest;
import com.bupa.careflow.core.careloop.dto.LoopResult;
import com.bupa.careflow.core.careloop.dto.ReportResult;
import com.bupa.careflow.core.gap.CareGap;
import com.bupa.careflow.core.gap.GapPolicy;
import com.bupa.careflow.core.gap.GapService;
import com.bupa.careflow.core.gap.RuleCode;
import com.bupa.careflow.core.patient.PatientService;
import com.bupa.careflow.core.task.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * The heart of CareFlow. An event, its gap and its task always change together here.
 * Each public method is one transaction: everything is saved, or nothing is.
 */
@Service
public class CareLoopService {

    private final PatientService patientService;
    private final CareEventService careEventService;
    private final GapService gapService;
    private final GapPolicy gapPolicy;
    private final TaskService taskService;

    public CareLoopService(PatientService patientService, CareEventService careEventService,
                           GapService gapService, GapPolicy gapPolicy, TaskService taskService) {
        this.patientService = patientService;
        this.careEventService = careEventService;
        this.gapService = gapService;
        this.gapPolicy = gapPolicy;
        this.taskService = taskService;
    }

    /** For example: the referral is now booked. */
    @Transactional
    public LoopResult changeEventStatus(Long eventId, EventStatus newStatus) {
        Long patientId = careEventService.patientIdOf(eventId);
        patientService.lock(patientId);
        careEventService.changeStatus(eventId, newStatus);
        return result(patientId, closeFixedGaps(patientId));
    }

    /** For example: a new visit replaces the missed one. */
    @Transactional
    public LoopResult addEvent(Long patientId, NewEventRequest request) {
        patientService.lock(patientId);
        careEventService.add(patientId, request);
        return result(patientId, closeFixedGaps(patientId));
    }

    /** The only way to close a gap without fixing the real event. */
    @Transactional
    public LoopResult closeWithReason(Long gapId, String reason) {
        Long patientId = gapService.patientIdOf(gapId);
        patientService.lock(patientId);
        gapService.closeWithReason(gapId, reason);
        taskService.resolveForGap(gapId);
        return result(patientId, List.of(gapId));
    }

    /** A coordinator takes a task. The lock stops two people from taking it at the same moment. */
    @Transactional
    public void assignTask(Long taskId, Long userId, String userName) {
        patientService.lock(taskService.patientIdOf(taskId));
        taskService.assign(taskId, userId, userName);
    }

    /** rules-service found a problem. Save the gap and its task, unless that is no longer needed. */
    @Transactional
    public ReportResult openGap(RuleCode ruleCode, Long eventId) {
        Long patientId = careEventService.patientIdOf(eventId);
        patientService.lock(patientId);
        if (gapService.find(ruleCode, eventId).isPresent()) {
            return ReportResult.ALREADY_KNOWN;
        }
        if (gapPolicy.isFixed(ruleCode, eventId, careEventService.eventsOf(patientId))) {
            return ReportResult.ALREADY_FIXED;
        }
        CareGap gap = gapService.open(patientId, eventId, ruleCode);
        taskService.createForGap(gap.getId(), ruleCode.getTaskTitle());
        return ReportResult.CREATED;
    }

    /** Closes every open gap that is now fixed, together with its task. Returns the ids of the closed gaps. */
    private List<Long> closeFixedGaps(Long patientId) {
        List<CareEvent> events = careEventService.eventsOf(patientId);
        List<Long> closed = new ArrayList<>();
        for (CareGap gap : gapService.openGapsOf(patientId)) {
            if (gapPolicy.isFixed(gap, events)) {
                gapService.close(gap);
                taskService.resolveForGap(gap.getId());
                closed.add(gap.getId());
            }
        }
        return closed;
    }

    private LoopResult result(Long patientId, List<Long> closedGapIds) {
        return new LoopResult(patientId, closedGapIds, gapService.countOpen(patientId));
    }
}
