package com.sport.model.VerificationModel;

public class VerificationModel {
    private String type;
    private String name;
    private String email;
    private String summary;
    private String status;
    private String submittedAt;

    // Account-provisioning details (captured on the KYC / onboarding form).
    // These let the admin create a real login account when approving.
    private String password;   // chosen by the applicant; used for login on approval
    private String sport;      // coach primary sport (or partner sport)
    private String city;       // location / city
    private String phone;      // contact number
    private String orgName;    // partner venue/business name
    private String locationUrl; // Google Maps link for the venue
    private String imageData;   // legacy: first/primary photo
    private java.util.ArrayList<String> photos; // all uploaded venue photos

    // Coach KYC documents (admin-only review; not shown to players).
    private String idProofImage;                 // uploaded ID proof (Aadhaar/PAN)
    private java.util.ArrayList<String> certificates; // uploaded certification photos

    // ------------------------------------------------------------------
    // Draft (proposed) edits. When an approved coach/partner edits their
    // form from "My KYC Form" / "My Onboarding", the changes are parked here
    // and status flips to PENDING_CHANGES. Nothing below is live until an
    // admin approves, at which point the drafts are copied onto the real
    // fields above (and the coach/business/venue records) and cleared.
    // ------------------------------------------------------------------
    private String draftSport;
    private String draftCity;
    private String draftPhone;
    private String draftOrgName;
    private String draftLocationUrl;
    private String draftSummary;
    private java.util.ArrayList<String> draftPhotos;       // partner: replacement venue photos
    private java.util.ArrayList<String> draftCertificates; // coach: replacement certificates
    private String changesRequestedAt;

    public VerificationModel() {
    }

