package com.sport.dao.AdminDao;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.AdminModel.AdminModel;

import java.util.ArrayList;
import java.util.List;

public class AdminFirestoreDao {
    private static final String COLLECTION = "admins";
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

            // Seed from the same list the local AdminDao uses, so the cloud
            // "admins" collection and the offline/demo login can never disagree.
            java.util.ArrayList<AdminModel> seedAdmins = AdminDao.getAll();
            if (seedAdmins == null || seedAdmins.isEmpty()) {
                seedAdmins = new java.util.ArrayList<>();
                seedAdmins.add(new AdminModel(1, "admin@sportsync.com", "password123",
                        "SportSync Admin", "admin@sportsync.com"));
            }

            for (AdminModel admin : seedAdmins) {
                String email = admin.getEmail();
                if (email == null || !email.contains("@")) {
                    continue; // a cloud doc is keyed by a real email
                }
                db.collection(COLLECTION).document(email.trim().toLowerCase()).set(admin);
            }

            System.out.println("Seeded Firestore admins collection (doc ID = email).");
            seeded = true;
        } catch (Exception e) {
            System.out.println("Admin seeding skipped: " + e.getMessage());
        }
    }

    public static ArrayList<AdminModel> getAll() {
        ArrayList<AdminModel> admins = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return admins;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                admins.add(document.toObject(AdminModel.class));
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll admins failed: " + e.getMessage());
        }

        return admins;
    }

    public static AdminModel getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return null;
            }

            DocumentSnapshot snapshot = db.collection(COLLECTION)
                    .document(email.trim().toLowerCase())
                    .get()
                    .get();

            return snapshot.exists() ? snapshot.toObject(AdminModel.class) : null;

        } catch (Exception e) {
            System.out.println("Firestore get admin by email failed: " + e.getMessage());
            return null;
        }
    }

    public static AdminModel getByUsername(String username) {
        for (AdminModel admin : getAll()) {
            if (admin.getUsername() != null && admin.getUsername().equalsIgnoreCase(username)) {
                return admin;
            }
        }

        return null;
    }

    public static void add(AdminModel admin) {
        if (admin == null) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            String docId = admin.getEmail() != null && !admin.getEmail().trim().isEmpty()
                    ? admin.getEmail().trim().toLowerCase()
                    : admin.getUsername();
            db.collection(COLLECTION).document(docId).set(admin).get();

        } catch (Exception e) {
            System.out.println("Firestore add admin failed: " + e.getMessage());
        }
    }
}