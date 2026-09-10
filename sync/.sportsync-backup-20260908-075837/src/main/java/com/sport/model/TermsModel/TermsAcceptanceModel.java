package com.sport.model.TermsModel;

/**
 * One account's acceptance of the role-specific Terms &amp; Conditions.
 * Plain getter/setter bean (no computed getters) so the Firestore mapper can
 * round-trip it unchanged.
 */
public class TermsAcceptanceModel {
    private String role;            // PLAYER / COACH / PARTNER
    private String email;           // account email (lower-case)
    private String version;         // terms version that was accepted, e.g. "1.0"
    private String acceptedAt;      // "dd MMM yyyy, hh:mm a"
    private long acceptedAtMillis;  // epoch millis of the same instant

    public TermsAcceptanceModel() {
    }

    public TermsAcceptanceModel(String role, String email, String version, String acceptedAt, long acceptedAtMillis) {
        this.role = role;
        this.email = email;
        this.version = version;
        this.acceptedAt = acceptedAt;
        this.acceptedAtMillis = acceptedAtMillis;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(String acceptedAt) { this.acceptedAt = acceptedAt; }
    public long getAcceptedAtMillis() { return acceptedAtMillis; }
    public void setAcceptedAtMillis(long acceptedAtMillis) { this.acceptedAtMillis = acceptedAtMillis; }
}