    public VerificationModel(String type, String name, String email, String summary, String status, String submittedAt) {
        this.type = type;
        this.name = name;
        this.email = email;
        this.summary = summary;
        this.status = status;
        this.submittedAt = submittedAt;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getOrgName() { return orgName; }
    public void setOrgName(String orgName) { this.orgName = orgName; }
    public String getLocationUrl() { return locationUrl; }
    public void setLocationUrl(String locationUrl) { this.locationUrl = locationUrl; }
    public String getImageData() {
        if ((imageData == null || imageData.isEmpty()) && photos != null && !photos.isEmpty()) {
            return photos.get(0);
        }
        return imageData;
    }
    public void setImageData(String imageData) { this.imageData = imageData; }
    public java.util.ArrayList<String> getPhotos() { return photos; }
    public void setPhotos(java.util.ArrayList<String> photos) {
        this.photos = photos;
        if (photos != null && !photos.isEmpty()) {
            this.imageData = photos.get(0);
        }
    }

    public String getIdProofImage() { return idProofImage; }
    public void setIdProofImage(String idProofImage) { this.idProofImage = idProofImage; }
    public java.util.ArrayList<String> getCertificates() { return certificates; }
    public void setCertificates(java.util.ArrayList<String> certificates) {
        this.certificates = certificates;
    }

    // --- draft edits -------------------------------------------------------
    public String getDraftSport() { return draftSport; }
    public void setDraftSport(String draftSport) { this.draftSport = draftSport; }
    public String getDraftCity() { return draftCity; }
    public void setDraftCity(String draftCity) { this.draftCity = draftCity; }
    public String getDraftPhone() { return draftPhone; }
    public void setDraftPhone(String draftPhone) { this.draftPhone = draftPhone; }
    public String getDraftOrgName() { return draftOrgName; }
    public void setDraftOrgName(String draftOrgName) { this.draftOrgName = draftOrgName; }
    public String getDraftLocationUrl() { return draftLocationUrl; }
    public void setDraftLocationUrl(String draftLocationUrl) { this.draftLocationUrl = draftLocationUrl; }
    public String getDraftSummary() { return draftSummary; }
    public void setDraftSummary(String draftSummary) { this.draftSummary = draftSummary; }
    public java.util.ArrayList<String> getDraftPhotos() { return draftPhotos; }
    public void setDraftPhotos(java.util.ArrayList<String> draftPhotos) { this.draftPhotos = draftPhotos; }
    public java.util.ArrayList<String> getDraftCertificates() { return draftCertificates; }
    public void setDraftCertificates(java.util.ArrayList<String> draftCertificates) {
        this.draftCertificates = draftCertificates;
    }
    public String getChangesRequestedAt() { return changesRequestedAt; }
    public void setChangesRequestedAt(String changesRequestedAt) { this.changesRequestedAt = changesRequestedAt; }

    // --- typed views over the string fields (Firestore keeps storing strings) ---

    /** Parsed status; never null (unknown / blank → PENDING). Excluded from Firestore. */
    @com.google.cloud.firestore.annotation.Exclude
    public VerificationStatus statusEnum() {
        return VerificationStatus.from(status);
    }

    /**
     * Typed status setter. Deliberately NOT named setStatus: Firestore's bean
     * mapper rejects classes with overloaded setters, so an overload would
     * break every cloud write of this model.
     */
    @com.google.cloud.firestore.annotation.Exclude
    public void applyStatus(VerificationStatus status) {
        this.status = status == null ? null : status.name();
    }

    /** Parsed applicant type; never null. Excluded from Firestore. */
    @com.google.cloud.firestore.annotation.Exclude
    public ApplicantType typeEnum() {
        return ApplicantType.from(type);
    }

    /** True when the applicant has proposed edits that an admin has not yet decided on. */
    @com.google.cloud.firestore.annotation.Exclude
    public boolean hasPendingChanges() {
        return statusEnum() == VerificationStatus.PENDING_CHANGES;
    }

    /** True when the owner may propose edits (APPROVED or PENDING_CHANGES). */
    @com.google.cloud.firestore.annotation.Exclude
    public boolean isEditable() {
        return statusEnum().isEditable();
    }

    /**
     * Every editable field, as "live value vs. proposed value" pairs. This is
     * the single place that knows which fields can be edited; the admin diff
     * panel, the applicant's "proposed changes" card and the publish step all
     * iterate this list, so adding a new editable field means adding one
     * entry here (plus its draft getter/setter) and nothing else.
     */
    @com.google.cloud.firestore.annotation.Exclude
    public java.util.List<FieldChange> fieldChanges() {
        java.util.List<FieldChange> all = new java.util.ArrayList<>();
        all.add(new FieldChange("Venue name", orgName, draftOrgName));
        all.add(new FieldChange("Sport", sport, draftSport));
        all.add(new FieldChange("City", city, draftCity));
        all.add(new FieldChange("Phone", phone, draftPhone));
        all.add(new FieldChange("Google Maps", locationUrl, draftLocationUrl));
        all.add(new FieldChange("Details", summary, draftSummary));
        return all;
    }

    /** Only the pairs where the applicant actually proposed something different. */
    @com.google.cloud.firestore.annotation.Exclude
    public java.util.List<FieldChange> changedFields() {
        java.util.List<FieldChange> out = new java.util.ArrayList<>();
        for (FieldChange c : fieldChanges()) {
            if (c.isChanged()) {
                out.add(c);
            }
        }
        return out;
    }

    /** Replacement images proposed by the applicant (certificates for coaches, photos for partners). */
    @com.google.cloud.firestore.annotation.Exclude
    public java.util.List<String> draftImages() {
        java.util.ArrayList<String> imgs = typeEnum() == ApplicantType.COACH ? draftCertificates : draftPhotos;
        return imgs == null ? java.util.Collections.emptyList() : imgs;
    }

    /** One editable field: its live value and the value the applicant proposed. */
    public static final class FieldChange {
        private final String label;
        private final String live;
        private final String proposed;

        FieldChange(String label, String live, String proposed) {
            this.label = label;
            this.live = live;
            this.proposed = proposed;
        }

        public String getLabel() { return label; }
        public String getLive() { return live; }
        public String getProposed() { return proposed; }

        /** A field counts as changed only if a non-blank draft differs from the live value. */
        public boolean isChanged() {
            if (proposed == null || proposed.trim().isEmpty()) {
                return false;
            }
            return !proposed.trim().equals(live == null ? "" : live.trim());
        }
    }

    /** Wipes every draft field (used after an admin approves or rejects the edits). */
    public void clearDrafts() {
        draftSport = null;
        draftCity = null;
        draftPhone = null;
        draftOrgName = null;
        draftLocationUrl = null;
        draftSummary = null;
        draftPhotos = null;
        draftCertificates = null;
        changesRequestedAt = null;
    }
}
