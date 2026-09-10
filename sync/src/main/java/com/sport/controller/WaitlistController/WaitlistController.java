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
    /** Claim window for a manual offer - override with -Dsportsync.waitlist.minutes=N (default 10). */
    public static final long OFFER_WINDOW_MS = Math.max(1, Long.getLong("sportsync.waitlist.minutes", 10L)) * 60 * 1000L;
    /** Engine tick - override with -Dsportsync.waitlist.tick.seconds=N (default 10). */
    private static final long TICK_MS = Math.max(1, Long.getLong("sportsync.waitlist.tick.seconds", 10L)) * 1000L;

    private static Timer engineTimer;

    /** Slot keys currently reserved by a live manual offer (hard hold). */
    private static final java.util.Set<String> heldSlots = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * Single background worker that hands a freed slot to the queue OFF the
     * caller's locks. BookingController cancels/expires bookings while holding
     * its own monitor (and SLOT_LOCK); reconciling the waitlist inline from
     * there meant the waitlist monitor and the booking locks could be held in
     * opposite orders on two threads - a deadlock that froze the UI. This
     * executor removes that inversion: the caller never waits for the queue.
     */
    private static final java.util.concurrent.Executor FREED_SLOTS =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "waitlist-freed-slot");
                t.setDaemon(true);
                return t;
            });

    /**
     * Queues an immediate reconcile for a freed slot without blocking the
     * caller's locks (the periodic engine still covers it if the queue is
     * ever unavailable). Safe to call from any thread.
     */
    public static void scheduleSlotFreed(String venueName, String bookingDate, String timeSlot) {
        try {
            FREED_SLOTS.execute(() -> {
                try {
                    onSlotFreed(venueName, bookingDate, timeSlot);
                } catch (Throwable t) {
                    System.out.println("Waitlist hand-off skipped: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            System.out.println("Waitlist hand-off queue rejected: " + e.getMessage());
        }
    }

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

    /** Claim window in whole minutes (for UI copy). */
    public static long offerMinutes() {
        return Math.max(1, OFFER_WINDOW_MS / 60000L);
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
        Outcome<WaitlistModel> o = join(venueName, sport, bookingDate, timeSlot, durationHours, playerCount,
                price, userEmail, userName, autoBook, maxBudget);
        return o.value;
    }

    /** Result of a join attempt: the entry, or a human-readable reason it was refused. */
    public static final class Outcome<T> {
        public final T value;
        public final String error;

        Outcome(T value, String error) {
            this.value = value;
            this.error = error;
        }

        public boolean ok() {
            return error == null;
        }
    }

    /** Same as {@link #joinWaitlist} but explains a refusal (used by the dialog). */
    public static synchronized Outcome<WaitlistModel> join(String venueName, String sport, String bookingDate,
                                                           String timeSlot, int durationHours, int playerCount,
                                                           int price, String userEmail, String userName,
                                                           boolean autoBook, int maxBudget) {
        startEngine();
        if (userEmail == null || userEmail.trim().isEmpty()) {
            return new Outcome<>(null, "Sign in as a player to join a waitlist.");
        }
        if (venueName == null || venueName.trim().isEmpty() || bookingDate == null || bookingDate.trim().isEmpty()
                || timeSlot == null || timeSlot.trim().isEmpty()) {
            return new Outcome<>(null, "Pick a date and an hour first.");
        }
        if (slotHasStarted(bookingDate, timeSlot)) {
            return new Outcome<>(null, "That hour has already started - pick a later slot.");
        }
        String key = slotKey(venueName, bookingDate, timeSlot);

        if (BookingController.isBookableSlotFree(venueName, bookingDate, timeSlot) && !heldSlots.contains(key)) {
            return new Outcome<>(null, "Good news - this slot is open. Book it directly instead of waiting.");
        }
        if (holdsBooking(venueName, bookingDate, timeSlot, userEmail)) {
            return new Outcome<>(null, "You already hold the booking for this slot.");
        }
        if (WaitlistDao.isUserQueued(key, userEmail)) {
            return new Outcome<>(null, "You are already in the queue for this slot - track it under My Waitlists.");
        }
        if (autoBook && maxBudget < price) {
            return new Outcome<>(null, "Auto-book budget (\u20b9" + maxBudget + ") is below the slot price (\u20b9" + price
                    + "). Raise the budget or switch to notify-only.");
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
        notifyOwner(entry, position);

        process();
        // process() may already have promoted this entry (slot freed between the check and the add).
        WaitlistModel fresh = WaitlistDao.getById(entry.getId());
        return new Outcome<>(fresh == null ? entry : fresh, null);
    }

    /** True when the player owns the live booking for this slot (so joining its queue makes no sense). */
    private static boolean holdsBooking(String venueName, String bookingDate, String timeSlot, String email) {
        for (BookingModel b : BookingController.getAllBookings()) {
            if (b == null || b.getPlayerEmail() == null || !b.getPlayerEmail().equalsIgnoreCase(email)) {
                continue;
            }
            String st = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
            if (st.contains("CANCEL")) {
                continue;
            }
            if (slotKey(b.getVenueName(), b.getBookingDate(), b.getTimeSlot()).equalsIgnoreCase(slotKey(venueName, bookingDate, timeSlot))) {
                return true;
            }
        }
        return false;
    }

    /** True once the slot's start time is in the past (waiting on it is pointless). */
    public static boolean slotHasStarted(String bookingDate, String timeSlot) {
        BookingModel probe = new BookingModel();
        probe.setBookingDate(bookingDate == null ? null : bookingDate.replace("Today \u2022 ", "").replace("Tomorrow \u2022 ", "").trim());
        probe.setTimeSlot(timeSlot);
        return com.sport.controller.PlayerController.PlayerStats.hasOccurred(probe);
    }

    /** Lets the venue partner / coach see demand build up on their sold-out hours. */
    private static void notifyOwner(WaitlistModel e, int position) {
        try {
            BookingModel probe = new BookingModel();
            probe.setVenueName(e.getVenueName());
            String owner = BookingController.ownerEmailFor(probe);
            if (owner == null) {
                return;
            }
            NotificationModel n = new NotificationModel(
                    "waitlist-owner-" + e.getId(), "WAITLIST DEMAND",
                    position + (position == 1 ? " player is" : " players are") + " waiting for " + e.getVenueName()
                            + " on " + e.getBookingDate() + " at " + e.getTimeSlot()
                            + ". Publish another hour or the slot is auto-filled if the booking is cancelled.",
                    "Just now", "#d29922", owner, false);
            n.setActionType("WAITLIST");
            n.setActionRef(e.getVenueName());
            NotificationDao.add(n);
        } catch (Exception ex) {
            System.out.println("Waitlist owner notification failed: " + ex.getMessage());
        }
    }

    /**
     * Called the moment a booking is cancelled: reconciles just that slot so the
     * head of the queue is auto-booked / offered instantly instead of at the next tick.
     * @return true when a waiting player received the slot (booked or offered).
     */
    public static synchronized boolean onSlotFreed(String venueName, String bookingDate, String timeSlot) {
        String key = slotKey(venueName, bookingDate, timeSlot);
        int before = WaitlistDao.activeCountForSlot(key);
        if (before == 0) {
            return false;
        }
        reconcileSlot(key);
        refreshHeldSlots();
        for (WaitlistModel e : WaitlistDao.getActiveForSlot(key)) {
            if (WaitlistModel.OFFERED.equals(e.getStatus())) {
                return true;
            }
        }
        return WaitlistDao.activeCountForSlot(key) < before; // someone got BOOKED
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
        if (entries.isEmpty()) {
            return;
        }

        // 1b. The hour has passed: nobody can be booked any more - close the queue politely.
        WaitlistModel sample = entries.get(0);
        if (slotHasStarted(sample.getBookingDate(), sample.getTimeSlot())) {
            for (WaitlistModel e : entries) {
                e.setStatus(WaitlistModel.EXPIRED);
                WaitlistDao.update(e);
                heldSlots.remove(e.getSlotKey());
                notify(e.getUserEmail(), "WAITLIST CLOSED",
                        "The " + e.getTimeSlot() + " slot at " + e.getVenueName() + " on " + e.getBookingDate()
                                + " has started, so its waitlist is closed. Nothing was charged.",
                        "#8b949e", e.getVenueName());
            }
            return;
        }

        // 2. Re-number FIFO positions (and tell players when they move up).
        int pos = 1;
        for (WaitlistModel e : entries) {
            if (e.getPosition() != pos) {
                boolean movedUp = pos < e.getPosition();
                e.setPosition(pos);
                WaitlistDao.update(e);
                if (movedUp && WaitlistModel.WAITING.equals(e.getStatus())) {
                    notify(e.getUserEmail(), "MOVED UP",
                            "You're now #" + pos + " in the waitlist for " + e.getVenueName() + " ("
                                    + e.getBookingDate() + ", " + e.getTimeSlot() + ")."
                                    + (pos == 1 ? " You're next - the slot is yours the moment it opens." : ""),
                            "#58a6ff", e.getVenueName());
                }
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

        // 5. Only promote when the slot has actually opened (venue slot or coach session).
        boolean slotFree = BookingController.isBookableSlotFree(
                head.getVenueName(), head.getBookingDate(), head.getTimeSlot());
        if (!slotFree) {
            return;
        }

        // 5b. The venue may have re-priced the hour since the player queued: charge today's price.
        refreshPrice(head);

        // 6a. Zero-touch AUTO_BOOK: confirm instantly when budget covers it.
        if (WaitlistModel.AUTO_BOOK.equals(head.getMode())) {
            if (head.getMaxBudget() >= head.getPrice()) {
                BookingModel booking = book(head, true);
                if (booking != null) {
                    reconcileSlot(key);
                } else {
                    // Could not book (race): fall back to a manual 5-minute push offer.
                    makeManualOffer(head, 5 * 60 * 1000L);
                }
                return;
            }
            // Price rose above the budget: don't silently skip them - offer it manually instead.
            notify(head.getUserEmail(), "PRICE ABOVE BUDGET",
                    e(head) + " now costs \u20b9" + head.getPrice() + ", above your auto-book budget of \u20b9"
                            + head.getMaxBudget() + ". It's held for you for " + (OFFER_WINDOW_MS / 60000L)
                            + " minutes - claim it manually if you still want it.",
                    "#d29922", head.getVenueName());
        }
        // 6b. Manual claim with the 10-minute hold.
        makeManualOffer(head, OFFER_WINDOW_MS);
    }

    private static String e(WaitlistModel w) {
        return w.getVenueName() + " (" + w.getBookingDate() + ", " + w.getTimeSlot() + ")";
    }

    /** Re-reads the venue's current base price (partners can re-price hours while people wait). */
    private static void refreshPrice(WaitlistModel w) {
        try {
            if (w.getVenueName() == null || w.getVenueName().toLowerCase().startsWith("coach session")) {
                return;
            }
            int base = com.sport.controller.VenueController.VenueController.priceOf(w.getVenueName());
            if (base > 0) {
                int fresh = base * Math.max(1, w.getDurationHours());
                if (fresh != w.getPrice()) {
                    w.setPrice(fresh);
                    WaitlistDao.update(w);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void makeManualOffer(WaitlistModel e, long windowMs) {
        e.setStatus(WaitlistModel.OFFERED);
        e.setOfferExpiresAt(System.currentTimeMillis() + windowMs);
        WaitlistDao.update(e);
        heldSlots.add(e.getSlotKey());

        long minutes = Math.max(1, windowMs / 60000L);
        notify(e.getUserEmail(), "SLOT AVAILABLE",
                "A slot just opened at " + e.getVenueName() + " (" + e.getBookingDate() + ", "
                        + e.getTimeSlot() + ")! You're #" + e.getPosition() + " - it's held for you. "
                        + "Price \u20b9" + e.getPrice() + ". Tap to book within " + minutes + " minutes.",
                "#3fb950", e.getVenueName());
        // The player may not have the app open - push the offer by e-mail too when mail is configured.
        try {
            if (com.sport.dao.EmailDao.EmailApiClient.isConfigured()) {
                new Thread(() -> com.sport.dao.EmailDao.EmailApiClient.send(e.getUserEmail(),
                        "SportSync \u2022 your waitlisted slot is open: " + e.getVenueName(),
                        "<p>Hi " + e.getUserName() + ",</p><p>The <b>" + e.getTimeSlot() + "</b> slot at <b>" + e.getVenueName()
                                + "</b> on " + e.getBookingDate() + " just opened and is held for you for " + minutes
                                + " minutes (\u20b9" + e.getPrice() + ").</p><p>Open SportSync \u2192 My Dashboard \u2192 My Waitlists "
                                + "and tap <b>Claim &amp; Book Now</b>.</p>"), "waitlist-mail").start();
            }
        } catch (Exception ignored) {
        }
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

        // (the digital-pass / owner e-mails are sent by BookingController for every confirmed booking)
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

    /**
     * Likelihood estimate for a queue position, derived from the platform's real
     * cancellation rate (cancelled / all bookings, floored at 5% so a brand-new
     * store still gives a sensible number). P(at least `position` cancellations
     * among the bookings ahead) is approximated per position.
     */
    public static int estimatedChancePercent(int position) {
        if (position <= 0) {
            return 0;
        }
        double rate = cancellationRate();
        // #1 needs one cancellation, #2 needs two, ... ; each extra step multiplies by the rate.
        double p = 1.0 - Math.pow(1.0 - rate, 3);     // three "chances" (reminders, re-pricing, day-of churn)
        double step = Math.min(0.85, rate * 3);        // each further place back is strictly less likely
        double chance = p * Math.pow(step, position - 1);
        return (int) Math.round(Math.max(5, Math.min(95, chance * 100)));
    }

    /** Share of bookings that end up cancelled (0.05 .. 0.6). */
    public static double cancellationRate() {
        int total = 0, cancelled = 0;
        for (BookingModel b : BookingController.getAllBookings()) {
            if (b == null) {
                continue;
            }
            total++;
            String st = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
            if (st.contains("CANCEL")) {
                cancelled++;
            }
        }
        if (total < 5) {
            return 0.25; // too little history - typical turf cancellation rate
        }
        return Math.max(0.05, Math.min(0.6, cancelled / (double) total));
    }

    /** Queue state summary for one slot: {waiting, offered, expiresInMs of the live offer (0 if none)}. */
    public static long[] slotSummary(String venueName, String bookingDate, String timeSlot) {
        long waiting = 0, offered = 0, expires = 0;
        for (WaitlistModel w : WaitlistDao.getActiveForSlot(slotKey(venueName, bookingDate, timeSlot))) {
            if (WaitlistModel.OFFERED.equals(w.getStatus())) {
                offered++;
                expires = Math.max(expires, w.getOfferExpiresAt() - System.currentTimeMillis());
            } else {
                waiting++;
            }
        }
        return new long[]{waiting, offered, Math.max(0, expires)};
    }

    /** Every waitlist entry (any state) for the slots of one venue / coach - the owner's demand view. */
    public static ArrayList<WaitlistModel> demandFor(String venueOrCoachLabel) {
        ArrayList<WaitlistModel> out = new ArrayList<>();
        if (venueOrCoachLabel == null) {
            return out;
        }
        String needle = venueOrCoachLabel.trim().toLowerCase();
        for (WaitlistModel w : WaitlistDao.getAll()) {
            if (w != null && w.getVenueName() != null && w.getVenueName().trim().toLowerCase().contains(needle)) {
                out.add(w);
            }
        }
        out.sort((a, b) -> Long.compare(b.getJoinedAt(), a.getJoinedAt()));
        return out;
    }

    /** Full history (all states) for a player - "My Waitlists" shows past outcomes too. */
    public static ArrayList<WaitlistModel> historyFor(String email) {
        ArrayList<WaitlistModel> out = new ArrayList<>();
        if (email == null) {
            return out;
        }
        for (WaitlistModel w : WaitlistDao.getAll()) {
            if (w != null && email.equalsIgnoreCase(w.getUserEmail())) {
                out.add(w);
            }
        }
        out.sort((a, b) -> Long.compare(b.getJoinedAt(), a.getJoinedAt()));
        return out;
    }
}
