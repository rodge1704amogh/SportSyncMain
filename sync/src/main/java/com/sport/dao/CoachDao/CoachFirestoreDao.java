package com.sport.dao.CoachDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.CoachModel.CoachModel;

import java.util.ArrayList;
import java.util.List;

public class CoachFirestoreDao {
    private static final String COLLECTION = "coaches";
    private static boolean seeded = false;

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static void ensureSeeded() {
        if (seeded || !isAvailable()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            if (!db.collection(COLLECTION).get().get().isEmpty()) {
                seeded = true;
                return;
            }

            for (CoachModel coach : CoachDao.getAll()) {
                db.collection(COLLECTION).document(toDocumentId(coach.getEmail())).set(coach);
            }

            System.out.println("Seeded Firestore coaches collection (doc ID = email).");
            seeded = true;
        } catch (Exception e) {
            System.out.println("Coach seeding skipped: " + e.getMessage());
        }
    }

    public static ArrayList<CoachModel> getAll() {
        ArrayList<CoachModel> coaches = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return coaches;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, CoachModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, document.toObject(CoachModel.class)));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, CoachModel> row : rows) {
                coaches.add(row.getValue());
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll coaches failed: " + e.getMessage());
        }

        return coaches;
    }

    public static CoachModel getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return null;
            }

            DocumentSnapshot snapshot = db.collection(COLLECTION)
                    .document(toDocumentId(email))
                    .get()
                    .get();

            return snapshot.exists() ? snapshot.toObject(CoachModel.class) : null;

        } catch (Exception e) {
            System.out.println("Firestore get coach by email failed: " + e.getMessage());
            return null;
        }
    }

    public static void add(CoachModel coach) {
        if (coach == null || coach.getEmail() == null || coach.getEmail().trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(toDocumentId(coach.getEmail())).set(coach).get();

        } catch (Exception e) {
            System.out.println("Firestore add coach failed: " + e.getMessage());
        }
    }

    public static CoachModel login(String email, String password) {
        CoachModel coach = getByEmail(email);

        if (coach == null) {
            return null;
        }

        if (coach.getPassword() != null && coach.getPassword().equals(password)) {
            return coach;
        }

        return null;
    }

    private static String toDocumentId(String email) {
        return email.trim().toLowerCase().replace("/", "_");
    }
}
