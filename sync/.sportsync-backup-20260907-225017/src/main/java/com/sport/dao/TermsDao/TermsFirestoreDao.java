package com.sport.dao.TermsDao;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.TermsModel.TermsAcceptanceModel;

import java.util.Locale;

/** Optional cloud copy of terms acceptances (collection {@code terms_acceptances}, one document per role + email). */
public class TermsFirestoreDao {
    private static final String COLLECTION = "terms_acceptances";

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    private static String docId(String role, String email) {
        String r = role == null ? "ROLE" : role.trim().toUpperCase(Locale.ROOT);
        String e = email == null ? "unknown" : email.trim().toLowerCase(Locale.ROOT).replace('/', '_');
        return r + "_" + e;
    }

    public static void save(TermsAcceptanceModel record) {
        if (record == null) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(docId(record.getRole(), record.getEmail())).set(record).get();
        } catch (Exception e) {
            System.out.println("Firestore save terms acceptance failed: " + e.getMessage());
        }
    }

    public static TermsAcceptanceModel find(String role, String email) {
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return null;
            }
            DocumentSnapshot doc = db.collection(COLLECTION).document(docId(role, email)).get().get();
            return doc.exists() ? doc.toObject(TermsAcceptanceModel.class) : null;
        } catch (Exception e) {
            System.out.println("Firestore find terms acceptance failed: " + e.getMessage());
            return null;
        }
    }
}
