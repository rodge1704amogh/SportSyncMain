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

    // ---- Batch K: per-user state for broadcasts + dismiss -----------------
    // "read"/"dismissed" are the flags for a personal notification (audience =
    // one e-mail). Broadcasts (ALL_PLAYERS, ALL_ROLES, ...) are shared documents,
    // so who has read / dismissed them is tracked per e-mail instead.
    private boolean dismissed;
    private java.util.List<String> readBy = new java.util.ArrayList<>();
    private java.util.List<String> dismissedBy = new java.util.ArrayList<>();

    public boolean isDismissed() { return dismissed; }
    public void setDismissed(boolean dismissed) { this.dismissed = dismissed; }
    public java.util.List<String> getReadBy() { return readBy; }
    public void setReadBy(java.util.List<String> readBy) { this.readBy = readBy == null ? new java.util.ArrayList<>() : readBy; }
    public java.util.List<String> getDismissedBy() { return dismissedBy; }
    public void setDismissedBy(java.util.List<String> dismissedBy) { this.dismissedBy = dismissedBy == null ? new java.util.ArrayList<>() : dismissedBy; }

    /** True when the audience is one specific user (an e-mail) rather than a role broadcast. */
    @com.google.cloud.firestore.annotation.Exclude
    public boolean isPersonal() {
        return audience != null && audience.contains("@");
    }

    /** Read state as seen by {@code email} (personal flag or per-user list). */
    public boolean isReadFor(String email) {
        if (read) {
            return true;
        }
        return email != null && readBy != null && readBy.contains(email.trim().toLowerCase());
    }

    /** Dismissed state as seen by {@code email}. */
    public boolean isDismissedFor(String email) {
        if (dismissed) {
            return true;
        }
        return email != null && dismissedBy != null && dismissedBy.contains(email.trim().toLowerCase());
    }

    /** Flags the notification read for {@code email}; returns true if anything changed. */
    public boolean markReadFor(String email) {
        if (isReadFor(email)) {
            return false;
        }
        if (isPersonal() || email == null || email.trim().isEmpty()) {
            read = true;
        } else {
            if (readBy == null) {
                readBy = new java.util.ArrayList<>();
            }
            readBy.add(email.trim().toLowerCase());
        }
        return true;
    }

    /** Hides the notification for {@code email}; returns true if anything changed. */
    public boolean dismissFor(String email) {
        if (isDismissedFor(email)) {
            return false;
        }
        markReadFor(email);
        if (isPersonal() || email == null || email.trim().isEmpty()) {
            dismissed = true;
        } else {
            if (dismissedBy == null) {
                dismissedBy = new java.util.ArrayList<>();
            }
            dismissedBy.add(email.trim().toLowerCase());
        }
        return true;
    }
}
