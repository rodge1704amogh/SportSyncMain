package com.sport.dao.SlotDao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.SlotModel.SlotModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Firestore-backed store for published slots (collection {@code slots}, one
 * document per slot id). Mirrors the other *FirestoreDao classes: {@link SlotDao}
 * prefers this store when Firebase is connected and falls back to its in-memory
 * list otherwise - so a slot a partner/coach publishes survives a restart and is
 * visible to players running the app on another machine.
 *
 * Reads are cached for a few seconds because the slot list sits on hot paths
 * (live refresh fingerprint, booking chips, listing profiles).
 */
public class SlotFirestoreDao {

    private static final String COLLECTION = "slots";
    private static final long CACHE_MS = 3000L;

    private static final Object LOCK = new Object();
    private static ArrayList<SlotModel> cache = null;
    private static long cachedAt = 0L;

    public static boolean isAvailable() {
        return FirebaseService.isAvailable();
    }

    public static ArrayList<SlotModel> getAll() {
        synchronized (LOCK) {
            if (cache != null && System.currentTimeMillis() - cachedAt < CACHE_MS) {
                return new ArrayList<>(cache);
            }
        }
        ArrayList<SlotModel> out = new ArrayList<>();
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return out;
            }
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            java.util.List<java.util.AbstractMap.SimpleEntry<Long, SlotModel>> rows = new java.util.ArrayList<>();
            for (QueryDocumentSnapshot document : documents) {
                long created = 0L;
                try {
                    com.google.cloud.Timestamp ts = document.getCreateTime();
                    if (ts != null) {
                        created = ts.getSeconds() * 1000L + ts.getNanos() / 1_000_000L;
                    }
                } catch (Exception ignore) {
                }
                SlotModel slot = document.toObject(SlotModel.class);
                if (slot != null && (slot.getSlotId() == null || slot.getSlotId().trim().isEmpty())) {
                    slot.setSlotId(document.getId());
                }
                rows.add(new java.util.AbstractMap.SimpleEntry<>(created, slot));
            }
            rows.sort((a, b) -> Long.compare(b.getKey(), a.getKey())); // newest first
            for (java.util.AbstractMap.SimpleEntry<Long, SlotModel> row : rows) {
                if (row.getValue() != null) {
                    out.add(row.getValue());
                }
            }
            synchronized (LOCK) {
                cache = new ArrayList<>(out);
                cachedAt = System.currentTimeMillis();
            }
        } catch (Exception e) {
            System.out.println("Firestore getAll slots failed: " + e.getMessage());
        }
        return out;
    }

    public static void add(SlotModel slot) {
        if (slot == null || slot.getSlotId() == null || slot.getSlotId().trim().isEmpty()) {
            return;
        }
        try {
            Firestore db = FirebaseService.getFirestore();
            if (db == null) {
                return;
            }
            db.collection(COLLECTION).document(slot.getSlotId()).set(slot).get();
        } catch (Exception e) {
            System.out.println("Firestore add slot failed: " + e.getMessage());
        } finally {
            invalidate();
        }
    }

    public static void update(SlotModel slot) {
        add(slot);
    }

    /** Drops the read cache so the next {@link #getAll()} hits Firestore. */
    public static void invalidate() {
        synchronized (LOCK) {
            cache = null;
            cachedAt = 0L;
        }
    }
}
