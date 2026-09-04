package com.sport.dao.NotificationDao;

import com.sport.model.NotificationModel.NotificationModel;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Notification feed.
 *
 * Audience rules:
 *  - "ALL_PLAYERS"  : every player console
 *  - "ALL_COACHES"  : every coach console
 *  - "ALL_PARTNERS" : every partner console
 *  - "ALL_ROLES"    : every logged-in user (players, coaches, partners)
 *  - an email string: that specific user only
 *
 * Storage: when Firebase/Firestore is configured the feed is backed by the
 * "notifications" collection (so broadcasts persist and sync across consoles);
 * otherwise the in-memory list below is used as an offline/demo fallback.
 */
public class NotificationDao {

    public static final String ALL_PLAYERS = "ALL_PLAYERS";
    public static final String ALL_COACHES = "ALL_COACHES";
    public static final String ALL_PARTNERS = "ALL_PARTNERS";
    public static final String ALL_ROLES = "ALL_ROLES";

    /** Offline/demo fallback + the seed set pushed to Firestore on first run. */
    private static final ArrayList<NotificationModel> localList = new ArrayList<>();

    static {
        for (NotificationModel n : defaultSeed()) {
            localList.add(n);
        }
    }

    /** Default demo notifications (used both locally and to seed the cloud). */
    public static ArrayList<NotificationModel> defaultSeed() {
        ArrayList<NotificationModel> seed = new ArrayList<>();
        seed.add(new NotificationModel("n1", "BOOKING CONFIRMED",
                "Turf Arena Baner is confirmed for Sat, 29 Aug 2026 at 7:00 PM.",
                "2 minutes ago", "#3fb950", ALL_PLAYERS, false));
        seed.add(new NotificationModel("n2", "TOURNAMENT ALERT",
                "Pune Turf Cup registrations close soon. 4 team slots left.",
                "Yesterday", "#8957e5", ALL_ROLES, false));
        return seed;
    }

    private static boolean cloud() {
        return NotificationFirestoreDao.isAvailable();
    }

    /** Add a new notification to the top of the feed (local + Firestore). */
    public static void add(NotificationModel n) {
        if (n == null) {
            return;
        }

        synchronized (localList) {
            localList.add(0, n);
        }

        if (cloud()) {
            // Fire-and-forget cloud write so publishing never blocks the UI.
            new Thread(() -> NotificationFirestoreDao.add(n), "notif-write").start();
        }
    }

    /* ----------------------------- Player feed ----------------------------- */

    public static ArrayList<NotificationModel> getForPlayer(String email) {
        return getForRole("PLAYER", email);
    }

    public static int unreadCount(String email) {
        return unreadCount("PLAYER", email);
    }

    public static void markAllRead(String email) {
        markAllRead("PLAYER", email);
    }

    /* --------------------------- Role-aware feed --------------------------- */

    public static ArrayList<NotificationModel> getForRole(String role, String email) {
        ArrayList<NotificationModel> source;

        if (cloud()) {
            NotificationFirestoreDao.ensureSeeded();
            ArrayList<NotificationModel> cloudList = NotificationFirestoreDao.getAll();
            // Fall back to the local feed if the cloud came back empty on first run.
            source = cloudList.isEmpty() ? snapshotLocal() : cloudList;
        } else {
            source = snapshotLocal();
        }

        ArrayList<NotificationModel> result = new ArrayList<>();
        String r = role == null ? "" : role.trim().toUpperCase();
        for (NotificationModel n : source) {
            if (visibleTo(n, r, email)) {
                result.add(n);
            }
        }
        // Newest first (cloud is already sorted; keep local order stable too).
        result.sort(Comparator.comparingLong(NotificationModel::getCreatedAt).reversed());
        return result;
    }

    public static int unreadCount(String role, String email) {
        int count = 0;
        for (NotificationModel n : getForRole(role, email)) {
            if (!n.isRead()) {
                count++;
            }
        }
        return count;
    }

    public static void markAllRead(String role, String email) {
        String r = role == null ? "" : role.trim().toUpperCase();

        synchronized (localList) {
            for (NotificationModel n : localList) {
                if (visibleTo(n, r, email)) {
                    n.setRead(true);
                }
            }
        }

        if (cloud()) {
            ArrayList<NotificationModel> targets = new ArrayList<>();
            for (NotificationModel n : NotificationFirestoreDao.getAll()) {
                if (visibleTo(n, r, email) && !n.isRead()) {
                    targets.add(n);
                }
            }
            new Thread(() -> {
                for (NotificationModel n : targets) {
                    NotificationFirestoreDao.markRead(n.getId());
                }
            }, "notif-read").start();
        }
    }

    /**
     * Mark a SINGLE notification as read (persisted to cloud + local), unlike
     * markAllRead. Only marks it if it belongs to this role/email. Returns true
     * when a notification was actually marked.
     */
    public static boolean markRead(String id, String role, String email) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String r = role == null ? "" : role.trim().toUpperCase();
        String target = id.trim();
        boolean marked = false;

        synchronized (localList) {
            for (NotificationModel n : localList) {
                if (n.getId() != null && n.getId().trim().equalsIgnoreCase(target)
                        && !n.isRead() && visibleTo(n, r, email)) {
                    n.setRead(true);
                    marked = true;
                }
            }
        }

        if (cloud()) {
            final String fid = target;
            new Thread(() -> {
                for (NotificationModel n : NotificationFirestoreDao.getAll()) {
                    if (n.getId() != null && n.getId().trim().equalsIgnoreCase(fid)) {
                        NotificationFirestoreDao.markRead(fid);
                        break;
                    }
                }
            }, "notif-read-one").start();
        }
        return marked;
    }

    private static ArrayList<NotificationModel> snapshotLocal() {
        synchronized (localList) {
            return new ArrayList<>(localList);
        }
    }

    /** True if the notification should be shown to a user of {@code role} / {@code email}. */
    private static boolean visibleTo(NotificationModel n, String role, String email) {
        String aud = n.getAudience() == null ? ALL_PLAYERS : n.getAudience().trim();

        if (ALL_ROLES.equalsIgnoreCase(aud)) {
            return true;
        }
        if (ALL_PLAYERS.equalsIgnoreCase(aud) && "PLAYER".equals(role)) {
            return true;
        }
        if (ALL_COACHES.equalsIgnoreCase(aud) && "COACH".equals(role)) {
            return true;
        }
        if (ALL_PARTNERS.equalsIgnoreCase(aud) && "PARTNER".equals(role)) {
            return true;
        }
        // Personalised notification (audience is an email).
        return email != null && aud.equalsIgnoreCase(email.trim());
    }
}
