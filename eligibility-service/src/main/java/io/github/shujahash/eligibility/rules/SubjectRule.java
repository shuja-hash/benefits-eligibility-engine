package io.github.shujahash.eligibility.rules;

import java.util.Optional;

public class SubjectRule implements Rule {
    @Override
    public Optional<Determination> evaluate(Applicant a, StatePolicy p) {
        String reason = null;
        if (a.age() < 19 || a.age() > 64) reason = "Age " + a.age() + " is outside 19-64";
        else if (!a.inExpansionGroup()) reason = "Not in the adult expansion group";
        else if (a.pregnant()) reason = "Pregnant";
        else if (a.onMedicare()) reason = "Enrolled in Medicare";

        return reason == null
                ? Optional.empty()
                : Optional.of(new Determination(Outcome.NOT_SUBJECT, reason));
    }
}
