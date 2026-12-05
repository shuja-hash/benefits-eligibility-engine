package io.github.shujahash.eligibility.rules;

import java.math.BigDecimal;

public record MonthlyActivity(
        int workHours,
        int communityServiceHours,
        int workProgramHours,
        boolean halfTimeStudent,
        BigDecimal monthlyIncome) {

    public MonthlyActivity {
        if (workHours < 0 || communityServiceHours < 0 || workProgramHours < 0) {
            throw new IllegalArgumentException("Hours cannot be negative");
        }
        monthlyIncome = monthlyIncome == null ? BigDecimal.ZERO : monthlyIncome;
    }

    public int totalHours() {
        return workHours + communityServiceHours + workProgramHours;
    }
}
