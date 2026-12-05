package io.github.shujahash.eligibility.persistence;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CaseNumbersTest {

    @Test
    void padsSequenceToSixDigits() {
        assertThat(CaseNumbers.format(2026, 1001)).isEqualTo("CASE-2026-001001");
    }

    @Test
    void keepsLargeSequencesIntact() {
        assertThat(CaseNumbers.format(2027, 1234567)).isEqualTo("CASE-2027-1234567");
    }
}
