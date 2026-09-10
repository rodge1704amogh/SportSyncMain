package com.sport.model.PlayerModel;

public class BookingModel {
    private String bookingId;
    private String playerName;
    private String playerEmail;
    private String venueName;
    private String sport;
    private String bookingDate;
    private String timeSlot;
    private int durationHours;
    private int playerCount;
    private int amount;
    private String status;
    private String paymentStatus;
    private String bookedAt;
    private String paymentLinkId;   // Razorpay payment link id (plink_...) once checkout started
    private String paymentLinkUrl;  // its hosted page, so a returning player re-opens the same page
    private String paymentRef;      // Razorpay payment id when verified PAID

    public BookingModel() {
    }

    // Old constructor kept so existing code still compiles
    public BookingModel(String bookingId, String playerName, String venueName, String sport,
                        String bookingDate, String timeSlot, int durationHours, int playerCount,
                        int amount, String status, String paymentStatus, String bookedAt) {
        this(bookingId, playerName, "", venueName, sport, bookingDate, timeSlot,
                durationHours, playerCount, amount, status, paymentStatus, bookedAt);
    }

    // New constructor with playerEmail
    public BookingModel(String bookingId, String playerName, String playerEmail, String venueName, String sport,
                        String bookingDate, String timeSlot, int durationHours, int playerCount,
                        int amount, String status, String paymentStatus, String bookedAt) {
        this.bookingId = bookingId;
        this.playerName = playerName;
        this.playerEmail = playerEmail;
        this.venueName = venueName;
        this.sport = sport;
        this.bookingDate = bookingDate;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.playerCount = playerCount;
        this.amount = amount;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.bookedAt = bookedAt;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPlayerEmail() {
        return playerEmail;
    }

    public void setPlayerEmail(String playerEmail) {
        this.playerEmail = playerEmail;
    }

    public String getVenueName() {
        return venueName;
    }

    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = durationHours;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getBookedAt() {
        return bookedAt;
    }

    public void setBookedAt(String bookedAt) {
        this.bookedAt = bookedAt;
    }

    public String getPaymentLinkId() { return paymentLinkId; }
    public void setPaymentLinkId(String paymentLinkId) { this.paymentLinkId = paymentLinkId; }
    public String getPaymentLinkUrl() { return paymentLinkUrl; }
    public void setPaymentLinkUrl(String paymentLinkUrl) { this.paymentLinkUrl = paymentLinkUrl; }
    public String getPaymentRef() { return paymentRef; }
    public void setPaymentRef(String paymentRef) { this.paymentRef = paymentRef; }
}
