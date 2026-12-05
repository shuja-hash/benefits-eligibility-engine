package io.github.shujahash.eligibility.persistence;

/** Formats case numbers like CASE-2026-001001. */
public final class CaseNumbers {

    private CaseNumbers() {
    }

    public static String format(int year, long sequence) {
        return "CASE-%d-%06d".formatted(year, sequence);
    }
}
