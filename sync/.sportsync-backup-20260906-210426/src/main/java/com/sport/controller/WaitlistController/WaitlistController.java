package com.sport.controller.WaitlistController;

import com.sport.controller.PlayerController.BookingController;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.WaitlistDao.WaitlistDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.WaitlistModel.WaitlistModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Waitlist &amp; smart auto-booking engine (FIFO).
 *
 * <p>Players join a queue for a fully-booked venue slot. When the slot opens
 * (a cancellation frees it), the head of the queue is offered an exclusive
 * 10-minute hold; if it lapses the offer cascades to the next player. Players
 * who enabled AUTO_BOOK are booked instantly (zero-touch) as long as their
 * budget covers the price; otherwise they get the manual claim notification.
 *
 * <p>A single background timer drives expiry, cascading and promotion so the
 * queue resolves itself without the user refreshing. Persistence is the
 * in-memory {@link WaitlistDao} for this demo (mirrors the Firestore schema
 * in the feature spec).
 */
public class WaitlistController {

    /** Exclusive claim window for a manual offer. */
    public static final long OFFER_WINDOW_MS = 10 * 60 * 1000L;
    private static final long TICK_MS = 10 * 1000L;

    private static Timer engineTimer;

    /** Slot keys currently reserved by a live manual offer (hard hold). */
    private static final java.util.Set<String> heldSlots = java.util.concurrent.ConcurrentHashMap.newKeySet();

    static {
        // Resume the background engine as soon as any waitlist method is used,
        // so queues persisted in Firestore continue to resolve after a restart
        // (stale offers expire, positions renumber, promotions fire).
        startEngine();
    }

    private WaitlistController() {
    }

    /** Compound key that identifies one bookable slot. The date is normalised to
     *  a year-aware "yyyy-MM-dd" token so player-side labels ("Fri, 04 Sep",
     *  "Today • Fri, 04 Sep") and partner/coach slot dates ("Fri, 04 Sep 2026")
     *  map to the same queue without colliding across years. */
    public static String slotKey(String venueName, String bookingDate, String timeSlot) {
        return (venueName == null ? "" : venueName.trim()) + "|"
                + com.sport.controller.SlotController.SlotController.dateKeyForSlot(bookingDate) + "|"
                + (timeSlot == null ? "" : timeSlot.trim());
    }

