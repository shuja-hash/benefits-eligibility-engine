package io.github.shujahash.eligibility.api;

import io.github.shujahash.eligibility.rules.Applicant;
import io.github.shujahash.eligibility.rules.Exemption;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record DeterminationRequest(
        @NotNull @Min(0) @Max(130) Integer age,
        Boolean inExpansionGroup,
        Boolean pregnant,
        Boolean onMedicare,
        Set<Exemption> exemptions,
        @Valid ActivityRequest activity,
        Boolean verificationNoticeExpired) {

    // Optional flags default to false when the client leaves them out
    public DeterminationRequest {
        inExpansionGroup = Boolean.TRUE.equals(inExpansionGroup);
        pregnant = Boolean.TRUE.equals(pregnant);
        onMedicare = Boolean.TRUE.equals(onMedicare);
        verificationNoticeExpired = Boolean.TRUE.equals(verificationNoticeExpired);
    }

    Applicant toApplicant() {
        return new Applicant(age, inExpansionGroup, pregnant, onMedicare, exemptions,
                activity == null ? null : activity.toDomain(),
                verificationNoticeExpired);
    }
}
