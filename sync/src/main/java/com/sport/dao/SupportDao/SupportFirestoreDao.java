package com.sport.dao.SupportDao;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.SupportModel.SupportModel;

import java.util.ArrayList;
import java.util.List;

public class SupportFirestoreDao {
    private static final String COLLECTION = "support_tickets";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<SupportModel> getAll() {
        ArrayList<SupportModel> tickets = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return tickets;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                tickets.add(document.toObject(SupportModel.class));
            }

        } catch (Exception e) {
            System.out.println("Firestore getAll support tickets failed: " + e.getMessage());
        }

        return tickets;
    }

    public static void add(SupportModel ticket) {
        if (ticket == null || ticket.getTicketId() == null) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(ticket.getTicketId()).set(ticket).get();

        } catch (Exception e) {
            System.out.println("Firestore add support ticket failed: " + e.getMessage());
        }
    }

    public static void markResolved(String ticketId) {
        try {
            Firestore db = FirebaseService.getFirestore();

            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(ticketId).update("status", "RESOLVED").get();

        } catch (Exception e) {
            System.out.println("Firestore resolve support ticket failed: " + e.getMessage());
        }
    }
}
