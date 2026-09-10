package com.sport.dao.NotificationDao;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.NotificationModel.NotificationModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Firestore-backed notification feed (collection "notifications", doc ID =
 * notification id). Mirrors the in-memory NotificationDao so broadcasts (new
 * slots, new tournaments, booking updates) persist and sync across consoles.
 */
public class NotificationFirestoreDao {

    private static final String COLLECTION = "notifications";
    private static boolean seeded = false;

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    /** Every notification, newest first (by createdAt, falling back to insertion order). */
    public static ArrayList<NotificationModel> getAll() {
        ArrayList<NotificationModel> list = new ArrayList<>();

        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return list;
            }

            List<QueryDocumentSnapshot> documents = db.collection(COLLECTION).get().get().getDocuments();
            for (QueryDocumentSnapshot document : documents) {
                NotificationModel n = document.toObject(NotificationModel.class);
                if (n != null) {
                    if (n.getId() == null || n.getId().trim().isEmpty()) {
                        n.setId(document.getId());
                    }
                    list.add(n);
                }
            }

            list.sort(Comparator.comparingLong(NotificationModel::getCreatedAt).reversed());

        } catch (Exception e) {
            System.out.println("Firestore getAll notifications failed: " + e.getMessage());
        }

        return list;
    }

    public static void add(NotificationModel n) {
        if (n == null || n.getId() == null || n.getId().trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(n.getId().trim()).set(n).get();

        } catch (Exception e) {
            System.out.println("Firestore add notification failed: " + e.getMessage());
        }
    }

    /**
     * Per-user read flag: personal notifications flip "read", broadcasts add the
     * e-mail to "readBy" so other recipients still see them as unread.
     */
    public static void markReadFor(String id, String email, boolean personal) {
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        if (personal || email == null || email.trim().isEmpty()) {
            markRead(id);
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(id.trim())
                    .update("readBy", com.google.cloud.firestore.FieldValue.arrayUnion(email.trim().toLowerCase())).get();
        } catch (Exception e) {
            System.out.println("Firestore mark-read-for notification failed: " + e.getMessage());
        }
    }

    /** Per-user dismiss (hide) flag; mirrors {@link #markReadFor}. */
    public static void dismissFor(String id, String email, boolean personal) {
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            if (personal || email == null || email.trim().isEmpty()) {
                db.collection(COLLECTION).document(id.trim()).update("dismissed", true, "read", true).get();
            } else {
                String who = email.trim().toLowerCase();
                db.collection(COLLECTION).document(id.trim()).update(
                        "dismissedBy", com.google.cloud.firestore.FieldValue.arrayUnion(who),
                        "readBy", com.google.cloud.firestore.FieldValue.arrayUnion(who)).get();
            }
        } catch (Exception e) {
            System.out.println("Firestore dismiss notification failed: " + e.getMessage());
        }
    }

    /** Flip the read flag of one notification document. */
    public static void markRead(String id) {
        if (id == null || id.trim().isEmpty()) {
            return;
        }

        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }

            db.collection(COLLECTION).document(id.trim()).update("read", true).get();

        } catch (Exception e) {
            System.out.println("Firestore mark-read notification failed: " + e.getMessage());
        }
    }

    /**
     * One-time seed: if the cloud collection is empty, push the local default
     * feed so a connected app still shows demo alerts before any broadcast.
     */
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

            for (NotificationModel n : NotificationDao.defaultSeed()) {
                db.collection(COLLECTION).document(n.getId()).set(n);
            }

            System.out.println("Seeded Firestore notifications collection.");
            seeded = true;
        } catch (Exception e) {
            System.out.println("Notification seeding skipped: " + e.getMessage());
        }
    }
}
