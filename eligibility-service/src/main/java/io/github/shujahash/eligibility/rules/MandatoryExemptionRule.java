package io.github.shujahash.eligibility.rules;

import java.util.Arrays;
import java.util.Optional;

public class MandatoryExemptionRule implements Rule {
    @Override
    public Optional<Determination> evaluate(Applicant a, StatePolicy p) {
        return Arrays.stream(Exemption.values())          // enum order = deterministic result
                .filter(Exemption::isMandatory)
                .filter(a.exemptions()::contains)
                .findFirst()
                .map(e -> new Determination(Outcome.EXEMPT, "Mandatory exemption: " + e));
    }
}
