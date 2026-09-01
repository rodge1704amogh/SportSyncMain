package com.sport.model.NotificationModel;

public class NotificationModel {
    private String id;
    private String type;      // e.g. "NEW SLOT", "NEW TOURNAMENT", "BOOKING CONFIRMED"
    private String message;
    private String timeLabel; // human label, e.g. "2 minutes ago"
    private String color;     // accent hex
    private String audience;  // "ALL_PLAYERS", "ALL_ROLES" or a specific user email
    private boolean read;
    private long createdAt;   // epoch millis - used to keep cloud feeds newest-first

    public NotificationModel() {
    }

    public NotificationModel(String id, String type, String message, String timeLabel,
                             String color, String audience, boolean read) {
        this(id, type, message, timeLabel, color, audience, read, System.currentTimeMillis());
    }

    public NotificationModel(String id, String type, String message, String timeLabel,
                             String color, String audience, boolean read, long createdAt) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.timeLabel = timeLabel;
        this.color = color;
        this.audience = audience;
        this.read = read;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTimeLabel() { return timeLabel; }
    public void setTimeLabel(String timeLabel) { this.timeLabel = timeLabel; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getAudience() { return audience; }
    public void setAudience(String audience) { this.audience = audience; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    // Optional deep-link for an in-app "Book Now" button:
    // actionType = "VENUE_SLOT" (open Explore, actionRef = search query/venue name)
    //           or "COACH_SLOT" (open Find-a-Coach, actionRef = sport or "").
    private String actionType;
    private String actionRef;

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getActionRef() { return actionRef; }
    public void setActionRef(String actionRef) { this.actionRef = actionRef; }
}
