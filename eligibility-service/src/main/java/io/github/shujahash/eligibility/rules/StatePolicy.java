package io.github.shujahash.eligibility.rules;

import java.math.BigDecimal;
import java.util.Set;

public record StatePolicy(
        BigDecimal federalMinimumWage,
        int requiredHours,
        Set<Exemption> allowedHardshipExemptions) {

    public StatePolicy {
        allowedHardshipExemptions = allowedHardshipExemptions == null
                ? Set.of() : Set.copyOf(allowedHardshipExemptions);
    }

    public static StatePolicy defaults() {
        return new StatePolicy(new BigDecimal("7.25"), 80, Set.of());
    }

    public BigDecimal incomeThreshold() {
        return federalMinimumWage.multiply(BigDecimal.valueOf(requiredHours));
    }
}