    /** Starts the background engine once (daemon thread). */
    public static synchronized void startEngine() {
        if (engineTimer != null) {
            return;
        }
        engineTimer = new Timer("waitlist-engine", true);
        engineTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    process();
                } catch (Exception e) {
                    System.out.println("Waitlist engine tick failed: " + e.getMessage());
                }
            }
        }, TICK_MS, TICK_MS);

        // Populate the hold set on the ENGINE thread (never the caller's), so a
        // first touch on the UI thread can't block on the store.
        engineTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                refreshHeldSlots();
            }
        }, 0L);
    }

    /**
     * Joins the waitlist for a booked slot.
     * @return the new entry, or null if the slot is still bookable / already queued.
     */
    public static WaitlistModel joinWaitlist(String venueName, String sport, String bookingDate,
                                             String timeSlot, int durationHours, int playerCount,
                                             int price, String userEmail, String userName,
                                             boolean autoBook, int maxBudget) {
        startEngine();
        String key = slotKey(venueName, bookingDate, timeSlot);

        if (BookingController.isSlotAvailable(venueName, bookingDate, timeSlot)) {
            return null; // not actually full - book directly
        }
        if (WaitlistDao.isUserQueued(key, userEmail)) {
            return null; // already in queue
        }

        int position = WaitlistDao.activeCountForSlot(key) + 1;
        WaitlistModel entry = new WaitlistModel(
                WaitlistDao.nextId(), key, venueName, sport, bookingDate, timeSlot,
                durationHours, playerCount, price, userEmail, userName, position,
                autoBook ? WaitlistModel.AUTO_BOOK : WaitlistModel.NOTIFY_ONLY,
                autoBook ? maxBudget : price,
                WaitlistModel.WAITING, System.currentTimeMillis());
        WaitlistDao.add(entry);

        notify(userEmail, "WAITLIST",
                "You're #" + position + " in the waitlist for " + venueName + " (" + bookingDate
                        + ", " + timeSlot + "). We'll book it for you the moment a slot opens."
                        + (autoBook ? " Auto-Book is ON (within your budget)." : " We'll notify you to claim it."),
                "#d29922", venueName);

        process();
        return entry;
    }

    public static int queueCount(String venueName, String bookingDate, String timeSlot) {
        return WaitlistDao.activeCountForSlot(slotKey(venueName, bookingDate, timeSlot));
    }

    public static int queueCount(String slotKey) {
        return WaitlistDao.activeCountForSlot(slotKey);
    }

    /** True while a live manual offer holds (reserves) this slot for its player. */
    public static boolean isSlotHeld(String venueName, String bookingDate, String timeSlot) {
        return heldSlots.contains(slotKey(venueName, bookingDate, timeSlot));
    }

    /** Rebuilds the held-slot set from every live (unexpired) OFFERED entry. */
    private static void refreshHeldSlots() {
        java.util.Set<String> current = new java.util.HashSet<>();
        for (WaitlistModel e : WaitlistDao.getAll()) {
            if (e != null && WaitlistModel.OFFERED.equals(e.getStatus())
                    && e.getOfferExpiresAt() > System.currentTimeMillis()) {
                current.add(e.getSlotKey());
            }
        }
        heldSlots.clear();
        heldSlots.addAll(current);
    }

    public static int positionFor(String venueName, String bookingDate, String timeSlot, String email) {
        List<WaitlistModel> q = WaitlistDao.getActiveForSlot(slotKey(venueName, bookingDate, timeSlot));
        for (WaitlistModel e : q) {
            if (e.getUserEmail() != null && e.getUserEmail().equalsIgnoreCase(email)) {
                return e.getPosition();
            }
        }
        return -1;
    }

    public static ArrayList<WaitlistModel> getActiveForUser(String email) {
        return WaitlistDao.getActiveForUser(email);
    }

    /** Leaves the queue (WAITING entries) or dismisses an offer. */
    public static boolean leaveWaitlist(String entryId) {
        WaitlistModel e = WaitlistDao.getById(entryId);
        if (e == null) {
            return false;
        }
        boolean wasOffer = WaitlistModel.OFFERED.equals(e.getStatus());
        e.setStatus(WaitlistModel.CANCELLED);
        WaitlistDao.update(e);
        if (wasOffer) {
            heldSlots.remove(e.getSlotKey());
        }
        process();
        return true;
    }

    /**
     * Manually claims an offered slot (the "Book Now" action). Creates the
     * booking if the offer is valid and the slot is still free.
     * @return the confirmed booking, or null if the offer expired / slot gone.
     */
    public static BookingModel claimOffer(String entryId) {
        WaitlistModel e = WaitlistDao.getById(entryId);
        if (e == null || !WaitlistModel.OFFERED.equals(e.getStatus())) {
            return null;
        }
        if (System.currentTimeMillis() > e.getOfferExpiresAt()) {
            expire(e);
            process();
            return null;
        }
        BookingModel booking = book(e, false);
        if (booking != null) {
            process();
        }
        return booking;
    }

    // ------------------------------------------------------------------
    // Engine: expiry, cascade, promotion
    // ------------------------------------------------------------------

    /** Reconciles the whole queue; safe to call repeatedly and from the timer. */
    public static synchronized void process() {
        // Distinct slot keys that still have active entries.
        java.util.Set<String> keys = new java.util.HashSet<>();
        for (WaitlistModel e : WaitlistDao.getAll()) {
            if (e.isActive()) {
                keys.add(e.getSlotKey());
            }
        }
        for (String key : keys) {
            reconcileSlot(key);
        }
        refreshHeldSlots();
    }

    private static void reconcileSlot(String key) {
        List<WaitlistModel> entries = WaitlistDao.getActiveForSlot(key);
        if (entries.isEmpty()) {
            return;
        }

        // 1. Expire any stale OFFERED whose window has lapsed.
        for (WaitlistModel e : entries) {
            if (WaitlistModel.OFFERED.equals(e.getStatus())
                    && System.currentTimeMillis() > e.getOfferExpiresAt()) {
                expire(e);
            }
        }

        // Refresh list after expiry.
        entries = WaitlistDao.getActiveForSlot(key);

        // 2. Re-number FIFO positions.
        int pos = 1;
        for (WaitlistModel e : entries) {
            if (e.getPosition() != pos) {
                e.setPosition(pos);
                WaitlistDao.update(e);
            }
            pos++;
        }

        // 3. If someone already holds a live OFFERED/BOOKED, the slot is locked for them.
        boolean offerOpen = entries.stream().anyMatch(e -> WaitlistModel.OFFERED.equals(e.getStatus()));
        if (offerOpen) {
            return;
        }

        // 4. Find the head WAITING player.
        WaitlistModel head = null;
        for (WaitlistModel e : entries) {
            if (WaitlistModel.WAITING.equals(e.getStatus())) {
                head = e;
                break;
            }
        }
        if (head == null) {
            return;
        }

        // 5. Only promote when the slot has actually opened.
        boolean slotFree = BookingController.isSlotAvailable(
                head.getVenueName(), head.getBookingDate(), head.getTimeSlot());
        if (!slotFree) {
            return;
        }

        // 6a. Zero-touch AUTO_BOOK: confirm instantly when budget covers it.
        if (WaitlistModel.AUTO_BOOK.equals(head.getMode()) && head.getMaxBudget() >= head.getPrice()) {
            BookingModel booking = book(head, true);
            if (booking != null) {
                reconcileSlot(key);
            } else {
                // Could not book (race): fall back to a manual 5-minute push offer.
                makeManualOffer(head, 5 * 60 * 1000L);
            }
            return;
        }
        // 6b. Manual claim with the 10-minute hold.
        makeManualOffer(head, OFFER_WINDOW_MS);
    }

    private static void makeManualOffer(WaitlistModel e, long windowMs) {
        e.setStatus(WaitlistModel.OFFERED);
        e.setOfferExpiresAt(System.currentTimeMillis() + windowMs);
        WaitlistDao.update(e);
        heldSlots.add(e.getSlotKey());

        long minutes = windowMs / 60000L;
        notify(e.getUserEmail(), "SLOT AVAILABLE",
                "A slot just opened at " + e.getVenueName() + " (" + e.getBookingDate() + ", "
                        + e.getTimeSlot() + ")! You're #" + e.getPosition() + " - it's held for you. "
                        + "Price \u20b9" + e.getPrice() + ". Tap to book within " + minutes + " minutes.",
                "#3fb950", e.getVenueName());
    }

    private static void expire(WaitlistModel e) {
        e.setStatus(WaitlistModel.EXPIRED);
        WaitlistDao.update(e);
        heldSlots.remove(e.getSlotKey());
        notify(e.getUserEmail(), "OFFER EXPIRED",
                "Your held slot at " + e.getVenueName() + " (" + e.getBookingDate() + ", "
                        + e.getTimeSlot() + ") expired and was passed to the next player.",
                "#8b949e", e.getVenueName());
    }

    /** Creates the booking for an offer (manual or auto) and notifies. */
    private static BookingModel book(WaitlistModel e, boolean auto) {
        BookingModel booking = BookingController.createBookingAllowHold(
                e.getUserName(), e.getUserEmail(), e.getVenueName(), e.getSport(),
                e.getBookingDate(), e.getTimeSlot(), e.getDurationHours(), e.getPlayerCount(), e.getPrice());
        if (booking == null) {
            return null;
        }
        heldSlots.remove(e.getSlotKey());
        e.setStatus(WaitlistModel.BOOKED);
        e.setBookingId(booking.getBookingId());
        WaitlistDao.update(e);

        try {
            com.sport.controller.NotificationController.NotificationController.sendBookingPass(booking);
        } catch (Exception ignored) {
        }
        notify(e.getUserEmail(), auto ? "AUTO-BOOKED" : "BOOKING CONFIRMED",
                (auto ? "Auto-booking complete! " : "Booked! ")
                        + e.getVenueName() + " (" + e.getBookingDate() + ", " + e.getTimeSlot()
                        + "). Your digital pass is ready. Booking ID " + booking.getBookingId() + ".",
                "#3fb950", e.getVenueName());
        return booking;
    }

    private static void notify(String email, String type, String message, String color, String venueName) {
        try {
            NotificationModel n = new NotificationModel(
                    "waitlist-" + WaitlistDao.nextId(), type, message, "Just now", color, email, false);
            n.setActionType("WAITLIST");   // NotificationCenterView routes this to My Waitlists
            n.setActionRef(venueName);
            NotificationDao.add(n);
        } catch (Exception ex) {
            System.out.println("Waitlist notification failed: " + ex.getMessage());
        }
    }

    /** Rough likelihood estimate from queue position (for the UI badge). */
    public static int estimatedChancePercent(int position) {
        if (position <= 0) {
            return 0;
        }
        return Math.max(8, Math.min(95, 95 - (position - 1) * 18));
    }
}
