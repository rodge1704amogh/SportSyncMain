package com.sport.dao.PlayerDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.model.PlayerModel.BookingModel;

import java.util.ArrayList;
import java.util.List;

public class BookingFirestoreDao {
    private static final String BOOKINGS_COLLECTION = "bookings";
    private static final String PLAYERS_COLLECTION = "players";
    private static final String PLAYER_BOOKINGS_SUBCOLLECTION = "bookings";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<BookingModel> getAll() {
        ArrayList<BookingModel> bookings = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return bookings;
            }

            ApiFuture<QuerySnapshot> future = db.collection(BOOKINGS_COLLECTION).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            // Newest first: Firestore returns documents in arbitrary order, so
            // order by each document's server-assigned creation time.
            java.util.List<java.util.AbstractMap.SimpleEntry<Long, BookingModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds();
                    }
                } catch (Exception ignore) {
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, document.toObject(BookingModel.class)));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey()));
            for (java.util.AbstractMap.SimpleEntry<Long, BookingModel> row : rows) {
                bookings.add(row.getValue());
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll bookings failed: " + e.getMessage());
        }

        return bookings;
    }

    public static BookingModel getById(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return null;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return null;
            }

            DocumentSnapshot snapshot = db.collection(BOOKINGS_COLLECTION)
                    .document(bookingId)
                    .get()
                    .get();

            if (!snapshot.exists()) {
                return null;
            }

            return snapshot.toObject(BookingModel.class);

        } catch (Exception e) {
            System.out.println("Firestore get booking failed: " + e.getMessage());
            return null;
        }
    }

    public static void add(BookingModel booking) {
        if (booking == null || booking.getBookingId() == null || booking.getBookingId().trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            // 1. Global booking document for Admin/Partner-wide management
            db.collection(BOOKINGS_COLLECTION)
                    .document(booking.getBookingId())
                    .set(booking)
                    .get();

            // 2. User/email-based booking document for Player-specific history
            if (booking.getPlayerEmail() != null && !booking.getPlayerEmail().trim().isEmpty()) {
                String emailDocId = toDocumentId(booking.getPlayerEmail());

                db.collection(PLAYERS_COLLECTION)
                        .document(emailDocId)
                        .collection(PLAYER_BOOKINGS_SUBCOLLECTION)
                        .document(booking.getBookingId())
                        .set(booking)
                        .get();
            }

        } catch (Exception e) {
            System.out.println("Firestore add booking failed: " + e.getMessage());
        }
    }

    public static void update(BookingModel booking) {
        add(booking);
    }

    public static ArrayList<BookingModel> getByPlayerName(String playerName) {
        ArrayList<BookingModel> result = new ArrayList<>();

        if (playerName == null || playerName.trim().isEmpty()) {
            return result;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return result;
            }

            ApiFuture<QuerySnapshot> future = db.collection(BOOKINGS_COLLECTION)
                    .whereEqualTo("playerName", playerName)
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                BookingModel booking = document.toObject(BookingModel.class);
                result.add(booking);
            }

        } catch (Exception e) {
            System.out.println("Firestore get bookings by player name failed: " + e.getMessage());
        }

        return result;
    }

    public static ArrayList<BookingModel> getByPlayerEmail(String playerEmail) {
        ArrayList<BookingModel> result = new ArrayList<>();

        if (playerEmail == null || playerEmail.trim().isEmpty()) {
            return result;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return result;
            }

            String emailDocId = toDocumentId(playerEmail);

            ApiFuture<QuerySnapshot> future = db.collection(PLAYERS_COLLECTION)
                    .document(emailDocId)
                    .collection(PLAYER_BOOKINGS_SUBCOLLECTION)
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                BookingModel booking = document.toObject(BookingModel.class);
                result.add(booking);
            }

        } catch (Exception e) {
            System.out.println("Firestore get bookings by player email failed: " + e.getMessage());
        }

        return result;
    }

    private static String toDocumentId(String email) {
        return email.trim().toLowerCase().replace("/", "_");
    }
}
