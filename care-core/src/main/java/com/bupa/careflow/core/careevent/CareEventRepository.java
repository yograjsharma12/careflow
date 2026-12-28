package com.bupa.careflow.core.careevent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CareEventRepository extends JpaRepository<CareEvent, Long> {

    /** Spring Data builds the query from this method name. */
    List<CareEvent> findByPatientIdOrderByEventDateAscIdAsc(Long patientId);

    /** Reads only the patient id, so the event itself is loaded fresh after the patient is locked. */
    @Query("select e.patientId from CareEvent e where e.id = :eventId")
    Optional<Long> findPatientId(Long eventId);
}
