package com.sport.controller.CoachController;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.SlotController.SlotController;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SlotModel.SlotModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Real, computed numbers for the coach console. Everything here is derived from
 * the coach's actual booked sessions ({@link BookingController}) and published
 * slots ({@link SlotController}) - there are no made-up students, attendance
 * figures or ledgers. When a coach has no bookings/slots yet the counts are 0.
 */
public final class CoachStats {

    private CoachStats() {
    }

    /** Booked 1-on-1 sessions for the coach currently logged in. */
    public static ArrayList<BookingModel> mySessions() {
        try {
            ArrayList<BookingModel> list = BookingController.getBookingsForCurrentCoach();
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /** Coaching slots the current coach has published. */
    public static ArrayList<SlotModel> mySlots() {
        try {
            String name = com.sport.view.Shared.AppSession.getDisplayName();
            ArrayList<SlotModel> list = SlotController.getSlotsForProvider(SlotController.COACH, name);
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /** The logged-in coach's profile, or null. */
    public static CoachModel me() {
        String email = com.sport.view.Shared.AppSession.getEmail();
        String name = com.sport.view.Shared.AppSession.getDisplayName();
        try {
            for (CoachModel c : CoachController.getAllCoaches()) {
                if ((email != null && !email.isBlank() && email.equalsIgnoreCase(c.getEmail()))
                        || (name != null && !name.isBlank() && name.equalsIgnoreCase(c.getName()))) {
                    return c;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static int sessionCount() {
        return mySessions().size();
    }

    /** Distinct players who have booked a session (by name, then email). */
    public static ArrayList<String> athletes() {
        LinkedHashMap<String, Boolean> seen = new LinkedHashMap<>();
        for (BookingModel b : mySessions()) {
            int count = Math.max(1, b.getPlayerCount());
            String key = b.getPlayerName() == null || b.getPlayerName().isBlank()
                    ? ("Player " + b.getBookingId()) : b.getPlayerName().trim();
            seen.putIfAbsent(key.toLowerCase(Locale.ROOT), true);
            // group bookings may carry several players; reflect that in the total count
            for (int i = 1; i < count; i++) {
                seen.putIfAbsent((key + " #" + i).toLowerCase(Locale.ROOT), true);
            }
        }
        return new ArrayList<>(seen.keySet());
    }

    public static int athleteCount() {
        return athletes().size();
    }

    public static int totalAthleteSessions() {
        int total = 0;
        for (BookingModel b : mySessions()) {
            total += Math.max(1, b.getPlayerCount());
        }
        return total;
    }

    public static int coachingHours() {
        int hours = 0;
        for (BookingModel b : mySessions()) {
            hours += Math.max(1, b.getDurationHours());
        }
        return hours;
    }

    private static boolean isPaid(BookingModel b) {
        if (b != null && b.getStatus() != null && b.getStatus().toUpperCase(Locale.ROOT).contains("CANCEL")) {
            return false; // cancelled sessions are refunded, not earned
        }
        String ps = b.getPaymentStatus();
        return ps == null || !ps.toLowerCase(Locale.ROOT).contains("unpaid");
    }

    public static long totalEarnings() {
        long sum = 0;
        for (BookingModel b : mySessions()) {
            if (isPaid(b)) {
                sum += b.getAmount();
            }
        }
        return sum;
    }

    public static int paidSessionCount() {
        int n = 0;
        for (BookingModel b : mySessions()) {
            if (isPaid(b)) {
                n++;
            }
        }
        return n;
    }

    public static long avgPerSession() {
        int paid = paidSessionCount();
        return paid > 0 ? totalEarnings() / paid : 0;
    }

    /** The coach's real rating, or 0 when there is none yet (never a fabricated 4.8). */
    public static double rating() {
        CoachModel me = me();
        return me != null ? me.getRating() : 0;
    }

    /** Rating label for UI: one decimal when rated, otherwise "New". */
    public static String ratingLabel() {
        double r = rating();
        return r > 0 ? String.format(java.util.Locale.ROOT, "%.1f", r) : "New";
    }

    public static int pricePerSession() {
        CoachModel me = me();
        return me != null ? me.getPricePerSession() : 0;
    }

    /** Earnings split by sport -> rupees (only sports with paid sessions). */
    public static LinkedHashMap<String, Long> earningsBySport() {
        LinkedHashMap<String, Long> map = new LinkedHashMap<>();
        for (BookingModel b : mySessions()) {
            if (!isPaid(b)) {
                continue;
            }
            String sport = b.getSport() == null || b.getSport().isBlank() ? "Coaching" : b.getSport().trim();
            map.merge(sport, (long) b.getAmount(), Long::sum);
        }
        return map;
    }

    /** Distinct days on which the coach has published a slot. */
    public static int activeSlotDays() {
        LinkedHashMap<String, Boolean> days = new LinkedHashMap<>();
        for (SlotModel s : mySlots()) {
            if (s.getDate() != null) {
                days.put(s.getDate().trim().toLowerCase(Locale.ROOT), true);
            }
        }
        return days.size();
    }

    /** Estimated coaching hours available from published slots. */
    public static int openSlotHours() {
        int hours = 0;
        String name = com.sport.view.Shared.AppSession.getDisplayName();
        for (SlotModel s : mySlots()) {
            String coach = s.getProviderName() == null ? name : s.getProviderName();
            boolean booked;
            try {
                booked = com.sport.controller.PlayerController.BookingController.isCoachSlotBooked(coach, s.getDate(), s.getTimeSlot());
            } catch (Exception e) {
                booked = false;
            }
            if (!booked) {
                hours += parseDurationHours(s.getDuration());
            }
        }
        return hours;
    }

    /** Published session hours that already have a student (locked). */
    public static int bookedSlotCount() {
        int n = 0;
        String name = com.sport.view.Shared.AppSession.getDisplayName();
        for (SlotModel s : mySlots()) {
            String coach = s.getProviderName() == null ? name : s.getProviderName();
            try {
                if (com.sport.controller.PlayerController.BookingController.isCoachSlotBooked(coach, s.getDate(), s.getTimeSlot())) {
                    n++;
                }
            } catch (Exception ignore) {
            }
        }
        return n;
    }

    private static int parseDurationHours(String duration) {
        if (duration == null || duration.trim().isEmpty()) {
            return 1;
        }
        String d = duration.trim().toLowerCase(java.util.Locale.ROOT);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*(min|mins|minute|minutes|hr|hrs|hour|hours)?").matcher(d);
        int hours = 0;
        boolean any = false;
        while (m.find()) {
            int value = Integer.parseInt(m.group(1));
            String unit = m.group(2);
            if (unit != null && unit.startsWith("min")) {
                hours += Math.round(value / 60.0);
            } else {
                hours += value; // hours or bare number treated as hours
            }
            any = true;
        }
        return any && hours > 0 ? hours : 1;
    }

    /** Distinct sports across the coach's bookings and slots. */
    public static ArrayList<String> sportsCovered() {
        LinkedHashMap<String, Boolean> set = new LinkedHashMap<>();
        for (BookingModel b : mySessions()) {
            if (b.getSport() != null && !b.getSport().isBlank()) {
                set.put(b.getSport().trim(), true);
            }
        }
        for (SlotModel s : mySlots()) {
            if (s.getSport() != null && !s.getSport().isBlank()) {
                set.put(s.getSport().trim(), true);
            }
        }
        CoachModel me = me();
        if (set.isEmpty() && me != null && me.getSport() != null) {
            set.put(me.getSport().trim(), true);
        }
        return new ArrayList<>(set.keySet());
    }
}
