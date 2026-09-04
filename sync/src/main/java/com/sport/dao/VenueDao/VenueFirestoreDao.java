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

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, VenueModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, document.toObject(VenueModel.class)));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, VenueModel> row : rows) {
                venues.add(row.getValue());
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
