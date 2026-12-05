package io.github.shujahash.eligibility.rules;

import java.util.Optional;

/** Fallback: subject, not exempt, not shown compliant. */
public class VerificationRule implements Rule {
    @Override
    public Optional<Determination> evaluate(Applicant a, StatePolicy p) {
        if (a.verificationNoticeExpired()) {
            return Optional.of(new Determination(Outcome.NON_COMPLIANT,
                    "Compliance not shown within the 30-day notice period"));
        }
        return Optional.of(new Determination(Outcome.PENDING_VERIFICATION,
                "Compliance not yet shown; 30-day notice issued"));
    }
}
