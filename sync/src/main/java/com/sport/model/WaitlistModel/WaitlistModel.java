package com.sport.model.WaitlistModel;

/**
 * One player's entry in a venue slot waitlist (FIFO queue).
 *
 * <p>Status flow: WAITING -&gt; OFFERED (a slot opened; held for a short window)
 * -&gt; BOOKED (claimed or auto-booked) / EXPIRED (window lapsed, offer cascades
 * to the next player) / CANCELLED (user left the queue).
 */
public class WaitlistModel {

    public static final String WAITING = "WAITING";
    public static final String OFFERED = "OFFERED";
    public static final String BOOKED = "BOOKED";
    public static final String EXPIRED = "EXPIRED";
    public static final String CANCELLED = "CANCELLED";

    public static final String NOTIFY_ONLY = "NOTIFY_ONLY";
    public static final String AUTO_BOOK = "AUTO_BOOK";

    private String id;
    private String slotKey;          // venue|date|slot  (compound key per spec)
    private String venueName;
    private String sport;
    private String bookingDate;
    private String timeSlot;
    private int durationHours;
    private int playerCount;
    private int price;
    private String userEmail;
    private String userName;
    private int position;
    private String mode;             // NOTIFY_ONLY | AUTO_BOOK
    private int maxBudget;
    private String status;
    private long joinedAt;
    private long offerExpiresAt;     // epoch millis, 0 while WAITING
    private String bookingId;        // set once BOOKED

    public WaitlistModel() {
    }

    public WaitlistModel(String id, String slotKey, String venueName, String sport,
                         String bookingDate, String timeSlot, int durationHours, int playerCount,
                         int price, String userEmail, String userName, int position,
                         String mode, int maxBudget, String status, long joinedAt) {
        this.id = id;
        this.slotKey = slotKey;
        this.venueName = venueName;
        this.sport = sport;
        this.bookingDate = bookingDate;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.playerCount = playerCount;
        this.price = price;
        this.userEmail = userEmail;
        this.userName = userName;
        this.position = position;
        this.mode = mode;
        this.maxBudget = maxBudget;
        this.status = status;
        this.joinedAt = joinedAt;
    }

    public boolean isActive() {
        return WAITING.equals(status) || OFFERED.equals(status);
    }

    // ----- getters / setters -----
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSlotKey() { return slotKey; }
    public void setSlotKey(String slotKey) { this.slotKey = slotKey; }
    public String getVenueName() { return venueName; }
    public void setVenueName(String venueName) { this.venueName = venueName; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public int getPlayerCount() { return playerCount; }
    public void setPlayerCount(int playerCount) { this.playerCount = playerCount; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public int getMaxBudget() { return maxBudget; }
    public void setMaxBudget(int maxBudget) { this.maxBudget = maxBudget; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
    public long getOfferExpiresAt() { return offerExpiresAt; }
    public void setOfferExpiresAt(long offerExpiresAt) { this.offerExpiresAt = offerExpiresAt; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
}
