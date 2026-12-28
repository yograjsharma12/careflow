package com.bupa.careflow.core.task;

import com.bupa.careflow.core.task.dto.WorklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByGapId(Long gapId);

    @Query("select g.patientId from Task t join CareGap g on g.id = t.gapId where t.id = :taskId")
    Optional<Long> findPatientId(Long taskId);

    /** Open tasks: the ones nobody has taken come first, then the oldest. */
    @Query("""
            select new com.bupa.careflow.core.task.dto.WorklistItem(
                t.id, t.title, p.id, p.name, g.id, g.ruleCode, g.openedOn, t.ownerName)
            from Task t
            join CareGap g on g.id = t.gapId
            join Patient p on p.id = g.patientId
            where t.status = com.bupa.careflow.core.task.TaskStatus.OPEN
            order by case when t.ownerId is null then 0 else 1 end, g.openedOn, t.id
            """)
    List<WorklistItem> findWorklist();
}
