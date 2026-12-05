package io.github.shujahash.eligibility.rules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EligibilityEngineTest {

    private final EligibilityEngine engine = new EligibilityEngine();
    private final StatePolicy policy = StatePolicy.defaults();

    private static Applicant adult(Set<Exemption> exemptions, MonthlyActivity activity, boolean noticeExpired) {
        return new Applicant(30, true, false, false, exemptions, activity, noticeExpired);
    }

    private static MonthlyActivity hours(int work, int community) {
        return new MonthlyActivity(work, community, 0, false, BigDecimal.ZERO);
    }

    private static MonthlyActivity income(String amount) {
        return new MonthlyActivity(0, 0, 0, false, new BigDecimal(amount));
    }

    @ParameterizedTest
    @CsvSource({"18, NOT_SUBJECT", "19, PENDING_VERIFICATION", "64, PENDING_VERIFICATION", "65, NOT_SUBJECT"})
    void ageBoundaries(int age, Outcome expected) {
        Applicant a = new Applicant(age, true, false, false, Set.of(), null, false);
        assertThat(engine.determine(a, policy).outcome()).isEqualTo(expected);
    }

    @Test
    void medicareEnrolleeIsNotSubject() {
        Applicant a = new Applicant(40, true, false, true, Set.of(), null, false);
        assertThat(engine.determine(a, policy).outcome()).isEqualTo(Outcome.NOT_SUBJECT);
    }

    @Test
    void pregnantPersonIsNotSubject() {
        Applicant a = new Applicant(28, true, true, false, Set.of(), null, false);
        assertThat(engine.determine(a, policy).outcome()).isEqualTo(Outcome.NOT_SUBJECT);
    }

    @Test
    void mandatoryExemptionWins() {
        Determination d = engine.determine(adult(Set.of(Exemption.MEDICALLY_FRAIL), null, true), policy);
        assertThat(d.outcome()).isEqualTo(Outcome.EXEMPT);
        assertThat(d.reason()).contains("MEDICALLY_FRAIL");
    }

    @Test
    void exemptionIsCheckedBeforeCompliance() {
        Determination d = engine.determine(adult(Set.of(Exemption.PARENT_OR_CARETAKER), hours(100, 0), false), policy);
        assertThat(d.outcome()).isEqualTo(Outcome.EXEMPT);
    }

    @Test
    void hardshipIgnoredWhenStateDoesNotAllowIt() {
        Applicant a = adult(Set.of(Exemption.DISASTER_COUNTY), null, false);
        assertThat(engine.determine(a, policy).outcome()).isEqualTo(Outcome.PENDING_VERIFICATION);
    }

    @Test
    void hardshipAppliesWhenStateAllowsIt() {
        StatePolicy lenient = new StatePolicy(new BigDecimal("7.25"), 80, Set.of(Exemption.DISASTER_COUNTY));
        Applicant a = adult(Set.of(Exemption.DISASTER_COUNTY), null, false);
        assertThat(engine.determine(a, lenient).outcome()).isEqualTo(Outcome.EXEMPT);
    }

    @Test
    void combinedHoursReachingEightyAreCompliant() {
        assertThat(engine.determine(adult(Set.of(), hours(50, 30), false), policy).outcome())
                .isEqualTo(Outcome.COMPLIANT);
    }

    @Test
    void seventyNineHoursIsNotEnough() {
        assertThat(engine.determine(adult(Set.of(), hours(50, 29), false), policy).outcome())
                .isEqualTo(Outcome.PENDING_VERIFICATION);
    }

    @Test
    void incomeThresholdIsInclusive() {
        assertThat(policy.incomeThreshold()).isEqualByComparingTo("580");
        assertThat(engine.determine(adult(Set.of(), income("580.00"), false), policy).outcome())
                .isEqualTo(Outcome.COMPLIANT);
        assertThat(engine.determine(adult(Set.of(), income("579.99"), false), policy).outcome())
                .isEqualTo(Outcome.PENDING_VERIFICATION);
    }

    @Test
    void halfTimeStudentIsCompliant() {
        MonthlyActivity student = new MonthlyActivity(0, 0, 0, true, null);
        assertThat(engine.determine(adult(Set.of(), student, false), policy).outcome())
                .isEqualTo(Outcome.COMPLIANT);
    }

    @Test
    void expiredNoticeWithoutComplianceIsNonCompliant() {
        assertThat(engine.determine(adult(Set.of(), null, true), policy).outcome())
                .isEqualTo(Outcome.NON_COMPLIANT);
    }
}
