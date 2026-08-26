package com.sport.model.SupportModel;

public class SupportModel {
    private String ticketId;
    private String userEmail;
    private String userName;
    private String category;
    private String message;
    private String status;
    private String createdAt;

    public SupportModel() {
    }

    public SupportModel(String ticketId, String userEmail, String userName, String category,
                        String message, String status, String createdAt) {
        this.ticketId = ticketId;
        this.userEmail = userEmail;
        this.userName = userName;
        this.category = category;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
