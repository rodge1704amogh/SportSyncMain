package com.sport.model.VerificationModel;

/**
 * Who submitted a verification request. Replaces the scattered
 * {@code "COACH"} / {@code "PARTNER"} string comparisons. Stored in Firestore
 * as {@link #name()} so existing documents keep working.
 */
public enum ApplicantType {
    COACH("Coach", "KYC form"),
    PARTNER("Partner", "venue onboarding form");

    private final String label;
    private final String formName;

    ApplicantType(String label, String formName) {
        this.label = label;
        this.formName = formName;
    }

    public String label() {
        return label;
    }

    /** What the applicant's submission is called in UI copy. */
    public String formName() {
        return formName;
    }

    /** Tolerant parse; anything unrecognised is treated as COACH (the historical default). */
    public static ApplicantType from(String raw) {
        if (raw != null && raw.trim().equalsIgnoreCase(PARTNER.name())) {
            return PARTNER;
        }
        return COACH;
    }

    public boolean matches(String raw) {
        return from(raw) == this;
    }
}
