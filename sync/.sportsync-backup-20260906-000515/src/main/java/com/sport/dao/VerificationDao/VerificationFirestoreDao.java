package com.sport.dao.VerificationDao;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.VerificationModel.VerificationModel;

import java.util.ArrayList;
import java.util.List;

public class VerificationFirestoreDao {
    private static final String COLLECTION = "verifications";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static void add(VerificationModel request) {
        if (request == null || request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(request.getEmail().trim().toLowerCase()).set(request).get();

        } catch (Exception e) {
            System.out.println("Firestore add verification failed: " + e.getMessage());
        }
    }

    public static ArrayList<VerificationModel> getAll() {
        ArrayList<VerificationModel> requests = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return requests;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                requests.add(document.toObject(VerificationModel.class));
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll verifications failed: " + e.getMessage());
        }

        return requests;
    }

    /** Overwrites the whole document (email is the doc ID) - used to persist draft edits and approvals. */
    public static void update(VerificationModel request) {
        add(request); // set() with the same doc ID replaces the document
    }

    public static void updateStatus(String email, String status) {
        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(email.trim().toLowerCase()).update("status", status).get();

        } catch (Exception e) {
            System.out.println("Firestore update verification failed: " + e.getMessage());
        }
    }
}
