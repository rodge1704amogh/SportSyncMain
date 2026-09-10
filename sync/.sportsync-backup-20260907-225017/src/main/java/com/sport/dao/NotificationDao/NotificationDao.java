package com.sport.dao.NotificationDao;

import com.sport.model.NotificationModel.NotificationModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Notification feed.
 *
 * Audience rules:
 *  - "ALL_PLAYERS"  : every player console
 *  - "ALL_COACHES"  : every coach console
 *  - "ALL_PARTNERS" : every partner console
 *  - "ALL_ADMINS"   : the admin control room
 *  - "ALL_ROLES"    : every logged-in user (players, coaches, partners, admins)
 *  - an email string: that specific user only
 *
 * Read / dismissed state is tracked PER USER: a personal notification flips its
 * own flags, a broadcast keeps a list of the e-mails that read / dismissed it,
 * so one player marking "New slot" read never hides it from everybody else.
 *
 * Storage: when Firebase/Firestore is configured the feed is backed by the
 * "notifications" collection (so broadcasts persist and sync across consoles);
 * otherwise the in-memory list below is used as an offline/demo fallback.
 */
public class NotificationDao {

    public static final String ALL_PLAYERS = "ALL_PLAYERS";
    public static final String ALL_COACHES = "ALL_COACHES";
    public static final String ALL_PARTNERS = "ALL_PARTNERS";
    public static final String ALL_ADMINS = "ALL_ADMINS";
    public static final String ALL_ROLES = "ALL_ROLES";

    /** Offline/demo fallback + the seed set pushed to Firestore on first run. */
    private static final ArrayList<NotificationModel> localList = new ArrayList<>();

    /**
     * Per-user overlay applied to whatever the cloud returns, so a "mark read" /
     * "dismiss" is reflected immediately even before the background write lands.
     * key = notification id, value = e-mails (lower-case).
     */
    private static final Map<String, Set<String>> readOverlay = new HashMap<>();
    private static final Map<String, Set<String>> dismissOverlay = new HashMap<>();

    static {
        for (NotificationModel n : defaultSeed()) {
            localList.add(n);
        }
    }

    /** Default demo notifications (used both locally and to seed the cloud). No fabricated bookings. */
    public static ArrayList<NotificationModel> defaultSeed() {
        ArrayList<NotificationModel> seed = new ArrayList<>();
        long dayAgo = System.currentTimeMillis() - 24L * 60 * 60 * 1000;
        NotificationModel n2 = new NotificationModel("n2", "TOURNAMENTS ARE LIVE",
                "Players, coaches and partners can organize tournaments from their consoles. Open Tournaments to see live team slots.",
                "Yesterday", "#8957e5", ALL_ROLES, false, dayAgo);
        n2.setActionType("TOURNAMENT");
        n2.setActionRef("");
        seed.add(n2);
        NotificationModel n3 = new NotificationModel("n3", "NOTIFICATION CENTER",
                "Every booking, waitlist offer, new slot, tournament, support ticket and account update lands here "
                        + "with a one-tap action. Use the filters to focus on what matters.",
                "Yesterday", "#58a6ff", ALL_ROLES, false, dayAgo + 1000);
        seed.add(n3);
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
        if (n.getCreatedAt() <= 0) {
            n.setCreatedAt(System.currentTimeMillis());
        }
        if (n.getTimeLabel() == null || n.getTimeLabel().trim().isEmpty()) {
            n.setTimeLabel("Just now");
        }

        synchronized (localList) {
            // Same id published twice (e.g. a retry) replaces the earlier copy instead of duplicating it.
            if (n.getId() != null) {
                localList.removeIf(x -> x != null && n.getId().equals(x.getId()));
            }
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

    /** Everything visible to this user that they have not dismissed, newest first. */
    public static ArrayList<NotificationModel> getForRole(String role, String email) {
        ArrayList<NotificationModel> result = new ArrayList<>();
        for (NotificationModel n : allVisible(role, email)) {
            if (!n.isDismissedFor(email)) {
                result.add(n);
            }
        }
        return result;
    }

    /** Visible notifications INCLUDING dismissed ones (history / "show dismissed"). */
    public static ArrayList<NotificationModel> getHistoryForRole(String role, String email) {
        return allVisible(role, email);
    }

    public static NotificationModel getById(String id) {
        if (id == null) {
            return null;
        }
        for (NotificationModel n : source()) {
            if (n != null && id.equals(n.getId())) {
                applyOverlay(n);
                return n;
            }
        }
        return null;
    }

    public static int unreadCount(String role, String email) {
        int count = 0;
        for (NotificationModel n : getForRole(role, email)) {
            if (!n.isReadFor(email)) {
                count++;
            }
        }
        return count;
    }

    /** Marks ONE notification read for this user. Returns true if it was unread before. */
    public static boolean markRead(String id, String email) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String who = email == null ? "" : email.trim().toLowerCase();
        boolean changed = false;
        boolean personal = true;
        synchronized (localList) {
            for (NotificationModel n : localList) {
                if (n != null && id.equals(n.getId())) {
                    personal = n.isPersonal();
                    changed = n.markReadFor(who);
                }
            }
        }
        remember(readOverlay, id, who);
        if (cloud()) {
            final boolean p = personal;
            new Thread(() -> NotificationFirestoreDao.markReadFor(id, who, p), "notif-read").start();
        }
        return changed || cloud();
    }

    /** Hides ONE notification for this user (it also counts as read). */
    public static boolean dismiss(String id, String email) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String who = email == null ? "" : email.trim().toLowerCase();
        boolean changed = false;
        boolean personal = true;
        synchronized (localList) {
            for (NotificationModel n : localList) {
                if (n != null && id.equals(n.getId())) {
                    personal = n.isPersonal();
                    changed = n.dismissFor(who);
                }
            }
        }
        remember(readOverlay, id, who);
        remember(dismissOverlay, id, who);
        if (cloud()) {
            final boolean p = personal;
            new Thread(() -> NotificationFirestoreDao.dismissFor(id, who, p), "notif-dismiss").start();
        }
        return changed || cloud();
    }

