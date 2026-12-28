package com.bupa.careflow.core.careevent;

import com.bupa.careflow.core.careevent.dto.NewEventRequest;
import com.bupa.careflow.core.careevent.dto.TimelineEvent;
import com.bupa.careflow.core.common.ConflictException;
import com.bupa.careflow.core.common.NotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CareEventService {

    private final CareEventRepository events;

    public CareEventService(CareEventRepository events) {
        this.events = events;
    }

    /** Oldest event first. */
    @Transactional(readOnly = true)
    public List<TimelineEvent> timeline(Long patientId) {
        return events.findByPatientIdOrderByEventDateAscIdAsc(patientId).stream()
                .map(TimelineEvent::from)
                .toList();
    }

    /** Every patient's events, for the rules. */
    @Transactional(readOnly = true)
    public List<CareEvent> all() {
        return events.findAll(Sort.by("patientId", "eventDate", "id"));
    }

    @Transactional(readOnly = true)
    public Long patientIdOf(Long eventId) {
        return events.findPatientId(eventId).orElseThrow(() -> notFound(eventId));
    }

    /** All events of one patient, oldest first. */
    @Transactional(readOnly = true)
    public List<CareEvent> eventsOf(Long patientId) {
        return events.findByPatientIdOrderByEventDateAscIdAsc(patientId);
    }

    /** No save() call is needed: JPA writes the change when the transaction ends. */
    @Transactional
    public void changeStatus(Long eventId, EventStatus newStatus) {
        events.findById(eventId).orElseThrow(() -> notFound(eventId)).changeStatus(newStatus);
    }

    @Transactional
    public CareEvent add(Long patientId, NewEventRequest request) {
        if (request.relatedEventId() != null && !patientIdOf(request.relatedEventId()).equals(patientId)) {
            throw new ConflictException("The related event belongs to another patient");
        }
        return events.save(new CareEvent(patientId, request.type(), request.status(), request.description(),
                request.source(), request.doctorName(), request.eventDate(), request.relatedEventId()));
    }

    private static NotFoundException notFound(Long eventId) {
        return new NotFoundException("Event " + eventId + " not found");
    }
}
