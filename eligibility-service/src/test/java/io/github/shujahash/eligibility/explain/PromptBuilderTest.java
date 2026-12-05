package io.github.shujahash.eligibility.explain;

import io.github.shujahash.eligibility.api.DeterminationResponse;
import io.github.shujahash.eligibility.notice.NoticeResponse;
import io.github.shujahash.eligibility.rules.Outcome;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PromptBuilderTest {

    private final DeterminationResponse pending = new DeterminationResponse(
            UUID.randomUUID(), "CASE-2026-001001", Outcome.PENDING_VERIFICATION,
            "Compliance not yet shown; 30-day notice issued", Instant.now());

    private final NoticeResponse notice = new NoticeResponse(UUID.randomUUID(), pending.id(),
            "VERIFICATION_REQUEST", LocalDate.of(2027, 1, 4));

    @Test
    void promptCarriesEngineFactsNoticeDateAndNextStep() {
        String prompt = PromptBuilder.userPrompt(pending, notice);

        assertThat(prompt)
                .contains("PENDING_VERIFICATION (meaning: we have not yet confirmed")
                .contains("Compliance not yet shown")
                .contains("Next step: Send proof that you met the requirement for the month being checked, by 2027-01-04.")
                .contains("$580");
    }

    @Test
    void systemPromptForbidsChangingTheDecision() {
        assertThat(PromptBuilder.SYSTEM_PROMPT)
                .contains("Do not change")
                .contains("Use only the facts given")
                .contains("next 30 days")
                .contains("not an application");
    }

    @Test
    void templateFallbackUsesTheSameNextStep() {
        assertThat(ExplanationService.template(pending, notice))
                .contains("by 2027-01-04")
                .doesNotContain("next 30 days");
    }
}
