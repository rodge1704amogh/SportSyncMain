package com.sport.model.VerificationModel;

/**
 * Lifecycle of a coach KYC / partner onboarding request.
 *
 * <pre>
 *   PENDING ──approve──▶ APPROVED ──edit──▶ PENDING_CHANGES ──approve──▶ APPROVED (drafts published)
 *      │                                          │
 *      └──reject──▶ REJECTED                      └──reject──▶ APPROVED (drafts discarded)
 * </pre>
 *
 * Stored in Firestore as its {@link #name()} string, so the wire format is
 * unchanged from the old free-text status field. Use {@link #from(String)}
 * to read it back tolerantly (null / unknown / different case → PENDING).
 */
public enum VerificationStatus {
    PENDING("Under review", false, true),
    APPROVED("Live", true, false),
    REJECTED("Rejected", false, false),
    PENDING_CHANGES("Changes awaiting approval", true, true);

    private final String label;
    private final boolean accountLive;
    private final boolean needsAdminAction;

    VerificationStatus(String label, boolean accountLive, boolean needsAdminAction) {
        this.label = label;
        this.accountLive = accountLive;
        this.needsAdminAction = needsAdminAction;
    }

    /** Human-readable text for badges and banners. */
    public String label() {
        return label;
    }

    /** True when the applicant can log in / their listing is visible to players. */
    public boolean isAccountLive() {
        return accountLive;
    }

    /** True when the request should sit in the admin's "pending" bucket. */
    public boolean needsAdminAction() {
        return needsAdminAction;
    }

    /** True when the owner may propose edits (only live accounts can be edited). */
    public boolean isEditable() {
        return accountLive;
    }

    /** Tolerant parse: null, blank, unknown or lower-case input → PENDING. */
    public static VerificationStatus from(String raw) {
        if (raw == null) {
            return PENDING;
        }
        String s = raw.trim().toUpperCase(java.util.Locale.ROOT).replace(' ', '_').replace('-', '_');
        for (VerificationStatus v : values()) {
            if (v.name().equals(s)) {
                return v;
            }
        }
        return PENDING;
    }

    /** True when {@code raw} parses to this status (case/whitespace tolerant). */
    public boolean matches(String raw) {
        return from(raw) == this;
    }
}
