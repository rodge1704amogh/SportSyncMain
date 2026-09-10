package com.sport.controller.BusinessController;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.SlotController.SlotController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.view.Shared.AppSession;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * Real, computed numbers for the partner console. Everything is derived from
 * the partner's actual venue bookings ({@link BookingController}), published
 * slots ({@link SlotController}) and their own business records - there are no
 * made-up revenue figures, bank balances or utilization percentages.
 */
public final class PartnerStats {

    private PartnerStats() {
    }

    /** The partner's own business record(s) matched by login email. */
    public static ArrayList<BusinessModel> myBusinesses() {
        ArrayList<BusinessModel> result = new ArrayList<>();
        String email = AppSession.getEmail();
        try {
            for (BusinessModel b : BusinessController.getAllBusinesses()) {
                if (email != null && !email.isBlank() && b.getEmail() != null
                        && b.getEmail().equalsIgnoreCase(email.trim())) {
                    result.add(b);
                }
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    /** Primary business record, or null. */
    public static BusinessModel me() {
        ArrayList<BusinessModel> list = myBusinesses();
        return list.isEmpty() ? null : list.get(0);
    }

    /** Venue name(s) the logged-in partner owns (business names), plus display name fallback. */
    private static ArrayList<String> providerNames() {
        LinkedHashMap<String, String> names = new LinkedHashMap<>();
        for (BusinessModel b : myBusinesses()) {
            if (b.getBusinessName() != null && !b.getBusinessName().isBlank()) {
                names.put(b.getBusinessName().trim().toLowerCase(Locale.ROOT), b.getBusinessName().trim());
            }
        }
        if (names.isEmpty() && AppSession.getDisplayName() != null && !AppSession.getDisplayName().isBlank()) {
            names.put(AppSession.getDisplayName().trim().toLowerCase(Locale.ROOT), AppSession.getDisplayName().trim());
        }
        return new ArrayList<>(names.values());
    }

    /** Live bookings for the partner's venue(s). */
    public static ArrayList<BookingModel> myBookings() {
        try {
            ArrayList<BookingModel> list = BookingController.getBookingsForCurrentPartner();
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /** Slots the partner has published across their venue(s). */
    public static ArrayList<SlotModel> mySlots() {
        ArrayList<SlotModel> all = new ArrayList<>();
        try {
            for (String name : providerNames()) {
                ArrayList<SlotModel> slots = SlotController.getSlotsForProvider(SlotController.PARTNER, name);
                if (slots != null) {
                    for (SlotModel s : slots) {
                        if (!all.contains(s)) {
                            all.add(s);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return all;
    }

    public static int venueCount() {
        int count = myBusinesses().size();
        return Math.max(count, myBookings().isEmpty() ? count : Math.max(count, 1));
    }

    public static int bookingCount() {
        return myBookings().size();
    }

    private static boolean isPaid(BookingModel b) {
        if (isCancelled(b)) {
            return false; // cancelled (refund pending) bookings are never revenue
        }
        String ps = b.getPaymentStatus();
        return ps == null || !ps.toLowerCase(Locale.ROOT).contains("unpaid");
    }

    public static boolean isCancelled(BookingModel b) {
        return b != null && b.getStatus() != null && b.getStatus().toUpperCase(Locale.ROOT).contains("CANCEL");
    }

    /** Bookings cancelled (by anyone) on the partner's venues. */
    public static int cancelledCount() {
        int n = 0;
        for (BookingModel b : myBookings()) {
            if (isCancelled(b)) {
                n++;
            }
        }
        return n;
    }

    /** Bookings on the partner's venues whose date/time is still ahead. */
    public static int upcomingCount() {
        int n = 0;
        for (BookingModel b : myBookings()) {
            if (!isCancelled(b) && !com.sport.controller.PlayerController.PlayerStats.hasOccurred(b)) {
                n++;
            }
        }
        return n;
    }

    public static int paidCount() {
        int n = 0;
        for (BookingModel b : myBookings()) {
            if (isPaid(b)) {
                n++;
            }
        }
        return n;
    }

    public static int pendingCount() {
        return bookingCount() - paidCount() - cancelledCount();
    }

    public static long revenue() {
        long sum = 0;
        for (BookingModel b : myBookings()) {
            if (isPaid(b)) {
                sum += b.getAmount();
            }
        }
        return sum;
    }

    public static long avgBookingValue() {
        int paid = paidCount();
        return paid > 0 ? revenue() / paid : 0;
    }

    /** Total players (sum of party sizes) across bookings. */
    public static int totalPlayers() {
        int n = 0;
        for (BookingModel b : myBookings()) {
            n += Math.max(1, b.getPlayerCount());
        }
        return n;
    }

    /** Revenue split by venue -> rupees. */
    public static LinkedHashMap<String, Long> revenueByVenue() {
        LinkedHashMap<String, Long> map = new LinkedHashMap<>();
        for (BookingModel b : myBookings()) {
            if (!isPaid(b)) {
                continue;
            }
            String venue = b.getVenueName() == null || b.getVenueName().isBlank()
                    ? "Venue" : b.getVenueName().trim();
            map.merge(venue, (long) b.getAmount(), Long::sum);
        }
        return map;
    }

    /** Booking share (count) by venue -> percentage, for utilization-style bars. */
    public static LinkedHashMap<String, Integer> shareByVenue() {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        int total = 0;
        for (BookingModel b : myBookings()) {
            String venue = b.getVenueName() == null || b.getVenueName().isBlank()
                    ? "Venue" : b.getVenueName().trim();
            counts.merge(venue, 1, Integer::sum);
            total++;
        }
        LinkedHashMap<String, Integer> pct = new LinkedHashMap<>();
        for (var e : counts.entrySet()) {
            pct.put(e.getKey(), total > 0 ? (int) Math.round(e.getValue() * 100.0 / total) : 0);
        }
        return pct;
    }

    /** Revenue split by sport -> rupees. */
    public static LinkedHashMap<String, Long> revenueBySport() {
        LinkedHashMap<String, Long> map = new LinkedHashMap<>();
        for (BookingModel b : myBookings()) {
            if (!isPaid(b)) {
                continue;
            }
            String sport = b.getSport() == null || b.getSport().isBlank() ? "Sport" : b.getSport().trim();
            map.merge(sport, (long) b.getAmount(), Long::sum);
        }
        return map;
    }

    public static int openSlotCount() {
        int n = 0;
        for (SlotModel s : mySlots()) {
            try {
                if (!com.sport.controller.PlayerController.BookingController.isSlotBooked(s.getProviderName(), s.getDate(), s.getTimeSlot())) {
                    n++;
                }
            } catch (Exception e) {
                n++;
            }
        }
        return n;
    }

    /** Published hours that already carry a confirmed booking (locked). */
    public static int bookedSlotCount() {
        int n = 0;
        for (SlotModel s : mySlots()) {
            try {
                if (com.sport.controller.PlayerController.BookingController.isSlotBooked(s.getProviderName(), s.getDate(), s.getTimeSlot())) {
                    n++;
                }
            } catch (Exception ignore) {
            }
        }
        return n;
    }

    /** Distinct dates that have published slots. */
    public static int activeSlotDays() {
        LinkedHashMap<String, Boolean> days = new LinkedHashMap<>();
        for (SlotModel s : mySlots()) {
            if (s.getDate() != null) {
                days.put(s.getDate().trim().toLowerCase(Locale.ROOT), true);
            }
        }
        return days.size();
    }
}
