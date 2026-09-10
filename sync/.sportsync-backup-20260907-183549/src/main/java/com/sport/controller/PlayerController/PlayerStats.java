package com.sport.controller.PlayerController;

import com.sport.model.PlayerModel.BookingModel;

import java.util.ArrayList;

/**
 * Real, computed figures for the player console. Everything here is derived
 * from the logged-in player's actual bookings ({@link BookingController}) and
 * tournament entries ({@link TournamentDao}) - there are no seeded point
 * balances, fabricated "matches played" counts or bonus figures.
 */
public final class PlayerStats {

    private PlayerStats() {
    }

    /** Bookings belonging to the currently logged-in player (email = unique key). */
    public static ArrayList<BookingModel> myBookings() {
        ArrayList<BookingModel> out = new ArrayList<>();
        try {
            String email = com.sport.view.Shared.AppSession.getEmail();
            String name = com.sport.view.Shared.AppSession.getDisplayName();
            String emailKey = email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
            String nameKey = name == null ? "" : name.trim().toLowerCase(java.util.Locale.ROOT);
            for (BookingModel b : BookingController.getAllBookings()) {
                if (b == null) {
                    continue;
                }
                if (belongsToPlayer(b, emailKey, nameKey)) {
                    out.add(b);
                }
            }
        } catch (Exception e) {
            return out;
        }
        return out;
    }

    /**
     * Ownership test: the unique key is the player email. A booking belongs to
     * the logged-in player when its email matches; a booking with NO email
     * (legacy/local) falls back to a display-name match. This avoids loose
     * name matching pulling in other players' bookings.
     */
    public static boolean belongsToPlayer(BookingModel b, String emailKey, String nameKey) {
        String bEmail = b.getPlayerEmail();
        boolean hasEmail = bEmail != null && !bEmail.trim().isEmpty();
        if (hasEmail && !emailKey.isEmpty()) {
            return bEmail.trim().toLowerCase(java.util.Locale.ROOT).equals(emailKey);
        }
        // Only when the booking carries no email do we use the name (legacy rows).
        if (!hasEmail && !nameKey.isEmpty()) {
            String bName = b.getPlayerName();
            return bName != null && !bName.trim().isEmpty()
                    && bName.trim().toLowerCase(java.util.Locale.ROOT).equals(nameKey);
        }
        return false;
    }

    /** A booking is "active" when paid/confirmed and not cancelled. */
    private static boolean isActive(BookingModel b) {
        String st = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
        String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase();
        if (st.contains("CANCEL") || pay.contains("UNPAID") || pay.contains("PENDING") || pay.contains("FAIL")) {
            return false;
        }
        return pay.contains("PAID") || pay.contains("SUCCESS") || pay.contains("CONFIRM");
    }

    /**
     * Active sessions whose date has already passed (or is today with the start
     * time elapsed) - i.e. the player has actually PLAYED them. Future bookings
     * are NOT counted here.
     */
    public static int sessionsPlayed() {
        int n = 0;
        for (BookingModel b : myBookings()) {
            if (isActive(b) && hasOccurred(b)) {
                n += Math.max(1, b.getPlayerCount());
            }
        }
        return n;
    }

    /** Active sessions that are still in the future (booked but not yet played). */
    public static int upcomingSessions() {
        int n = 0;
        for (BookingModel b : myBookings()) {
            if (isActive(b) && !hasOccurred(b)) {
                n += Math.max(1, b.getPlayerCount());
            }
        }
        return n;
    }

    /**
     * True when the booking's date is strictly before today, or it is today and
     * the start hour has already passed. Dates we cannot parse are treated as
     * "not yet played" (so a future booking is never wrongly counted as played).
     */
    public static boolean hasOccurred(BookingModel b) {
        try {
            java.time.LocalDate bd = parseBookingDate(b.getBookingDate());
            if (bd == null) {
                return false;
            }
            java.time.LocalDate today = java.time.LocalDate.now();
            if (bd.isBefore(today)) {
                return true;
            }
            if (bd.isAfter(today)) {
                return false;
            }
            // Same day: compare the slot start time to the current clock.
            java.time.LocalTime start = parseStartTime(b.getTimeSlot());
            if (start == null) {
                return false;
            }
            return start.isBefore(java.time.LocalTime.now());
        } catch (Exception e) {
            return false;
        }
    }

    /** Parses the various booking date strings ("EEE, dd MMM yyyy", "EEE, dd MMM") into a LocalDate. */
    static java.time.LocalDate parseBookingDate(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        // Robust path first: the shared slot-key parser understands "Today • Sun, 06 Sep",
        // "Tue, 08 Sep", "Fri, 05 Sep 2026", ISO and numeric dates, and never depends on the
        // weekday token being right (strict weekday parsing used to return null here).
        try {
            String key = com.sport.controller.SlotController.SlotController.dateKeyForSlot(s);
            if (key != null && key.length() == 10) {
                return java.time.LocalDate.parse(key);
            }
        } catch (Exception ignore) {
        }
        // "EEE, dd MMM yyyy" (venue/coach booking screens)
        for (String f : new String[]{"EEE, dd MMM yyyy", "dd MMM yyyy", "EEE, dd MMM", "dd MMM"}) {
            try {
                java.time.LocalDate d = java.time.LocalDate.parse(s,
                        java.time.format.DateTimeFormatter.ofPattern(f, java.util.Locale.ENGLISH));
                if (!f.contains("yyyy")) {
                    d = d.withYear(java.time.LocalDate.now().getYear());
                }
                return d;
            } catch (Exception ignore) {
            }
        }
        return null;
    }

    /** Parses a slot/range start time ("06:00 AM", "06:00 AM - 07:00 AM") to LocalTime. */
    static java.time.LocalTime parseStartTime(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        int dash = s.indexOf('-');
        if (dash >= 0) {
            s = s.substring(0, dash).trim();
        }
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(\\d{1,2}):(\\d{2})\\s*(am|pm)?")
                .matcher(s.toLowerCase(java.util.Locale.ROOT));
        if (!m.find()) {
            return null;
        }
        int hh = Integer.parseInt(m.group(1));
        int mm = Integer.parseInt(m.group(2));
        String ap = m.group(3);
        if (ap != null) {
            if (hh == 12) {
                hh = 0;
            }
            if ("pm".equals(ap)) {
                hh += 12;
            }
        }
        try {
            return java.time.LocalTime.of(hh % 24, mm);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Loyalty points earned from real PAID bookings (granted at purchase):
     * 50 pts per confirmed booking + 1 pt per ₹10 paid. A new player with no
     * paid bookings honestly has 0 points.
     */
    public static int rewardPoints() {
        int points = 0;
        for (BookingModel b : myBookings()) {
            if (!isActive(b)) {
                continue;
            }
            points += 50;
            points += Math.max(0, b.getAmount()) / 10;
        }
        return points;
    }

    /** Progress (0..1) toward the next 600-point milestone. */
    public static double milestoneProgress() {
        int points = rewardPoints();
        if (points >= 600) {
            return 1.0;
        }
        return points / 600.0;
    }
}
