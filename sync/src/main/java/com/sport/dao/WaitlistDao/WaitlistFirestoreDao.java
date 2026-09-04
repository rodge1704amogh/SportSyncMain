package com.sport.dao.WaitlistDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.WaitlistModel.WaitlistModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Firestore-backed store for waitlist entries (collection {@code waitlists}).
 * Mirrors the local {@link WaitlistDao}; WaitlistDao prefers Firestore when
 * connected and falls back to its in-memory list otherwise, so queues survive
 * app restarts exactly like bookings/notifications do.
 */
public class WaitlistFirestoreDao {

    private static final String COLLECTION = "waitlists";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<WaitlistModel> getAll() {
        ArrayList<WaitlistModel> out = new ArrayList<>();
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return out;
            }

            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, WaitlistModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                WaitlistModel entry = document.toObject(WaitlistModel.class);
                if (entry != null && (entry.getId() == null || entry.getId().trim().isEmpty())) {
                    entry.setId(document.getId());
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, entry));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, WaitlistModel> row : rows) {
                if (row.getValue() != null) {
                    out.add(row.getValue());
                }
            }
        } catch (Exception e) {
            System.out.println("Firestore getAll waitlists failed: " + e.getMessage());
        }
        return out;
    }

    public static WaitlistModel getById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return null;
            }

            DocumentSnapshot snapshot = db.collection(COLLECTION).document(id).get().get();
            if (!snapshot.exists()) {
                return null;
            }
            WaitlistModel entry = snapshot.toObject(WaitlistModel.class);
            if (entry != null && (entry.getId() == null || entry.getId().trim().isEmpty())) {
                entry.setId(snapshot.getId());
            }
            return entry;
        } catch (Exception e) {
            System.out.println("Firestore get waitlist failed: " + e.getMessage());
            return null;
        }
    }

    public static void add(WaitlistModel entry) {
        if (entry == null || entry.getId() == null || entry.getId().trim().isEmpty()) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(entry.getId()).set(entry).get();
        } catch (Exception e) {
            System.out.println("Firestore add waitlist failed: " + e.getMessage());
        }
    }

    public static void update(WaitlistModel entry) {
        add(entry);
    }

    public static void remove(String id) {
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(id).delete().get();
        } catch (Exception e) {
            System.out.println("Firestore delete waitlist failed: " + e.getMessage());
        }
    }
}
