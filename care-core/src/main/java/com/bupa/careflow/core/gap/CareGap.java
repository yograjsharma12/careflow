package com.bupa.careflow.core.gap;

import com.bupa.careflow.core.common.ConflictException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Something that was missed, found by a rule on one event. */
@Entity
@Table(name = "care_gap")
public class CareGap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;

    private Long eventId;

    @Enumerated(EnumType.STRING)
    private RuleCode ruleCode;

    @Enumerated(EnumType.STRING)
    private GapStatus status;

    private LocalDate openedOn;

    private LocalDate closedOn;

    private String closeReason;

    /** Needed by JPA. */
    protected CareGap() {
    }

    CareGap(Long patientId, Long eventId, RuleCode ruleCode, LocalDate today) {
        this.patientId = patientId;
        this.eventId = eventId;
        this.ruleCode = ruleCode;
        this.status = GapStatus.OPEN;
        this.openedOn = today;
    }

    /** The reason is null when the real event was fixed. It is filled in when a coordinator closes the gap. */
    void close(LocalDate today, String reason) {
        if (status == GapStatus.CLOSED) {
            throw new ConflictException("Gap " + id + " is already closed");
        }
        this.status = GapStatus.CLOSED;
        this.closedOn = today;
        this.closeReason = reason;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getEventId() {
        return eventId;
    }

    public RuleCode getRuleCode() {
        return ruleCode;
    }

    public GapStatus getStatus() {
        return status;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public LocalDate getClosedOn() {
        return closedOn;
    }

    public String getCloseReason() {
        return closeReason;
    }
}
