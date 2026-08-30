package com.sport.model.VerificationModel;

public class VerificationModel {
    private String type;
    private String name;
    private String email;
    private String summary;
    private String status;
    private String submittedAt;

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
}
