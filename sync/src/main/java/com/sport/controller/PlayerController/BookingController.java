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
        return createBookingInternal(playerName, playerEmail, venueName, sport,
                bookingDate, timeSlot, durationHours, playerCount, amount, false);
    }

    /** Booking path used by the waitlist engine: allowed to book a slot that is
     *  temporarily held for the claiming player (hard hold). */
    public static BookingModel createBookingAllowHold(String playerName, String playerEmail, String venueName,
                                                      String sport, String bookingDate, String timeSlot,
                                                      int durationHours, int playerCount, int amount) {
        return createBookingInternal(playerName, playerEmail, venueName, sport,
                bookingDate, timeSlot, durationHours, playerCount, amount, true);
    }

    private static BookingModel createBookingInternal(String playerName, String playerEmail, String venueName,
                                                      String sport, String bookingDate, String timeSlot,
                                                      int durationHours, int playerCount, int amount,
                                                      boolean allowHold) {
        // Slot lock: never allow two confirmed bookings for the same venue + date + slot.
        if (isActuallyBooked(venueName, bookingDate, timeSlot)) {
            return null;
        }
        if (!allowHold
                && com.sport.controller.WaitlistController.WaitlistController
                        .isSlotHeld(venueName, bookingDate, timeSlot)) {
            return null;
        }

        String bookingId = generateBookingId();
        String bookedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        BookingModel booking = new BookingModel(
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

        // Coach sessions notify the coach (the venue path is handled via sendBookingPass).
        if (venueName != null && venueName.trim().toLowerCase().startsWith("coach session")) {
            try {
                com.sport.controller.NotificationController.NotificationController.notifyCoachOfBooking(booking);
            } catch (Exception e) {
                System.out.println("Coach notification skipped: " + e.getMessage());
            }
        }

        return booking;
    }

    public static BookingModel markBookingPaid(String bookingId) {
        BookingModel booking = BookingDao.getById(bookingId);

        if (booking == null) {
            return null;
        }

        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");

        BookingDao.update(booking);
        return booking;
    }

    /** Cancels a confirmed booking so its slot opens up again (which lets the
     *  waitlist engine promote the next player in the queue). */
    public static boolean cancelBooking(String bookingId) {
        BookingModel booking = getBookingById(bookingId);
        if (booking == null) {
            return false;
        }
        String status = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase();
        if (status.contains("CANCEL")) {
            return false; // already cancelled
        }

        booking.setStatus("CANCELLED");
        booking.setPaymentStatus("REFUNDED");
        BookingDao.update(booking);
        return true;
    }

    // ============================================================
    //  SLOT AVAILABILITY  (prevents double booking)
    // ============================================================

    /**
     * Returns true if the given venue slot is not bookable: either a real
     * non-cancelled booking exists for that date+slot, or the waitlist engine
     * is currently holding it for an offered player.
     */
    public static boolean isSlotBooked(String venueName, String bookingDate, String timeSlot) {
        if (isActuallyBooked(venueName, bookingDate, timeSlot)) {
            return true;
        }
        return com.sport.controller.WaitlistController.WaitlistController
                .isSlotHeld(venueName, bookingDate, timeSlot);
    }

    /** A real (non-cancelled) booking already exists for this venue + date + slot. */
    private static boolean isActuallyBooked(String venueName, String bookingDate, String timeSlot) {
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
        if (com.sport.controller.WaitlistController.WaitlistController
                .isSlotHeld("Coach Session • " + coachName, bookingDate, timeSlot)) {
            return true;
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
