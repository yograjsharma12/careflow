package com.bupa.careflow.core.brief;

import com.bupa.careflow.core.brief.ai.AiBrief;
import com.bupa.careflow.core.brief.ai.AiClient;
import com.bupa.careflow.core.brief.ai.AiRequest;
import com.bupa.careflow.core.careevent.CareEvent;
import com.bupa.careflow.core.careevent.CareEventService;
import com.bupa.careflow.core.gap.GapService;
import com.bupa.careflow.core.patient.PatientService;
import com.bupa.careflow.core.patient.dto.PatientDetails;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Asks the AI for a brief, and checks the answer before anyone sees it.
 * Not @Transactional on purpose: a slow AI must not hold a database connection.
 */
@Service
public class BriefService {

    private static final String LABEL = "AI suggestion, coordinator review required";

    private final PatientService patientService;
    private final CareEventService careEventService;
    private final GapService gapService;
    private final AiClient aiClient;

    public BriefService(PatientService patientService, CareEventService careEventService,
                        GapService gapService, AiClient aiClient) {
        this.patientService = patientService;
        this.careEventService = careEventService;
        this.gapService = gapService;
        this.aiClient = aiClient;
    }

    public BriefView create(Long patientId) {
        PatientDetails patient = patientService.get(patientId);
        List<CareEvent> events = careEventService.eventsOf(patientId);
        AiRequest request = AiRequest.from(patient.code(), events, gapService.openGapsOf(patientId));

        AiBrief brief;
        try {
            brief = aiClient.write(request);
        } catch (FeignException ex) {
            throw BriefException.unavailable(ex);
        }

        checkSources(brief, events);
        return new BriefView(LABEL, brief);
    }

    /** Every statement must name at least one source, and each source must be an event of this patient. */
    private static void checkSources(AiBrief brief, List<CareEvent> events) {
        Set<Long> knownIds = events.stream().map(CareEvent::getId).collect(Collectors.toSet());
        brief.allStatements().forEach(statement -> {
            List<Long> sources = statement.sourceEventIds();
            if (sources == null || sources.isEmpty()) {
                throw BriefException.rejected("A statement had no source.");
            }
            if (!knownIds.containsAll(sources)) {
                throw BriefException.rejected("A source is not in this patient's record.");
            }
        });
    }
}
