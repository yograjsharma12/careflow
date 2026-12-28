package com.bupa.careflow.ai.brief;

import com.bupa.careflow.ai.brief.dto.Brief;
import com.bupa.careflow.ai.brief.dto.Brief.Statement;
import com.bupa.careflow.ai.brief.dto.BriefRequest;
import com.bupa.careflow.ai.brief.dto.BriefRequest.Event;
import com.bupa.careflow.ai.brief.dto.BriefRequest.Gap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Stands in for an AI model. It fills in fixed sentences, so the demo works without
 * a network and always gives the same answer.
 */
@Component
@ConditionalOnProperty(name = "careflow.ai-provider", havingValue = "mock")
public class MockProvider implements SummaryProvider {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.UK);

    @Override
    public Brief write(BriefRequest request) {
        Map<Long, Event> eventsById = request.events().stream()
                .collect(Collectors.toMap(Event::id, Function.identity()));

        List<Statement> whatHappened = request.events().stream()
                .map(event -> new Statement(describe(event), List.of(event.id())))
                .toList();
        List<Statement> pending = new ArrayList<>();
        List<Statement> missing = new ArrayList<>();
        List<Statement> nextSteps = new ArrayList<>();

        for (Gap gap : request.openGaps()) {
            List<Long> source = List.of(gap.eventId());
            String date = format(eventsById.get(gap.eventId()).date());
            switch (gap.ruleCode()) {
                case "PENDING_REFERRAL" -> {
                    pending.add(new Statement("The referral made on " + date + " is not booked.", source));
                    nextSteps.add(new Statement("Contact the clinic to book the referral.", source));
                }
                case "MISSED_APPOINTMENT" -> {
                    pending.add(new Statement("The visit missed on " + date + " is not rebooked.", source));
                    nextSteps.add(new Statement("Contact the patient to agree a new visit date.", source));
                }
                case "UNREVIEWED_RESULT" -> {
                    missing.add(new Statement(
                            "No consultation is recorded after the test result of " + date + ".", source));
                    nextSteps.add(new Statement("Arrange a consultation to review the result.", source));
                }
                default -> throw new IllegalArgumentException("Unknown rule " + gap.ruleCode());
            }
        }
        return new Brief("mock", whatHappened, pending, missing, nextSteps);
    }

    private static String describe(Event event) {
        String what = switch (event.type()) {
            case "CONSULTATION" -> "Consultation";
            case "REFERRAL" -> "Referral";
            case "TEST" -> "Test";
            case "PHARMACY" -> "Pharmacy visit";
            case "APPOINTMENT" -> "Appointment";
            default -> throw new IllegalArgumentException("Unknown event type " + event.type());
        };
        String date = format(event.date());
        if (event.type().equals("REFERRAL")) {
            // The date of a referral is the day it was made, not the day of the visit.
            return "Referral made on " + date + (event.status().equals("NOT_BOOKED") ? "." : ", now booked.");
        }
        return switch (event.status()) {
            case "COMPLETED" -> what + " completed on " + date + ".";
            case "BOOKED" -> what + " booked for " + date + ".";
            case "MISSED" -> what + " on " + date + " was missed.";
            case "RESULT_AVAILABLE" -> what + " result arrived on " + date + ".";
            case "NOT_BOOKED" -> what + " of " + date + " is not booked.";
            default -> throw new IllegalArgumentException("Unknown event status " + event.status());
        };
    }

    private static String format(LocalDate date) {
        return DATE.format(date);
    }
}
