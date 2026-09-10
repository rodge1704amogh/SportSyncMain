package com.sport.dao.TournamentDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.TournamentModel.TournamentRegistrationModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Cloud persistence for tournament team registrations.
 * Collection: "tournament_registrations".
 */
public class TournamentRegistrationFirestoreDao {
    private static final String COLLECTION = "tournament_registrations";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<TournamentRegistrationModel> getAll() {
        ArrayList<TournamentRegistrationModel> result = new ArrayList<>();
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return result;
            }
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            for (QueryDocumentSnapshot doc : documents) {
                TournamentRegistrationModel r = doc.toObject(TournamentRegistrationModel.class);
                if (r != null) {
                    result.add(r);
                }
            }
        } catch (Exception e) {
            System.out.println("Firestore getAll registrations failed: " + e.getMessage());
        }
        return result;
    }

    public static void add(TournamentRegistrationModel registration) {
        if (registration == null || registration.getRegistrationId() == null
                || registration.getRegistrationId().trim().isEmpty()) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(registration.getRegistrationId()).set(registration).get();
        } catch (Exception e) {
            System.out.println("Firestore add registration failed: " + e.getMessage());
        }
    }
}
