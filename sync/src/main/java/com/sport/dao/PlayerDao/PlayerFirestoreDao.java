package com.sport.dao.PlayerDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.model.PlayerModel.PlayerModel;

import java.util.ArrayList;
import java.util.List;

public class PlayerFirestoreDao {
    private static final String COLLECTION = "players";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<PlayerModel> getAll() {
        ArrayList<PlayerModel> players = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return players;
            }

            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, PlayerModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, document.toObject(PlayerModel.class)));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, PlayerModel> row : rows) {
                players.add(row.getValue());
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll players failed: " + e.getMessage());
        }

        return players;
    }

    public static PlayerModel getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return null;
            }

            String documentId = toDocumentId(email);

            DocumentSnapshot snapshot = db.collection(COLLECTION)
                    .document(documentId)
                    .get()
                    .get();

            if (!snapshot.exists()) {
                return null;
            }

            return snapshot.toObject(PlayerModel.class);

        } catch (Exception e) {
            System.out.println("Firestore get player by email failed: " + e.getMessage());
            return null;
        }
    }

    public static void add(PlayerModel player) {
        if (player == null || player.getEmail() == null || player.getEmail().trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            String documentId = toDocumentId(player.getEmail());
            db.collection(COLLECTION).document(documentId).set(player).get();

        } catch (Exception e) {
            System.out.println("Firestore add player failed: " + e.getMessage());
        }
    }

    public static PlayerModel login(String email, String password) {
        PlayerModel player = getByEmail(email);

        if (player == null) {
            return null;
        }

        if (player.getPassword() != null && player.getPassword().equals(password)) {
            return player;
        }

        return null;
    }

    private static String toDocumentId(String email) {
        return email.trim().toLowerCase().replace("/", "_");
    }
}
