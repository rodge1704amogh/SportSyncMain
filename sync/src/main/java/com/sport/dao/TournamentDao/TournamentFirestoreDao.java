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

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, TournamentModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, document.toObject(TournamentModel.class)));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, TournamentModel> row : rows) {
                tournaments.add(row.getValue());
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
        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(tournamentId).update("status", "CLOSED").get();

        } catch (Exception e) {
            System.out.println("Firestore close tournament registration failed: " + e.getMessage());
        }
    }
}
