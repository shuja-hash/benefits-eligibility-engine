package io.github.shujahash.eligibility.explain;

import io.github.shujahash.eligibility.notice.NoticeResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OutputGuardTest {

    private final NoticeResponse notice = new NoticeResponse(UUID.randomUUID(), UUID.randomUUID(),
            "VERIFICATION_REQUEST", LocalDate.of(2027, 1, 4));

    @Test
    void acceptsTextThatOnlyUsesGivenFacts() {
        String text = "You can earn at least $580 a month. Send proof by January 4, 2027.";
        assertThat(OutputGuard.isFaithful(text, notice)).isTrue();
    }

    @Test
    void rejectsInventedAmount() {
        assertThat(OutputGuard.isFaithful("You must earn $1,200 a month.", notice)).isFalse();
    }

    @Test
    void rejectsInventedYear() {
        assertThat(OutputGuard.isFaithful("Respond by March 1, 2028.", notice)).isFalse();
    }

    @Test
    void rejectsAnyYearWhenThereIsNoNotice() {
        assertThat(OutputGuard.isFaithful("This started in 2026.", null)).isFalse();
    }

    @Test
    void rejectsThirtyDayMisstatement() {
        assertThat(OutputGuard.isFaithful("You need 80 hours for the next 30 days.", notice)).isFalse();
    }

    @Test
    void rejectsApplicationProcessingMisstatement() {
        assertThat(OutputGuard.isFaithful(
                "You're waiting for your Medicaid application to be processed.", notice)).isFalse();
    }
}
