package com.sport.controller.VenueController;

import com.sport.dao.VenueDao.VenueDao;
import com.sport.dao.VenueDao.VenueFirestoreDao;
import com.sport.model.VenueModel.VenueModel;

import java.util.ArrayList;

public class VenueController {

    private static boolean seedAttempted = false;

    public static ArrayList<VenueModel> getAllVenues() {
        if (VenueFirestoreDao.isAvailable()) {
            ArrayList<VenueModel> cloud = VenueFirestoreDao.getAll();

            if (!cloud.isEmpty()) {
                return cloud;
            }

            if (!seedAttempted) {
                seedAttempted = true;
                System.out.println("Seeding Firestore venues collection with demo venues...");
                for (VenueModel venue : VenueDao.getAll()) {
                    VenueFirestoreDao.add(venue);
                }
                return VenueDao.getAll();
            }
        }

        return VenueDao.getAll();
    }

    public static VenueModel getVenueById(int id) {
        for (VenueModel venue : getAllVenues()) {
            if (venue.getId() == id) {
                return venue;
            }
        }
        return null;
    }
}
