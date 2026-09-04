package com.sport.dao.VenueDao;

import com.sport.model.VenueModel.VenueModel;

import java.util.ArrayList;

public class VenueDao {
    private static final ArrayList<VenueModel> venueList = new ArrayList<>();

    static {
        venueList.add(new VenueModel(1, "Turf Arena Baner", "Football • Box Cricket", "Baner", 900, 4.8, 2.4, 8, "STADIUM", "LIVE"));
        venueList.add(new VenueModel(2, "Smash Point Kothrud", "Badminton", "Kothrud", 400, 4.7, 4.1, 14, "BADMINTON", "LIVE"));
        venueList.add(new VenueModel(3, "Greenfield Cricket Hub", "Cricket", "Hinjawadi", 1200, 4.6, 8.6, 6, "CRICKET", "LIVE"));
        venueList.add(new VenueModel(4, "Rooftop Rally Courts", "Tennis • Pickleball", "Viman Nagar", 700, 4.9, 11.2, 5, "TENNIS", "LIVE"));
        venueList.add(new VenueModel(5, "AquaFit Sports Club", "Swimming", "Kalyani Nagar", 550, 4.7, 9.5, 9, "SWIMMING", "LIVE"));
        venueList.add(new VenueModel(6, "LevelUp Gaming Lounge", "Gaming", "Baner", 250, 4.5, 2.1, 12, "GAMING", "LIVE"));
    }

    public static ArrayList<VenueModel> getAll() {
        return venueList;
    }

    public static VenueModel getById(int id) {
        for (VenueModel venue : venueList) {
            if (venue.getId() == id) {
                return venue;
            }
        }
        return null;
    }

    /**
     * Registers a venue listing (e.g. one created when a partner's onboarding is
     * approved) so players can find it in Explore/search. Idempotent by name.
     */
    public static void add(VenueModel venue) {
        if (venue == null || venue.getName() == null) {
            return;
        }
        for (VenueModel existing : venueList) {
            if (existing.getName() != null
                    && existing.getName().equalsIgnoreCase(venue.getName().trim())) {
                return; // already listed
            }
        }
        if (venue.getId() <= 0) {
            venue.setId(nextId());
        }
        venueList.add(0, venue); // newest first
    }

    public static int nextId() {
        int max = 0;
        for (VenueModel v : venueList) {
            max = Math.max(max, v.getId());
        }
        return max + 1;
    }

    public static VenueModel getByName(String name) {
        if (name == null) {
            return null;
        }
        String target = name.trim();
        for (VenueModel v : venueList) {
            if (v.getName() != null && v.getName().equalsIgnoreCase(target)) {
                return v;
            }
        }
        return null;
    }

    /** Updates a venue's hourly rate in the local catalog (matched by name). */
    public static void updatePrice(String name, int price) {
        VenueModel v = getByName(name);
        if (v != null) {
            v.setPrice(price);
        }
    }

    /** Replaces a venue's details in the local catalog (matched by name). */
    public static void update(VenueModel venue) {
        if (venue == null || venue.getName() == null) {
            return;
        }
        for (int i = 0; i < venueList.size(); i++) {
            if (venueList.get(i).getName() != null
                    && venueList.get(i).getName().equalsIgnoreCase(venue.getName().trim())) {
                venueList.set(i, venue);
                return;
            }
        }
        if (venue.getId() <= 0) {
            venue.setId(nextId());
        }
        venueList.add(0, venue);
    }
}