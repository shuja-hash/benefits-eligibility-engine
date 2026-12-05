package io.github.shujahash.eligibility.rules;

public enum Exemption {
    // Mandatory: every state must honor these
    FORMER_FOSTER_YOUTH(true),
    AMERICAN_INDIAN_ALASKA_NATIVE(true),
    PARENT_OR_CARETAKER(true),
    DISABLED_VETERAN(true),
    MEDICALLY_FRAIL(true),
    MEETS_TANF_OR_SNAP_WORK_REQUIREMENT(true),
    IN_SUBSTANCE_USE_TREATMENT(true),
    INMATE(true),
    POSTPARTUM(true),

    // Optional hardship: only if the state allows it
    INPATIENT_OR_MEDICAL_TRAVEL(false),
    DISASTER_COUNTY(false),
    HIGH_UNEMPLOYMENT_COUNTY(false);

    private final boolean mandatory;

    Exemption(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public boolean isMandatory() {
        return mandatory;
    }
}
