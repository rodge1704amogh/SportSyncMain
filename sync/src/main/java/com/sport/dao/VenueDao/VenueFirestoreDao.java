package com.sport.dao.VenueDao;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.VenueModel.VenueModel;

import java.util.ArrayList;
import java.util.List;

public class VenueFirestoreDao {
    private static final String COLLECTION = "venues";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<VenueModel> getAll() {
        ArrayList<VenueModel> venues = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return venues;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                venues.add(document.toObject(VenueModel.class));
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll venues failed: " + e.getMessage());
        }

        return venues;
    }

    public static void add(VenueModel venue) {
        if (venue == null) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document("venue-" + venue.getId()).set(venue).get();

        } catch (Exception e) {
            System.out.println("Firestore add venue failed: " + e.getMessage());
        }
    }
}
