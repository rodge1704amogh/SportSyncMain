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

    public static ArrayList<BookingModel> getAllBookings() {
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
        BookingModel booking = BookingDao.getById(bookingId);

        if (booking == null) {
            return null;
        }

        boolean wasPaid = "PAID".equalsIgnoreCase(booking.getPaymentStatus());
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");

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

        // Hand the freed slot to the queue right now (no waiting for the engine tick).
        boolean offered = false;
        try {
            offered = com.sport.controller.WaitlistController.WaitlistController
                    .onSlotFreed(b.getVenueName(), b.getBookingDate(), b.getTimeSlot());
        } catch (Throwable t) {
            System.out.println("Waitlist hand-off skipped: " + t.getMessage());
        }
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
        // Fallback: match by email too in case data was stored that way.
        String email = partnerEmail.trim().toLowerCase(Locale.ROOT);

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
            if (!matched && b.getPlayerEmail() != null
                    && b.getPlayerEmail().trim().toLowerCase(Locale.ROOT).equals(email)) {
                // (partner-owned demo seed data may carry the owner email)
                matched = false;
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
