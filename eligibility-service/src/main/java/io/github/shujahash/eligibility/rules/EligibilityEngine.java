package io.github.shujahash.eligibility.rules;

import java.util.List;
import java.util.Optional;

public class EligibilityEngine {

    private final List<Rule> rules;

    public EligibilityEngine() {
        this(List.of(
                new SubjectRule(),
                new MandatoryExemptionRule(),
                new HardshipExemptionRule(),
                new ComplianceRule(),
                new VerificationRule()));
    }

    public EligibilityEngine(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    /** Runs rules in order; the first one that decides wins. */
    public Determination determine(Applicant applicant, StatePolicy policy) {
        return rules.stream()
                .map(rule -> rule.evaluate(applicant, policy))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No rule produced a determination"));
    }
}
