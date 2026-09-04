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

    // ---- Pending-change draft -------------------------------------------------
    // Approved partners/coaches can edit their form; the edit is stored here as
    // a draft (status -> "PENDING_CHANGES") and is only copied into the main
    // fields above once an admin approves it.
    private String draftSummary;
    private String draftSport;
    private String draftCity;
    private String draftPhone;
    private String draftOrgName;
    private String draftLocationUrl;
    private java.util.ArrayList<String> draftPhotos;
    private java.util.ArrayList<String> draftCertificates;

    public String getDraftSummary() { return draftSummary; }
    public void setDraftSummary(String draftSummary) { this.draftSummary = draftSummary; }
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
    public java.util.ArrayList<String> getDraftPhotos() { return draftPhotos; }
    public void setDraftPhotos(java.util.ArrayList<String> draftPhotos) { this.draftPhotos = draftPhotos; }
    public java.util.ArrayList<String> getDraftCertificates() { return draftCertificates; }
    public void setDraftCertificates(java.util.ArrayList<String> draftCertificates) { this.draftCertificates = draftCertificates; }

    /** True while an approved user has submitted edits waiting for admin review. */
    public boolean hasPendingDraft() {
        return draftSummary != null || draftSport != null || draftCity != null
                || draftPhone != null || draftOrgName != null || draftLocationUrl != null
                || draftPhotos != null || draftCertificates != null;
    }
}
