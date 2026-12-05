package io.github.shujahash.eligibility.rules;

import java.util.Arrays;
import java.util.Optional;

public class HardshipExemptionRule implements Rule {
    @Override
    public Optional<Determination> evaluate(Applicant a, StatePolicy p) {
        return Arrays.stream(Exemption.values())
                .filter(e -> !e.isMandatory())
                .filter(a.exemptions()::contains)
                .filter(p.allowedHardshipExemptions()::contains)
                .findFirst()
                .map(e -> new Determination(Outcome.EXEMPT, "Hardship exemption: " + e));
    }
}
