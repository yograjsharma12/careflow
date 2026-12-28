package com.bupa.careflow.ai.brief;

import com.bupa.careflow.ai.brief.dto.Brief;
import com.bupa.careflow.ai.brief.dto.BriefRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** For care-core only. InternalKeyInterceptor checks the key. */
@RestController
public class BriefController {

    private final SummaryProvider summaryProvider;

    public BriefController(SummaryProvider summaryProvider) {
        this.summaryProvider = summaryProvider;
    }

    @PostMapping("/internal/brief")
    public Brief write(@Valid @RequestBody BriefRequest request) {
        return summaryProvider.write(request);
    }
}
