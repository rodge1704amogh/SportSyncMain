package com.sport.dao.WaitlistDao;

import com.sport.model.WaitlistModel.WaitlistModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe store for waitlist entries. When Firestore is connected this DAO
 * reads/writes the {@code waitlists} collection and keeps the in-memory list as
 * a fallback for offline/demo sessions; otherwise it is purely in-memory. The
 * controller only depends on this store, so queues survive app restarts when
 * the cloud is available.
 */
public class WaitlistDao {

    private static final CopyOnWriteArrayList<WaitlistModel> QUEUE = new CopyOnWriteArrayList<>();

    private static long counter = 0;

    public static String nextId() {
        counter++;
        return "wl_" + System.currentTimeMillis() + "_" + counter;
    }

    public static void add(WaitlistModel entry) {
        if (entry == null) {
            return;
        }
        if (WaitlistFirestoreDao.isAvailable()) {
            WaitlistFirestoreDao.add(entry);
        }
        if (getLocalById(entry.getId()) == null) {
            QUEUE.add(entry);
        }
    }

    public static void update(WaitlistModel entry) {
        if (entry == null || entry.getId() == null) {
            return;
        }
        if (WaitlistFirestoreDao.isAvailable()) {
            WaitlistFirestoreDao.update(entry);
        }
        // CopyOnWriteArrayList updates by identity replacement.
        for (int i = 0; i < QUEUE.size(); i++) {
            if (QUEUE.get(i).getId() != null && QUEUE.get(i).getId().equals(entry.getId())) {
                QUEUE.set(i, entry);
                return;
            }
        }
        QUEUE.add(entry);
    }

    public static ArrayList<WaitlistModel> getAll() {
        ArrayList<WaitlistModel> merged = new ArrayList<>();
        if (WaitlistFirestoreDao.isAvailable()) {
            ArrayList<WaitlistModel> cloud = WaitlistFirestoreDao.getAll();
            if (cloud != null) {
                merged.addAll(cloud);
            }
        }
        for (WaitlistModel e : QUEUE) {
            boolean seen = false;
            for (WaitlistModel m : merged) {
                if (e.getId() != null && e.getId().equals(m.getId())) {
                    seen = true;
                    break;
                }
            }
            if (!seen) {
                merged.add(e);
            }
        }
        return merged;
    }

    public static WaitlistModel getById(String id) {
        if (id == null) {
            return null;
        }
        if (WaitlistFirestoreDao.isAvailable()) {
            WaitlistModel cloud = WaitlistFirestoreDao.getById(id);
            if (cloud != null) {
                return cloud;
            }
        }
        return getLocalById(id);
    }

    private static WaitlistModel getLocalById(String id) {
        for (WaitlistModel e : QUEUE) {
            if (e.getId() != null && e.getId().equals(id)) {
                return e;
            }
        }
        return null;
    }

    /** Active entries (WAITING/OFFERED) for an exact slot, ordered by position. */
    public static ArrayList<WaitlistModel> getActiveForSlot(String slotKey) {
        ArrayList<WaitlistModel> out = new ArrayList<>();
        for (WaitlistModel e : getAll()) {
            if (e != null && slotKey != null && slotKey.equals(e.getSlotKey()) && e.isActive()) {
                out.add(e);
            }
        }
        out.sort((a, b) -> Integer.compare(a.getPosition(), b.getPosition()));
        return out;
    }

    /** Active entries for a user (any slot), newest first. */
    public static ArrayList<WaitlistModel> getActiveForUser(String email) {
        ArrayList<WaitlistModel> out = new ArrayList<>();
        if (email == null) {
            return out;
        }
        for (WaitlistModel e : getAll()) {
            if (e != null && e.isActive() && email.equalsIgnoreCase(e.getUserEmail())) {
                out.add(e);
            }
        }
        out.sort((a, b) -> Long.compare(b.getJoinedAt(), a.getJoinedAt()));
        return out;
    }

    /** Count of players waiting on a slot (state A: "N players waiting"). */
    public static int activeCountForSlot(String slotKey) {
        return getActiveForSlot(slotKey).size();
    }

    /** Already in this slot's queue (WAITING or OFFERED)? */
    public static boolean isUserQueued(String slotKey, String email) {
        if (slotKey == null || email == null) {
            return false;
        }
        for (WaitlistModel e : getAll()) {
            if (e.isActive() && slotKey.equals(e.getSlotKey())
                    && email.equalsIgnoreCase(e.getUserEmail())) {
                return true;
            }
        }
        return false;
    }

    public static void remove(WaitlistModel entry) {
        if (entry == null || entry.getId() == null) {
            return;
        }
        if (WaitlistFirestoreDao.isAvailable()) {
            WaitlistFirestoreDao.remove(entry.getId());
        }
        QUEUE.removeIf(e -> e.getId() != null && e.getId().equals(entry.getId()));
    }

    public static List<WaitlistModel> all() {
        return getAll();
    }
}
