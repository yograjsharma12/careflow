package com.bupa.careflow.core.task;

import com.bupa.careflow.core.common.ConflictException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** The work needed to fix one gap. */
@Entity
@Table(name = "task")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long gapId;

    private String title;

    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    private Long ownerId;

    private String ownerName;

    private Instant resolvedAt;

    /** Needed by JPA. */
    protected Task() {
    }

    Task(Long gapId, String title) {
        this.gapId = gapId;
        this.title = title;
        this.status = TaskStatus.OPEN;
    }

    /** Taking your own task again is fine. Taking someone else's is not. */
    void assignTo(Long userId, String userName) {
        if (status == TaskStatus.RESOLVED) {
            throw new ConflictException("Task " + id + " is already resolved");
        }
        if (ownerId != null && !ownerId.equals(userId)) {
            throw new ConflictException("Task " + id + " already belongs to " + ownerName);
        }
        this.ownerId = userId;
        this.ownerName = userName;
    }

    void resolve(Instant now) {
        this.status = TaskStatus.RESOLVED;
        this.resolvedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getGapId() {
        return gapId;
    }

    public String getTitle() {
        return title;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }
}
