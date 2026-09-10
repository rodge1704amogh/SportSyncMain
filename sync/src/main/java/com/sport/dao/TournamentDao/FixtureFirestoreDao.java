package com.sport.dao.TournamentDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.TournamentModel.FixtureModel;

import java.util.ArrayList;
import java.util.List;

/** Firestore mirror of the fixtures (collection {@code tournament_fixtures}); 3-second read cache like the slots DAO. */
public class FixtureFirestoreDao {
    private static final String COLLECTION = "tournament_fixtures";
    private static ArrayList<FixtureModel> cache = null;
    private static long cacheAt = 0;

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static synchronized ArrayList<FixtureModel> getAll() {
        if (cache != null && System.currentTimeMillis() - cacheAt < 3000) {
            return new ArrayList<>(cache);
        }
        ArrayList<FixtureModel> result = new ArrayList<>();
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return result;
            }
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            for (QueryDocumentSnapshot doc : documents) {
                FixtureModel f = doc.toObject(FixtureModel.class);
                if (f != null) {
                    result.add(f);
                }
            }
            cache = new ArrayList<>(result);
            cacheAt = System.currentTimeMillis();
        } catch (Exception e) {
            System.out.println("Firestore getAll fixtures failed: " + e.getMessage());
        }
        return result;
    }

    public static synchronized void add(FixtureModel f) {
        if (f == null || f.getFixtureId() == null || f.getFixtureId().trim().isEmpty()) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(f.getFixtureId()).set(f).get();
            cache = null;
        } catch (Exception e) {
            System.out.println("Firestore add fixture failed: " + e.getMessage());
        }
    }

    public static synchronized void remove(String fixtureId) {
        if (fixtureId == null) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(fixtureId).delete().get();
            cache = null;
        } catch (Exception e) {
            System.out.println("Firestore remove fixture failed: " + e.getMessage());
        }
    }
}
