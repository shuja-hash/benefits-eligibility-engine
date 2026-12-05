package io.github.shujahash.eligibility.explain;

import io.github.shujahash.eligibility.api.DeterminationResponse;
import io.github.shujahash.eligibility.api.DeterminationService;
import io.github.shujahash.eligibility.notice.NoticeResponse;
import io.github.shujahash.eligibility.notice.NoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class ExplanationService {

    private static final Logger log = LoggerFactory.getLogger(ExplanationService.class);

    private final DeterminationService determinations;
    private final NoticeService notices;
    private final ExplanationModel model;

    public ExplanationService(DeterminationService determinations, NoticeService notices, ExplanationModel model) {
        this.determinations = determinations;
        this.notices = notices;
        this.model = model;
    }

    public Optional<ExplanationResponse> explain(UUID determinationId) {
        return determinations.find(determinationId).map(determination -> {
            NoticeResponse notice = notices.findForDetermination(determinationId).orElse(null);
            try {
                String text = model.complete(PromptBuilder.SYSTEM_PROMPT,
                        PromptBuilder.userPrompt(determination, notice));
                if (OutputGuard.isFaithful(text, notice)) {
                    return new ExplanationResponse(text, "AI", model.name());
                }
                log.warn("Model output failed the faithfulness check, using template. Output was: {}", text);
            } catch (Exception e) {
                // The AI is optional: if it is down or slow, the applicant still gets an explanation.
                log.warn("Explanation model unavailable, using template: {}", e.getMessage());
            }
            return new ExplanationResponse(template(determination, notice), "TEMPLATE", null);
        });
    }

    static String template(DeterminationResponse d, NoticeResponse notice) {
        String lead = switch (d.outcome()) {
            case NOT_SUBJECT -> "The work requirement does not apply to you. Reason: " + d.reason() + ".";
            case EXEMPT -> "You do not have to meet the work requirement. Reason: " + d.reason() + ".";
            case COMPLIANT -> "You met the work requirement for this month. Reason: " + d.reason() + ".";
            case PENDING_VERIFICATION -> "We could not confirm yet that you met the work requirement.";
            case NON_COMPLIANT -> "We did not receive proof that you met the work requirement within 30 days.";
        };
        return lead + " " + PromptBuilder.nextStep(d, notice);
    }
}
