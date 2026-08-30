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
}
