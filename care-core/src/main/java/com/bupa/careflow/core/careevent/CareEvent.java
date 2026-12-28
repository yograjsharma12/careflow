package com.bupa.careflow.core.careevent;

import com.bupa.careflow.core.common.ConflictException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** One touchpoint on a patient's timeline. */
@Entity
@Table(name = "care_event")
public class CareEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;

    @Enumerated(EnumType.STRING)
    private EventType type;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    private String description;

    private String source;

    private String doctorName;

    private LocalDate eventDate;

    private Long relatedEventId;

    /** Needed by JPA. */
    protected CareEvent() {
    }

    public CareEvent(Long patientId, EventType type, EventStatus status, String description,
                     String source, String doctorName, LocalDate eventDate, Long relatedEventId) {
        this.patientId = patientId;
        this.type = type;
        this.status = status;
        this.description = description;
        this.source = source;
        this.doctorName = doctorName;
        this.eventDate = eventDate;
        this.relatedEventId = relatedEventId;
    }

    /** Only sensible changes are allowed, for example NOT_BOOKED to BOOKED, but not COMPLETED to BOOKED. */
    public void changeStatus(EventStatus newStatus) {
        if (!status.canChangeTo(newStatus)) {
            throw new ConflictException("Event " + id + " cannot change from " + status + " to " + newStatus);
        }
        this.status = newStatus;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public EventType getType() {
        return type;
    }

    public EventStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public String getSource() {
        return source;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public Long getRelatedEventId() {
        return relatedEventId;
    }
}
