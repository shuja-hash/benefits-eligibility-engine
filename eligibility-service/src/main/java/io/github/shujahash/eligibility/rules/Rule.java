package io.github.shujahash.eligibility.rules;

import java.util.Optional;

@FunctionalInterface
public interface Rule {
    /** Returns a determination if this rule decides the case, or empty to pass it on. */
    Optional<Determination> evaluate(Applicant applicant, StatePolicy policy);
}
