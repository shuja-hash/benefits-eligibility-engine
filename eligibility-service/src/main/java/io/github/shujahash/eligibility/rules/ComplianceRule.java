package io.github.shujahash.eligibility.rules;

import java.util.Optional;

public class ComplianceRule implements Rule {
    @Override
    public Optional<Determination> evaluate(Applicant a, StatePolicy p) {
        MonthlyActivity m = a.activity();
        if (m == null) return Optional.empty();

        if (m.halfTimeStudent()) {
            return compliant("Enrolled in school at least half time");
        }
        if (m.totalHours() >= p.requiredHours()) {
            return compliant(m.totalHours() + " qualifying hours (need " + p.requiredHours() + ")");
        }
        if (m.monthlyIncome().compareTo(p.incomeThreshold()) >= 0) {
            return compliant("Monthly income " + m.monthlyIncome()
                    + " meets threshold " + p.incomeThreshold());
        }
        return Optional.empty();
    }

    private static Optional<Determination> compliant(String reason) {
        return Optional.of(new Determination(Outcome.COMPLIANT, reason));
    }
}
