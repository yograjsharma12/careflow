package com.bupa.careflow.core.gap;

import com.bupa.careflow.core.common.NotFoundException;
import com.bupa.careflow.core.gap.dto.GapView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GapService {

    private final CareGapRepository gaps;
    private final Clock clock;

    public GapService(CareGapRepository gaps, Clock clock) {
        this.gaps = gaps;
        this.clock = clock;
    }

    /** Patient id to number of open gaps. Patients with no open gap are not in the map. */
    @Transactional(readOnly = true)
    public Map<Long, Long> countOpenByPatient() {
        return gaps.countOpenByPatient().stream()
                .collect(Collectors.toMap(
                        CareGapRepository.OpenGapCount::getPatientId,
                        CareGapRepository.OpenGapCount::getOpenGaps));
    }

    @Transactional(readOnly = true)
    public long countOpen(Long patientId) {
        return gaps.countByPatientIdAndStatus(patientId, GapStatus.OPEN);
    }

    /** Open and closed gaps, for the patient page. */
    @Transactional(readOnly = true)
    public List<GapView> list(Long patientId) {
        return gaps.findByPatientIdOrderByIdAsc(patientId).stream().map(GapView::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CareGap> openGapsOf(Long patientId) {
        return gaps.findByPatientIdAndStatusOrderByIdAsc(patientId, GapStatus.OPEN);
    }

    @Transactional(readOnly = true)
    public Long patientIdOf(Long gapId) {
        return gaps.findPatientId(gapId).orElseThrow(() -> notFound(gapId));
    }

    /** Finds the gap even if it is closed, so a gap closed with a reason is never opened again. */
    @Transactional(readOnly = true)
    public Optional<CareGap> find(RuleCode ruleCode, Long eventId) {
        return gaps.findByRuleCodeAndEventId(ruleCode, eventId);
    }

    @Transactional
    public CareGap open(Long patientId, Long eventId, RuleCode ruleCode) {
        return gaps.save(new CareGap(patientId, eventId, ruleCode, LocalDate.now(clock)));
    }

    /** Use this when the real event was fixed. */
    @Transactional
    public void close(CareGap gap) {
        gap.close(LocalDate.now(clock), null);
    }

    /** Use this when a coordinator decides, for example because the patient declined. */
    @Transactional
    public void closeWithReason(Long gapId, String reason) {
        gaps.findById(gapId).orElseThrow(() -> notFound(gapId)).close(LocalDate.now(clock), reason);
    }

    private static NotFoundException notFound(Long gapId) {
        return new NotFoundException("Gap " + gapId + " not found");
    }
}
