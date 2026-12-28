package com.bupa.careflow.core.gap;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CareGapRepository extends JpaRepository<CareGap, Long> {

    /** One query for all patients, instead of one query per patient. */
    @Query("""
            select g.patientId as patientId, count(g) as openGaps
            from CareGap g
            where g.status = com.bupa.careflow.core.gap.GapStatus.OPEN
            group by g.patientId
            """)
    List<OpenGapCount> countOpenByPatient();

    List<CareGap> findByPatientIdOrderByIdAsc(Long patientId);

    List<CareGap> findByPatientIdAndStatusOrderByIdAsc(Long patientId, GapStatus status);

    Optional<CareGap> findByRuleCodeAndEventId(RuleCode ruleCode, Long eventId);

    long countByPatientIdAndStatus(Long patientId, GapStatus status);

    @Query("select g.patientId from CareGap g where g.id = :gapId")
    Optional<Long> findPatientId(Long gapId);

    interface OpenGapCount {
        Long getPatientId();

        long getOpenGaps();
    }
}
