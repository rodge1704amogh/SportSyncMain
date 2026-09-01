package com.sport.model.SlotModel;

public class SlotModel {
    private String slotId;
    private String providerType;   // "PARTNER" or "COACH"
    private String providerName;   // venue / coach name
    private String date;
    private String timeSlot;
    private String duration;
    private String sport;
    private String addedAt;

    public SlotModel() {
    }

    public SlotModel(String slotId, String providerType, String providerName,
                     String date, String timeSlot, String duration, String sport, String addedAt) {
        this.slotId = slotId;
        this.providerType = providerType;
        this.providerName = providerName;
        this.date = date;
        this.timeSlot = timeSlot;
        this.duration = duration;
        this.sport = sport;
        this.addedAt = addedAt;
    }

    public String getSlotId() { return slotId; }
    public void setSlotId(String slotId) { this.slotId = slotId; }

    public String getProviderType() { return providerType; }
    public void setProviderType(String providerType) { this.providerType = providerType; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getAddedAt() { return addedAt; }
    public void setAddedAt(String addedAt) { this.addedAt = addedAt; }
}