    /** Hides every notification this user has already read (a "clear" for the feed). */
    public static int dismissAllRead(String role, String email) {
        int n = 0;
        for (NotificationModel m : getForRole(role, email)) {
            if (m.isReadFor(email) && dismiss(m.getId(), email)) {
                n++;
            }
        }
        return n;
    }

    public static void markAllRead(String role, String email) {
        for (NotificationModel n : getForRole(role, email)) {
            if (!n.isReadFor(email)) {
                markRead(n.getId(), email);
            }
        }
    }

    /* ------------------------------ internals ------------------------------ */

    private static ArrayList<NotificationModel> source() {
        ArrayList<NotificationModel> source;
        if (cloud()) {
            NotificationFirestoreDao.ensureSeeded();
            ArrayList<NotificationModel> cloudList = NotificationFirestoreDao.getAll();
            // Fall back to the local feed if the cloud came back empty on first run.
            source = cloudList.isEmpty() ? snapshotLocal() : cloudList;
        } else {
            source = snapshotLocal();
        }
        return source;
    }

    private static ArrayList<NotificationModel> allVisible(String role, String email) {
        ArrayList<NotificationModel> result = new ArrayList<>();
        String r = role == null ? "" : role.trim().toUpperCase();
        for (NotificationModel n : source()) {
            if (n != null && visibleTo(n, r, email)) {
                applyOverlay(n);
                result.add(n);
            }
        }
        // Newest first (cloud is already sorted; keep local order stable too).
        result.sort(Comparator.comparingLong(NotificationModel::getCreatedAt).reversed());
        return result;
    }

    private static void applyOverlay(NotificationModel n) {
        if (n.getId() == null) {
            return;
        }
        synchronized (readOverlay) {
            Set<String> r = readOverlay.get(n.getId());
            if (r != null) {
                for (String who : r) {
                    n.markReadFor(who);
                }
            }
            Set<String> d = dismissOverlay.get(n.getId());
            if (d != null) {
                for (String who : d) {
                    n.dismissFor(who);
                }
            }
        }
    }

    private static void remember(Map<String, Set<String>> overlay, String id, String who) {
        synchronized (readOverlay) {
            overlay.computeIfAbsent(id, k -> new HashSet<>()).add(who);
        }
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
        if (ALL_ADMINS.equalsIgnoreCase(aud) && "ADMIN".equals(role)) {
            return true;
        }
        // Personalised notification (audience is an email).
        return email != null && aud.equalsIgnoreCase(email.trim());
    }
}
