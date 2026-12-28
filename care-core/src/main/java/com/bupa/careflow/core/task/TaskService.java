package com.bupa.careflow.core.task;

import com.bupa.careflow.core.common.NotFoundException;
import com.bupa.careflow.core.task.dto.WorklistItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository tasks;
    private final Clock clock;

    public TaskService(TaskRepository tasks, Clock clock) {
        this.tasks = tasks;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<WorklistItem> worklist() {
        return tasks.findWorklist();
    }

    @Transactional
    public void createForGap(Long gapId, String title) {
        tasks.save(new Task(gapId, title));
    }

    @Transactional(readOnly = true)
    public Long patientIdOf(Long taskId) {
        return tasks.findPatientId(taskId).orElseThrow(() -> notFound(taskId));
    }

    @Transactional
    public void assign(Long taskId, Long userId, String userName) {
        tasks.findById(taskId).orElseThrow(() -> notFound(taskId)).assignTo(userId, userName);
    }

    /** Every gap has exactly one task. If it is missing, something is wrong, so we stop and undo. */
    @Transactional
    public void resolveForGap(Long gapId) {
        tasks.findByGapId(gapId)
                .orElseThrow(() -> new IllegalStateException("Gap " + gapId + " has no task"))
                .resolve(Instant.now(clock));
    }

    private static NotFoundException notFound(Long taskId) {
        return new NotFoundException("Task " + taskId + " not found");
    }
}
