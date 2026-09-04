package com.sport.controller.StatsController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.PlayerController.PlayerController;
import com.sport.controller.VenueController.VenueController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.PlayerModel.PlayerModel;
import com.sport.model.VenueModel.VenueModel;

import java.util.Locale;

/**
 * Live platform-wide numbers used on the public/pre-login screens.
 * Every value is computed fresh from the real catalogs (merged cloud + local),
 * so the landing stats automatically reflect new venues, approved coaches and
 * every confirmed booking - no hardcoded figures.
 */
public final class PlatformStats {

    private PlatformStats() {
    }

    /** Player-visible venue listings (seeded + approved partners). */
    public static int venueCount() {
        try {
            return VenueController.getAllVenues().size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Certified/registered coaches visible on the platform. */
    public static int coachCount() {
        try {
            return CoachController.getAllCoaches().size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Total confirmed bookings made so far (venues + coaching sessions). */
    public static int bookingCount() {
        try {
            int n = 0;
            for (BookingModel b : BookingController.getAllBookings()) {
                String st = b.getStatus();
                if (st == null || !st.toUpperCase().contains("CANCEL")) {
                    n++;
                }
            }
            return n;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Registered players. */
    public static int playerCount() {
        try {
            return PlayerController.getAllPlayers().size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Onboarded venue partners. */
    public static int partnerCount() {
        try {
            return BusinessController.getAllBusinesses().size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Total collected revenue across PAID bookings only (₹). */
    public static long totalRevenue() {
        long sum = 0;
        try {
            for (BookingModel b : BookingController.getAllBookings()) {
                String st = b.getStatus();
                if (st != null && st.toUpperCase().contains("CANCEL")) {
                    continue; // refunded - excluded from revenue
                }
                String ps = b.getPaymentStatus();
                boolean unpaid = ps != null && ps.toLowerCase().contains("unpaid");
                if (!unpaid) {
                    sum += b.getAmount();
                }
            }
        } catch (Exception ignore) {
        }
        return sum;
    }

    /** Revenue compacted as ₹xK or ₹xL for tight stat cards. */
    public static String revenueLabel() {
        long r = totalRevenue();
        if (r >= 100000) {
            return String.format(Locale.US, "₹%.2fL", r / 100000.0);
        }
        if (r >= 1000) {
            return String.format(Locale.US, "₹%.1fK", r / 1000.0);
        }
        return "₹" + r;
    }

    /** Average occupancy across venue listings has no real per-slot data source;
     *  expose a conservative real proxy: share of venues that have any booking. */
    public static int occupancyPercent() {
        try {
            int venues = venueCount();
            if (venues == 0) {
                return 0;
            }
            java.util.Set<String> bookedVenues = new java.util.HashSet<>();
            for (BookingModel b : BookingController.getAllBookings()) {
                if (b.getVenueName() != null) {
                    bookedVenues.add(b.getVenueName().trim().toLowerCase(Locale.ROOT));
                }
            }
            int withBookings = 0;
            for (VenueModel v : VenueController.getAllVenues()) {
                if (v.getName() != null && bookedVenues.contains(v.getName().trim().toLowerCase(Locale.ROOT))) {
                    withBookings++;
                }
            }
            return (int) Math.round(100.0 * withBookings / venues);
        } catch (Exception e) {
            return 0;
        }
    }

    /** Average rating across rated coaches and venues (0 if none rated yet). */
    public static double averageRating() {
        double sum = 0;
        int n = 0;
        try {
            for (CoachModel c : CoachController.getAllCoaches()) {
                if (c.getRating() > 0) {
                    sum += c.getRating();
                    n++;
                }
            }
        } catch (Exception ignore) {
        }
        try {
            for (VenueModel v : VenueController.getAllVenues()) {
                if (v.getRating() > 0) {
                    sum += v.getRating();
                    n++;
                }
            }
        } catch (Exception ignore) {
        }
        return n == 0 ? 0 : sum / n;
    }

    /** Distinct sports offered across real venues (0 when there are no venues). */
    public static int sportCount() {
        try {
            java.util.Set<String> sports = new java.util.HashSet<>();
            for (VenueModel v : VenueController.getAllVenues()) {
                if (v.getSport() != null && !v.getSport().trim().isEmpty()
                        && !"Multi-Sport".equalsIgnoreCase(v.getSport().trim())) {
                    sports.add(v.getSport().trim().toLowerCase(Locale.ROOT));
                }
            }
            return sports.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Lowest hourly price across venues with a real price (> 0); 0 when none. */
    public static int minVenuePrice() {
        try {
            int min = 0;
            for (VenueModel v : VenueController.getAllVenues()) {
                int price = v.getPrice();
                if (price > 0 && (min == 0 || price < min)) {
                    min = price;
                }
            }
            return min;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Published venue slots that are still open (not booked), live. */
    public static int openSlotsTotal() {
        int open = 0;
        try {
            for (VenueModel v : VenueController.getAllVenues()) {
                String name = v.getName();
                if (name == null) {
                    continue;
                }
                for (com.sport.model.SlotModel.SlotModel slot
                        : com.sport.controller.SlotController.SlotController.getVenueSlots(name)) {
                    String range = com.sport.controller.SlotController.SlotController.slotRangeLabel(slot);
                    if (!BookingController.isSlotBooked(name, slot.getDate(), range)) {
                        open++;
                    }
                }
            }
        } catch (Exception ignore) {
        }
        return open;
    }

    public static String sportLabel() {
        return String.valueOf(sportCount());
    }

    public static String openSlotsLabel() {
        return String.valueOf(openSlotsTotal());
    }

    /** e.g. "Rs.400+"; "New" when no priced venues exist yet. */
    public static String minPriceLabel() {
        int min = minVenuePrice();
        return min > 0 ? "\u20b9" + min + "+" : "New";
    }

    /* ---- display helpers (real numbers, honest "0" when empty) ---- */

    public static String venueLabel() {
        return String.valueOf(venueCount());
    }

    public static String bookingsLabel() {
        return String.valueOf(bookingCount());
    }

    public static String coachesLabel() {
        return String.valueOf(coachCount());
    }

    public static String ratingLabel() {
        double r = averageRating();
        if (r <= 0) {
            return "New";
        }
        return String.format(Locale.US, "%.1f", r);
    }

    /** Rating line for a single venue card (uses its real rating if known). */
    public static String venueRatingLine(VenueModel venue) {
        String stars;
        if (venue != null && venue.getRating() > 0) {
            stars = String.format(Locale.US, "%.1f", venue.getRating()) + " rating";
        } else {
            stars = "New listing";
        }
        return "⭐ " + stars + " • Live slots • Instant confirmation";
    }
}
