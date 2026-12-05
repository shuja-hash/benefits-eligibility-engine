package io.github.shujahash.eligibility.rules;

import java.util.Set;

public record Applicant(
        int age,
        boolean inExpansionGroup,
        boolean pregnant,
        boolean onMedicare,
        Set<Exemption> exemptions,
        MonthlyActivity activity,          // null = not reported yet
        boolean verificationNoticeExpired) {

    public Applicant {
        exemptions = exemptions == null ? Set.of() : Set.copyOf(exemptions);
    }
}
