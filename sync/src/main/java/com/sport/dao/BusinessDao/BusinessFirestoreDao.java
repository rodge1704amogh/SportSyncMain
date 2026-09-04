package com.sport.dao.BusinessDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.BusinessModel.BusinessModel;

import java.util.ArrayList;
import java.util.List;

public class BusinessFirestoreDao {
    private static final String COLLECTION = "businesses";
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

            for (BusinessModel business : BusinessDao.getAll()) {
                db.collection(COLLECTION).document(toDocumentId(business.getEmail())).set(business);
            }

            System.out.println("Seeded Firestore businesses collection (doc ID = email).");
            seeded = true;
        } catch (Exception e) {
            System.out.println("Business seeding skipped: " + e.getMessage());
        }
    }

    public static ArrayList<BusinessModel> getAll() {
        ArrayList<BusinessModel> businesses = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return businesses;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, BusinessModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, document.toObject(BusinessModel.class)));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, BusinessModel> row : rows) {
                businesses.add(row.getValue());
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll businesses failed: " + e.getMessage());
        }

        return businesses;
    }

    public static BusinessModel getByEmail(String email) {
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

            return snapshot.exists() ? snapshot.toObject(BusinessModel.class) : null;

        } catch (Exception e) {
            System.out.println("Firestore get business by email failed: " + e.getMessage());
            return null;
        }
    }

    public static void add(BusinessModel business) {
        if (business == null || business.getEmail() == null || business.getEmail().trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(toDocumentId(business.getEmail())).set(business).get();

        } catch (Exception e) {
            System.out.println("Firestore add business failed: " + e.getMessage());
        }
    }

    public static BusinessModel login(String email, String password) {
        BusinessModel business = getByEmail(email);

        if (business == null) {
            return null;
        }

        if (business.getPassword() != null && business.getPassword().equals(password)) {
            return business;
        }

        return null;
    }

    private static String toDocumentId(String email) {
        return email.trim().toLowerCase().replace("/", "_");
    }
}
