package com.sport.controller.PlayerController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.dao.PlayerDao.BookingDao;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.PlayerModel.BookingModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class BookingController {

    private static boolean sweeping = false;

    public static ArrayList<BookingModel> getAllBookings() {
        // Expired unpaid checkouts are released on every read, so no page can show a stale hold
        // (guarded: the sweep itself reads the list).
        if (!sweeping) {
            synchronized (BookingController.class) {
                if (!sweeping) {
                    sweeping = true;
                    try {
                        releaseExpiredCheckouts();
                    } catch (Throwable t) {
                        System.out.println("Checkout sweep skipped: " + t.getMessage());
                    } finally {
                        sweeping = false;
                    }
                }
            }
        }
        return BookingDao.getAll();
    }

    public static BookingModel getBookingById(String bookingId) {
        return BookingDao.getById(bookingId);
    }

    // Old method kept for compatibility
    public static BookingModel createBooking(String playerName, String venueName, String sport,
                                             String bookingDate, String timeSlot, int durationHours,
                                             int playerCount, int amount) {
        return createBooking(playerName, "", venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount);
    }

    // New method with player email
    public static BookingModel createBooking(String playerName, String playerEmail, String venueName, String sport,
                                             String bookingDate, String timeSlot, int durationHours,
                                             int playerCount, int amount) {
        // A slot reserved by a live waitlist offer is off-limits to everyone
        // except the player it is held for (who books via createBookingAllowHold).
        if (isSlotHeldForWaitlist(venueName, bookingDate, timeSlot)) {
            return null;
        }
        return createBookingAllowHold(playerName, playerEmail, venueName, sport,
                bookingDate, timeSlot, durationHours, playerCount, amount);
    }

    /**
     * A booking that is created BEFORE payment (tournament entry fees). It is
     * not slot-locked (many teams share the same tournament date/slot), carries
     * status PENDING / UNPAID and becomes CONFIRMED / PAID through
     * {@link #markBookingPaid(String)} once the secure checkout completes.
     */
    public static BookingModel createPendingBooking(String playerName, String playerEmail, String venueName,
                                                    String sport, String bookingDate, String timeSlot,
                                                    int durationHours, int playerCount, int amount) {
        String bookedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        BookingModel booking = new BookingModel(
                generateBookingId(), playerName, playerEmail, venueName, sport, bookingDate, timeSlot,
                Math.max(1, durationHours), Math.max(1, playerCount), Math.max(0, amount),
                "PENDING", "UNPAID", bookedAt);
        BookingDao.add(booking);
        return booking;
    }

    /**
     * Same as {@link #createBooking} but ignores waitlist holds. Used by the
     * waitlist engine to confirm the booking for the player the hold belongs
     * to. Still refuses a slot that already has a confirmed booking.
     */
    public static BookingModel createBookingAllowHold(String playerName, String playerEmail, String venueName,
                                                      String sport, String bookingDate, String timeSlot,
                                                      int durationHours, int playerCount, int amount) {
        BookingModel booking;
        // An hour that has already started can never be booked - not from a stale page, not by the
        // waitlist engine, not by a retry of an old checkout. (Tournament entries carry a day-part
        // label such as "Evening 7 PM" and are validated by the tournament's own date rule.)
        if (!isTournamentEntry(venueName) && com.sport.controller.SlotController.SlotController.isExpired(bookingDate, timeSlot)) {
            System.out.println("Booking refused: " + venueName + " " + bookingDate + " " + timeSlot + " has already started.");
            return null;
        }
        // ONE lock around check + insert: two players confirming the same hour at the same moment
        // (two app instances, a double click, the waitlist engine racing a manual booking) can no
        // longer both pass the "is it free?" test - exactly one booking wins, the other gets null.
        synchronized (SLOT_LOCK) {
            // Slot lock: never allow two confirmed bookings for the same venue + date + slot
            // (coach sessions are keyed by the coach, venue slots by the venue).
            if (!isBookableSlotFree(venueName, bookingDate, timeSlot)) {
                return null;
            }

            String bookingId = generateBookingId();
            String bookedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

            booking = new BookingModel(
                    bookingId,
                    playerName,
                    playerEmail,
                    venueName,
                    sport,
                    bookingDate,
                    timeSlot,
                    durationHours,
                    playerCount,
                    amount,
                    "CONFIRMED",
                    "PAID",
                    bookedAt
            );

            BookingDao.add(booking);
        }

        // In-app: player pass notice + owner/coach "new booking" + admin activity (always, e-mail or not).
        com.sport.controller.NotificationController.Notify.bookingConfirmed(booking);

        // E-mail: the player's digital pass + the venue owner / coach "new booking" mail. This used to
        // run only for waitlist auto-bookings (the secure-checkout path never called it), so a normal
        // booking produced no e-mail even with the mail key configured.
        try {
            com.sport.controller.NotificationController.NotificationController.sendBookingPass(booking);
        } catch (Exception e) {
            System.out.println("Booking e-mail skipped: " + e.getMessage());
        }

        return booking;
    }

    private static final Object SLOT_LOCK = new Object();

    // ------------------------------------------------------------------
    //  Pay-first checkout (Batch P). A venue/coach booking is created as a
    //  PENDING / UNPAID hold that keeps the hour for a short window while the
    //  player pays on the secure page. It becomes CONFIRMED / PAID only when
    //  the gateway confirms the payment (markBookingPaid), and it is released
    //  automatically (CANCELLED / UNPAID) when the window passes unpaid.
    // ------------------------------------------------------------------

    /** How long an unpaid checkout keeps the hour: -Dsportsync.checkout.hold.minutes=N (default 15). */
    public static final long CHECKOUT_HOLD_MS = Math.max(1, Long.getLong("sportsync.checkout.hold.minutes", 15L)) * 60_000L;

    private static final java.time.format.DateTimeFormatter BOOKED_AT =
            java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    /**
     * Starts a checkout: reserves the hour as PENDING / UNPAID for {@link #CHECKOUT_HOLD_MS}. Same rules as a
     * confirmed booking (no past hours, no double booking, no waitlist-held hours) - the difference is only that
     * nothing is confirmed until {@link #markBookingPaid} runs after the gateway says PAID.
     * If the same player already has an unpaid hold on this exact hour it is returned instead of a duplicate.
     */
    public static BookingModel startCheckout(String playerName, String playerEmail, String venueName, String sport,
                                             String bookingDate, String timeSlot, int durationHours,
                                             int playerCount, int amount) {
        releaseExpiredCheckouts();
        if (isSlotHeldForWaitlist(venueName, bookingDate, timeSlot)) {
            return null;
        }
        if (!isTournamentEntry(venueName) && com.sport.controller.SlotController.SlotController.isExpired(bookingDate, timeSlot)) {
            return null;
        }
        synchronized (SLOT_LOCK) {
            for (BookingModel b : BookingDao.getAll()) {
                if (b != null && isCheckoutHold(b) && sameHour(b, venueName, bookingDate, timeSlot)
                        && b.getPlayerEmail() != null && b.getPlayerEmail().equalsIgnoreCase(playerEmail == null ? "" : playerEmail)) {
                    return b; // the player's own pending hold - resume it
                }
            }
            if (!isBookableSlotFree(venueName, bookingDate, timeSlot)) {
                return null;
            }
            BookingModel booking = new BookingModel(generateBookingId(), playerName, playerEmail, venueName, sport,
                    bookingDate, timeSlot, Math.max(1, durationHours), Math.max(1, playerCount), Math.max(0, amount),
                    "PENDING", "UNPAID", LocalDateTime.now().format(BOOKED_AT));
            BookingDao.add(booking);
            return booking;
        }
    }

    /** An unpaid checkout hold (venue / coach) - not a tournament fee, not cancelled. */
    public static boolean isCheckoutHold(BookingModel b) {
        if (b == null) {
            return false;
        }
        String st = b.getStatus() == null ? "" : b.getStatus().toUpperCase(Locale.ROOT);
        String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase(Locale.ROOT);
        return "PENDING".equals(st) && "UNPAID".equals(pay) && !isTournamentEntry(b.getVenueName());
    }

    /** Milliseconds the hold has left; 0 when expired; -1 when the booking is not an unpaid hold. */
    public static long checkoutMillisLeft(BookingModel b) {
        if (!isCheckoutHold(b)) {
            return -1;
        }
        LocalDateTime at = com.sport.controller.TournamentController.TournamentController.parseStamp(b.getBookedAt());
        if (at == null) {
            return -1;
        }
        long left = java.time.Duration.between(LocalDateTime.now(), at.plus(java.time.Duration.ofMillis(CHECKOUT_HOLD_MS))).toMillis();
        return Math.max(0, left);
    }

    /** "hour held 12 min more" / "hold expired" for badges. */
    public static String checkoutHoldLabel(BookingModel b) {
        long left = checkoutMillisLeft(b);
        if (left < 0) {
            return "";
        }
        if (left == 0) {
            return "hold expired";
        }
        long min = (left + 59_999) / 60_000;
        return "hour held " + min + " min more";
    }

    /**
     * Releases every unpaid checkout whose hold window has passed: CANCELLED / UNPAID, the hour goes back on sale
     * (and to the waitlist), the player is told. Returns how many were released. Idempotent; called by the
     * booking reads and the live refresh, so a hold can never outlive its window.
     */
    public static synchronized int releaseExpiredCheckouts() {
        int released = 0;
        for (BookingModel b : new ArrayList<>(BookingDao.getAll())) { // raw read: this IS the sweep
            if (b == null || !isCheckoutHold(b)) {
                continue;
            }
            boolean startedAlready = !isTournamentEntry(b.getVenueName())
                    && com.sport.controller.SlotController.SlotController.isExpired(b.getBookingDate(), b.getTimeSlot());
            if (checkoutMillisLeft(b) != 0 && !startedAlready) {
                continue;
            }
            b.setStatus("CANCELLED");
            b.setPaymentStatus("UNPAID");
            BookingDao.update(b);
            released++;
            com.sport.dao.PaymentDao.PaymentGateway.cancel(b.getPaymentLinkId());
            if (b.getPlayerEmail() != null && b.getPlayerEmail().contains("@")) {
                com.sport.model.NotificationModel.NotificationModel n = new com.sport.model.NotificationModel.NotificationModel(
                        "BK-HOLD-" + b.getBookingId(), "CHECKOUT EXPIRED",
                        "Your unpaid booking " + b.getBookingId() + " for " + b.getVenueName() + " (" + b.getBookingDate() + ", "
                                + b.getTimeSlot() + ") was released because the payment was not completed within "
                                + (CHECKOUT_HOLD_MS / 60_000L) + " minutes. Nothing was charged - book again if the hour is still free.",
                        "Just now", "#d29922", b.getPlayerEmail(), false);
                n.setActionType("MY_BOOKINGS");
                n.setActionRef(b.getBookingId());
                com.sport.dao.NotificationDao.NotificationDao.add(n);
            }
            // Hand the freed hour to the queue OFF this lock (see
            // WaitlistController.scheduleSlotFreed) so the booking monitor
            // and the waitlist monitor are never held in opposite orders.
            com.sport.controller.WaitlistController.WaitlistController
                    .scheduleSlotFreed(b.getVenueName(), b.getBookingDate(), b.getTimeSlot());
        }
        return released;
    }

    /** Player abandons the checkout ("Back" on the payment page / payment failed): the hold is released at once. */
    public static synchronized boolean abandonCheckout(String bookingId, String playerEmail) {
        BookingModel b = getBookingById(bookingId);
        if (b == null || !isCheckoutHold(b)) {
            return false;
        }
        if (playerEmail == null || b.getPlayerEmail() == null || !b.getPlayerEmail().equalsIgnoreCase(playerEmail)) {
            return false;
        }
        b.setStatus("CANCELLED");
        b.setPaymentStatus("UNPAID");
        BookingDao.update(b);
        com.sport.dao.PaymentDao.PaymentGateway.cancel(b.getPaymentLinkId());
        com.sport.controller.WaitlistController.WaitlistController
                .scheduleSlotFreed(b.getVenueName(), b.getBookingDate(), b.getTimeSlot());
        return true;
    }

    /** Remembers the gateway link on the booking so a returning player gets the same page (and no new link is minted). */
    public static void attachPaymentLink(String bookingId, String linkId, String linkUrl) {
        BookingModel b = getBookingById(bookingId);
        if (b == null) {
            return;
        }
        b.setPaymentLinkId(linkId);
        b.setPaymentLinkUrl(linkUrl);
        BookingDao.update(b);
    }

    private static boolean sameHour(BookingModel b, String venueName, String bookingDate, String timeSlot) {
        return b.getVenueName() != null && venueName != null && b.getVenueName().trim().equalsIgnoreCase(venueName.trim())
                && datesOverlap(b.getBookingDate(), normDate(bookingDate)) && slotsOverlap(b.getTimeSlot(), normSlot(timeSlot));
    }

    /** Bookings whose payment is flagged REFUND_PENDING (admin refund queue), newest first. */
    public static ArrayList<BookingModel> getRefundQueue() {
        ArrayList<BookingModel> out = new ArrayList<>();
        for (BookingModel b : getAllBookings()) {
            if (b != null && "REFUND_PENDING".equalsIgnoreCase(b.getPaymentStatus())) {
                out.add(b);
            }
        }
        return out;
    }

    /** Sum of amounts waiting to be refunded. */
    public static int refundQueueAmount() {
        int total = 0;
        for (BookingModel b : getRefundQueue()) {
            total += Math.max(0, b.getAmount());
        }
        return total;
    }

    /**
     * Admin settles a refund: REFUND_PENDING -> REFUNDED, the player is told (in-app + e-mail when configured).
     * Returns false when the booking is not waiting for a refund.
     */
    public static synchronized boolean markRefunded(String bookingId, String byAdminEmail) {
        BookingModel b = getBookingById(bookingId);
        if (b == null || !"REFUND_PENDING".equalsIgnoreCase(b.getPaymentStatus())) {
            return false;
        }
        b.setPaymentStatus("REFUNDED");
        BookingDao.update(b);
        com.sport.controller.NotificationController.Notify.refunded(b, byAdminEmail);
        return true;
    }

    private static boolean isTournamentEntry(String venueName) {
        return venueName != null && venueName.trim().toLowerCase(Locale.ROOT).startsWith("tournament");
    }

    /** True when the hour of this booking can no longer be booked (its start time has passed). */
    public static boolean slotHasPassed(String bookingDate, String timeSlot) {
        return com.sport.controller.SlotController.SlotController.isExpired(bookingDate, timeSlot);
    }

    public static BookingModel markBookingPaid(String bookingId) {
        return markBookingPaid(bookingId, null);
    }

    /** Confirms a booking after the gateway reported PAID; {@code paymentRef} = the gateway's link / payment id. */
    public static BookingModel markBookingPaid(String bookingId, String paymentRef) {
        BookingModel booking = BookingDao.getById(bookingId);

        if (booking == null) {
            return null;
        }
        String st = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase(Locale.ROOT);
        if (st.contains("CANCEL") && !"PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
            // an expired / abandoned hold cannot be revived by a late "I paid" click - the hour may be gone
            return null;
        }

        boolean wasPaid = "PAID".equalsIgnoreCase(booking.getPaymentStatus());
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");
        if (paymentRef != null && !paymentRef.isEmpty()) {
            booking.setPaymentRef(paymentRef);
        }

        BookingDao.update(booking);
        if (!wasPaid) {
            com.sport.controller.NotificationController.Notify.bookingConfirmed(booking);
            try {
                com.sport.controller.NotificationController.NotificationController.sendBookingPass(booking);
            } catch (Exception e) {
                System.out.println("Booking e-mail skipped: " + e.getMessage());
            }
        }
        return booking;
    }

    /** Who may cancel a booking and what happens to the money. */
    public static final class CancelResult {
        public final BookingModel booking;
        public final String error;        // null on success
        public final boolean refundFlagged;
        public final boolean seatOfferedToWaitlist;

        CancelResult(BookingModel booking, String error, boolean refundFlagged, boolean seatOfferedToWaitlist) {
            this.booking = booking;
            this.error = error;
            this.refundFlagged = refundFlagged;
            this.seatOfferedToWaitlist = seatOfferedToWaitlist;
        }

        public boolean ok() {
            return error == null;
        }
    }

    /**
     * Cancels a booking and immediately hands the freed slot to the waitlist engine.
     *
     * <p>{@code byRole} is PLAYER (only the booking's own player), PARTNER (only bookings at
     * the partner's own venue), COACH (only their own sessions) or ADMIN. A paid booking is
     * flagged {@code REFUND_PENDING}; the counter-party is notified with the reason; the
     * waitlist head - if any - is auto-booked or offered the slot right away.
     */
    public static synchronized CancelResult cancelBooking(String bookingId, String byRole, String byEmail, String reason) {
        BookingModel b = getBookingById(bookingId);
        if (b == null) {
            return new CancelResult(null, "Booking not found.", false, false);
        }
        String status = b.getStatus() == null ? "" : b.getStatus().toUpperCase(Locale.ROOT);
        if (status.contains("CANCEL")) {
            return new CancelResult(b, "This booking is already cancelled.", false, false);
        }
        if (com.sport.controller.PlayerController.PlayerStats.hasOccurred(b)) {
            return new CancelResult(b, "This slot has already started - it can't be cancelled any more.", false, false);
        }
        String role = byRole == null ? "" : byRole.trim().toUpperCase(Locale.ROOT);
        String who = byEmail == null ? "" : byEmail.trim();
        boolean allowed;
        switch (role) {
            case "PLAYER":
                allowed = b.getPlayerEmail() != null && b.getPlayerEmail().equalsIgnoreCase(who);
                break;
            case "PARTNER":
                allowed = false;
                for (BookingModel mine : getBookingsForPartner(who)) {
                    if (mine != null && bookingId.equalsIgnoreCase(mine.getBookingId())) {
                        allowed = true;
                        break;
                    }
                }
                break;
            case "COACH": {
                allowed = false;
                java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
                com.sport.model.CoachModel.CoachModel cm =
                        com.sport.controller.CoachController.CoachController.getCoachByEmail(who);
                if (cm != null && cm.getName() != null) {
                    names.add(cm.getName());
                }
                // The signed-in display name only counts for the signed-in account itself.
                String sessionEmail = com.sport.view.Shared.AppSession.getEmail();
                if (sessionEmail != null && sessionEmail.equalsIgnoreCase(who)
                        && com.sport.view.Shared.AppSession.getDisplayName() != null) {
                    names.add(com.sport.view.Shared.AppSession.getDisplayName());
                }
                for (String coach : names) {
                    for (BookingModel mine : getBookingsForCoach(coach)) {
                        if (mine != null && bookingId.equalsIgnoreCase(mine.getBookingId())) {
                            allowed = true;
                            break;
                        }
                    }
                }
                break;
            }
            case "ADMIN":
                allowed = com.sport.view.Shared.AppSession.isAdminLoggedIn();
                break;
            default:
                allowed = false;
        }
        if (!allowed) {
            return new CancelResult(b, "You can only cancel your own bookings.", false, false);
        }

        boolean refund = "PAID".equalsIgnoreCase(b.getPaymentStatus());
        b.setStatus("CANCELLED");
        if (refund) {
            b.setPaymentStatus("REFUND_PENDING");
        }
        BookingDao.update(b);

        // Tell the other side.
        String why = reason == null || reason.trim().isEmpty() ? "" : " Reason: " + reason.trim() + ".";
        String where = b.getVenueName() + " (" + b.getBookingDate() + ", " + b.getTimeSlot() + ")";
        try {
            if (!"PLAYER".equals(role) && b.getPlayerEmail() != null && !b.getPlayerEmail().isEmpty()) {
                com.sport.model.NotificationModel.NotificationModel n = new com.sport.model.NotificationModel.NotificationModel(
                        "BK-CXL-" + b.getBookingId(), "BOOKING CANCELLED",
                        ("ADMIN".equals(role) ? "SportSync" : "COACH".equals(role) ? "Your coach" : "The venue")
                                + " cancelled your booking " + b.getBookingId() + " at " + where + "." + why
                                + (refund ? " Your payment of \u20b9" + b.getAmount() + " will be refunded." : ""),
                        "Just now", "#f85149", b.getPlayerEmail(), false);
                n.setActionType("MY_BOOKINGS");
                n.setActionRef(b.getBookingId());
                com.sport.dao.NotificationDao.NotificationDao.add(n);
            } else if ("PLAYER".equals(role)) {
                String ownerEmail = ownerEmailFor(b);
                if (ownerEmail != null) {
                    com.sport.model.NotificationModel.NotificationModel n = new com.sport.model.NotificationModel.NotificationModel(
                            "BK-CXL-" + b.getBookingId(), "BOOKING CANCELLED",
                            (b.getPlayerName() == null ? "A player" : b.getPlayerName()) + " cancelled " + b.getBookingId()
                                    + " at " + where + "." + why + " The slot goes to the waitlist automatically.",
                            "Just now", "#d29922", ownerEmail, false);
                    n.setActionType("BOOKING");
                    n.setActionRef(b.getBookingId());
                    com.sport.dao.NotificationDao.NotificationDao.add(n);
                }
                if (b.getPlayerEmail() != null && b.getPlayerEmail().contains("@")) {
                    com.sport.model.NotificationModel.NotificationModel me = new com.sport.model.NotificationModel.NotificationModel(
                            "BK-CXL-ME-" + b.getBookingId(), "BOOKING CANCELLED",
                            "You cancelled " + b.getBookingId() + " at " + where + "."
                                    + (refund ? " Your payment of \u20b9" + b.getAmount() + " will be refunded." : ""),
                            "Just now", "#8b949e", b.getPlayerEmail(), false);
                    me.setActionType("MY_BOOKINGS");
                    me.setActionRef(b.getBookingId());
                    com.sport.dao.NotificationDao.NotificationDao.add(me);
                }
            }
        } catch (Exception e) {
            System.out.println("Cancel notification skipped: " + e.getMessage());
        }

        if (refund) {
            com.sport.controller.NotificationController.Notify.refundPending(b, role);
        }

        // Hand the freed slot to the queue off this lock (no waiting for the
        // engine tick, and no lock-order inversion with the waitlist engine).
        boolean offered = com.sport.controller.WaitlistController.WaitlistController
                .queueCount(b.getVenueName(), b.getBookingDate(), b.getTimeSlot()) > 0;
        com.sport.controller.WaitlistController.WaitlistController
                .scheduleSlotFreed(b.getVenueName(), b.getBookingDate(), b.getTimeSlot());
        return new CancelResult(b, null, refund, offered);
    }

    /** E-mail of the partner (venue) or coach a booking belongs to, or null. */
    public static String ownerEmailFor(BookingModel b) {
        if (b == null || b.getVenueName() == null) {
            return null;
        }
        String v = b.getVenueName().trim();
        if (v.toLowerCase(Locale.ROOT).startsWith("coach session")) {
            int dash = v.indexOf('-');
            int dot = v.indexOf('\u2022');
            int cut = Math.max(dash, dot);
            String coachName = cut >= 0 ? v.substring(cut + 1).trim() : v;
            for (com.sport.model.CoachModel.CoachModel c : com.sport.controller.CoachController.CoachController.getAllCoaches()) {
                if (c != null && c.getName() != null && c.getName().equalsIgnoreCase(coachName)) {
                    return c.getEmail();
                }
            }
            return null;
        }
        com.sport.controller.ListingController.ListingProfile.Venue venue =
                com.sport.controller.ListingController.ListingProfile.venueByListingName(v);
        return venue == null || venue.email == null || venue.email.trim().isEmpty() ? null : venue.email.trim();
    }

    /**
     * Free-or-not for any bookable thing: venue slots AND coach sessions
     * ("Coach Session • Name" / "Coach Session - Name" venue labels), so the
     * waitlist engine can treat both the same way.
     */
    public static boolean isBookableSlotFree(String venueName, String bookingDate, String timeSlot) {
        if (venueName != null && venueName.trim().toLowerCase(Locale.ROOT).startsWith("coach session")) {
            String v = venueName.trim();
            int dash = v.indexOf('-');
            int dot = v.indexOf('\u2022');
            int cut = Math.max(dash, dot);
            String coachName = cut >= 0 ? v.substring(cut + 1).trim() : v;
            return isCoachSlotAvailable(coachName, bookingDate, timeSlot);
        }
        return isSlotAvailable(venueName, bookingDate, timeSlot);
    }

    // ============================================================
    //  SLOT AVAILABILITY  (prevents double booking)
    // ============================================================

    /**
     * Returns true if the given venue slot is already booked for that date.
     * A booking counts if it exists and is not cancelled.
     */
    public static boolean isSlotBooked(String venueName, String bookingDate, String timeSlot) {
        if (isBlank(venueName) || isBlank(bookingDate) || isBlank(timeSlot)) {
            return false;
        }

        String venue = venueName.trim().toLowerCase(Locale.ROOT);
        String day = normDate(bookingDate);
        String slot = normSlot(timeSlot);

        for (BookingModel b : getAllBookings()) {
            if (b == null) {
                continue;
            }
            String status = b.getStatus() == null ? "" : b.getStatus().toUpperCase(Locale.ROOT);
            if (status.contains("CANCEL")) {
                continue;
            }
            String bVenue = b.getVenueName() == null ? "" : b.getVenueName().trim().toLowerCase(Locale.ROOT);
            if (!bVenue.equals(venue)) {
                continue;
            }
            if (!datesOverlap(b.getBookingDate(), day)) {
                continue;
            }
            if (slotsOverlap(b.getTimeSlot(), slot)) {
                return true;
            }
        }
        return false;
    }

    /** Inverse of {@link #isSlotBooked} for convenience. */
    public static boolean isSlotAvailable(String venueName, String bookingDate, String timeSlot) {
        return !isSlotBooked(venueName, bookingDate, timeSlot);
    }

    /**
     * True while the waitlist engine has this slot reserved for a player who
     * was offered it (10-minute hold). Guarded so a waitlist failure can never
     * break normal booking.
     */
    private static boolean isSlotHeldForWaitlist(String venueName, String bookingDate, String timeSlot) {
        try {
            return com.sport.controller.WaitlistController.WaitlistController
                    .isSlotHeld(venueName, bookingDate, timeSlot);
        } catch (Throwable t) {
            return false;
        }
    }

    // ============================================================
    //  PARTNER / VENUE BOOKING QUERIES
    // ============================================================

    /** All confirmed bookings for a specific venue name. */
    public static ArrayList<BookingModel> getBookingsForVenue(String venueName) {
        ArrayList<BookingModel> result = new ArrayList<>();
        if (isBlank(venueName)) {
            return result;
        }

        String venue = venueName.trim().toLowerCase(Locale.ROOT);
        for (BookingModel b : getAllBookings()) {
            if (b == null || b.getVenueName() == null) {
                continue;
            }
            if (b.getVenueName().trim().toLowerCase(Locale.ROOT).equals(venue)) {
                result.add(b);
            }
        }
        return result;
    }

    /**
     * All bookings belonging to the currently logged-in venue partner,
     * matched by the partner's business email -> business name(s).
     */
    public static ArrayList<BookingModel> getBookingsForPartner(String partnerEmail) {
        ArrayList<BookingModel> result = new ArrayList<>();
        if (isBlank(partnerEmail)) {
            return result;
        }

        List<String> venueNames = new ArrayList<>();
        BusinessModel business = BusinessController.getBusinessByEmail(partnerEmail);
        if (business != null && business.getBusinessName() != null) {
            venueNames.add(business.getBusinessName());
        }
        for (BookingModel b : getAllBookings()) {
            if (b == null) {
                continue;
            }
            boolean matched = false;
            if (b.getVenueName() != null) {
                String v = b.getVenueName().trim().toLowerCase(Locale.ROOT);
                for (String name : venueNames) {
                    if (name != null && name.trim().toLowerCase(Locale.ROOT).equals(v)) {
                        matched = true;
                        break;
                    }
                }
            }
            if (matched) {
                result.add(b);
            }
        }
        return result;
    }

    /** Bookings for the partner currently in {@link com.sport.view.Shared.AppSession}. */
    public static ArrayList<BookingModel> getBookingsForCurrentPartner() {
        return getBookingsForPartner(com.sport.view.Shared.AppSession.getEmail());
    }

    // ============================================================
    //  COACH BOOKINGS
    // ============================================================

    /** All 1-on-1 coach session bookings for a given coach name. */
    public static ArrayList<BookingModel> getBookingsForCoach(String coachName) {
        ArrayList<BookingModel> result = new ArrayList<>();
        if (isBlank(coachName)) {
            return result;
        }
        String name = coachName.trim().toLowerCase(Locale.ROOT);
        for (BookingModel b : getAllBookings()) {
            if (b == null || b.getVenueName() == null) {
                continue;
            }
            String v = b.getVenueName().trim().toLowerCase(Locale.ROOT);
            if (v.startsWith("coach session") && v.contains(name)) {
                result.add(b);
            }
        }
        return result;
    }

    /** Coach sessions for the coach currently in {@link com.sport.view.Shared.AppSession}. */
    public static ArrayList<BookingModel> getBookingsForCurrentCoach() {
        return getBookingsForCoach(com.sport.view.Shared.AppSession.getDisplayName());
    }

    /**
     * Returns true if the given coach already has a confirmed session booked on
     * that date and time slot (so another player cannot book the same session).
     */
    public static boolean isCoachSlotBooked(String coachName, String bookingDate, String timeSlot) {
        if (isBlank(coachName) || isBlank(bookingDate) || isBlank(timeSlot)) {
            return false;
        }
        String name = coachName.trim().toLowerCase(Locale.ROOT);
        String day = normDate(bookingDate);
        String slot = normSlot(timeSlot);

        for (BookingModel b : getBookingsForCoach(coachName)) {
            String status = b.getStatus() == null ? "" : b.getStatus().toUpperCase(Locale.ROOT);
            if (status.contains("CANCEL")) {
                continue;
            }
            if (!datesOverlap(b.getBookingDate(), day)) {
                continue;
            }
            if (slotsOverlap(b.getTimeSlot(), slot)) {
                return true;
            }
        }
        return false;
    }

    /** Inverse of {@link #isCoachSlotBooked}. */
    public static boolean isCoachSlotAvailable(String coachName, String bookingDate, String timeSlot) {
        return !isCoachSlotBooked(coachName, bookingDate, timeSlot);
    }

    // ============================================================
    //  MATCHING HELPERS
    // ============================================================

    /** Normalise a chip/booking date so "Today • Sat, 29 Aug" matches "Sat, 29 Aug 2026". */
    private static String normDate(String date) {
        if (date == null) {
            return "";
        }
        String d = date.trim().toLowerCase(Locale.ROOT);
        int dot = d.indexOf('•');
        if (dot >= 0) {
            d = d.substring(dot + 1).trim();
        }
        return d.replaceAll("\\s+", " ").trim();
    }

    /** Date match: containment on the shared day+month token (e.g. "sat, 29 aug"). */
    private static boolean datesOverlap(String storedDate, String selectedDay) {
        if (isBlank(storedDate) || isBlank(selectedDay)) {
            return false;
        }
        String a = normDate(storedDate);
        String b = selectedDay;
        return a.contains(b) || b.contains(a);
    }

    /** Normalise a single clock time: "07:00 PM" / "7:00 pm - 8:00 pm" -> "7:00 pm". */
    private static String normSlot(String slot) {
        if (slot == null) {
            return "";
        }
        String s = slot.trim().toLowerCase(Locale.ROOT);
        int dash = s.indexOf('-');
        if (dash >= 0) {
            s = s.substring(0, dash).trim();
        }
        s = s.replaceAll("\\s+", " ");
        // strip a leading zero from the hour ("07:00 pm" -> "7:00 pm")
        if (s.length() > 1 && s.charAt(0) == '0' && Character.isDigit(s.charAt(1))) {
            s = s.substring(1);
        }
        return s.trim();
    }

    /** Two slots conflict if their start hour token is the same. */
    private static boolean slotsOverlap(String storedSlot, String selectedSlot) {
        if (isBlank(storedSlot) || isBlank(selectedSlot)) {
            return false;
        }
        String a = normSlot(storedSlot);
        String b = normSlot(selectedSlot);
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        return a.equals(b) || a.startsWith(b) || b.startsWith(a);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String generateBookingId() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder("SS-");

        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }

        return sb.toString();
    }
}
