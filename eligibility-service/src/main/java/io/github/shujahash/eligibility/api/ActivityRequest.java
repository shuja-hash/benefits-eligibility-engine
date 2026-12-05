package io.github.shujahash.eligibility.api;

import io.github.shujahash.eligibility.rules.MonthlyActivity;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ActivityRequest(
        @PositiveOrZero Integer workHours,
        @PositiveOrZero Integer communityServiceHours,
        @PositiveOrZero Integer workProgramHours,
        Boolean halfTimeStudent,
        @PositiveOrZero BigDecimal monthlyIncome) {

    // Missing hours count as 0, missing student flag as false
    public ActivityRequest {
        workHours = workHours == null ? 0 : workHours;
        communityServiceHours = communityServiceHours == null ? 0 : communityServiceHours;
        workProgramHours = workProgramHours == null ? 0 : workProgramHours;
        halfTimeStudent = Boolean.TRUE.equals(halfTimeStudent);
    }

    MonthlyActivity toDomain() {
        return new MonthlyActivity(workHours, communityServiceHours, workProgramHours,
                halfTimeStudent, monthlyIncome);
    }
}
