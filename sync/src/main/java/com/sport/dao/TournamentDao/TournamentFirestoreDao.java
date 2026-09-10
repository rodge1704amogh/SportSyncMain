package com.sport.dao.TournamentDao;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.TournamentModel.TournamentModel;

import java.util.ArrayList;
import java.util.List;

public class TournamentFirestoreDao {
    private static final String COLLECTION = "tournaments";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<TournamentModel> getAll() {
        ArrayList<TournamentModel> tournaments = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return tournaments;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                tournaments.add(document.toObject(TournamentModel.class));
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll tournaments failed: " + e.getMessage());
        }

        return tournaments;
    }

    public static void add(TournamentModel tournament) {
        if (tournament == null || tournament.getTournamentId() == null) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(tournament.getTournamentId()).set(tournament).get();

        } catch (Exception e) {
            System.out.println("Firestore add tournament failed: " + e.getMessage());
        }
    }

    public static void closeRegistration(String tournamentId) {
        setStatus(tournamentId, "CLOSED");
    }

    /** Writes the whole document (status, deadline, end date, announcement flags). */
    public static void update(TournamentModel tournament) {
        add(tournament);
    }

    public static void setStatus(String tournamentId, String status) {
        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(tournamentId).update("status", status).get();

        } catch (Exception e) {
            System.out.println("Firestore tournament status update failed: " + e.getMessage());
        }
    }
}
