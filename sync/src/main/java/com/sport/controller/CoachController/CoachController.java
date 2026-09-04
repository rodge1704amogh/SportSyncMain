package com.sport.controller.CoachController;

import com.sport.dao.CoachDao.CoachDao;
import com.sport.dao.CoachDao.CoachFirestoreDao;
import com.sport.model.CoachModel.CoachModel;

import java.util.ArrayList;

public class CoachController {
    public static ArrayList<CoachModel> getAllCoaches() {
        ArrayList<CoachModel> result = new ArrayList<>();

        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.ensureSeeded();

            // Merge cloud coaches with any locally-registered ones (e.g. a coach
            // created a moment ago from an approved KYC) so newly approved coaches
            // are visible to players in Find-a-Coach immediately.
            for (CoachModel c : CoachFirestoreDao.getAll()) {
                if (!containsCoach(result, c)) {
                    result.add(c);
                }
            }
        }

        for (CoachModel c : CoachDao.getAll()) {
            if (!containsCoach(result, c)) {
                result.add(c);
            }
        }

        return result;
    }

    private static boolean containsCoach(ArrayList<CoachModel> list, CoachModel coach) {
        if (coach == null) {
            return false;
        }
        for (CoachModel c : list) {
            if (c.getEmail() != null && coach.getEmail() != null
                    && c.getEmail().equalsIgnoreCase(coach.getEmail().trim())) {
                return true;
            }
        }
        return false;
    }

    public static CoachModel getCoachById(int id) {
        return CoachDao.getById(id);
    }

    /** Looks up a coach by login email (cloud first, then local), or null. */
    public static CoachModel getCoachByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String clean = email.trim().toLowerCase();
        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.ensureSeeded();
            CoachModel cloud = CoachFirestoreDao.getByEmail(clean);
            if (cloud != null) {
                return cloud;
            }
        }
        for (CoachModel c : CoachDao.getAll()) {
            if (c.getEmail() != null && c.getEmail().equalsIgnoreCase(clean)) {
                return c;
            }
        }
        return null;
    }

    public static void addCoach(CoachModel coach) {
        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.add(coach);
        }

        CoachDao.add(coach);
    }

    /** Persists changes to an existing coach (local + Firestore) keyed by email. */
    public static void updateCoach(CoachModel coach) {
        if (coach == null || coach.getEmail() == null) {
            return;
        }
        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.add(coach);
        }
        CoachDao.update(coach);
    }

    /**
     * Sets a new password for the coach with the given email (forgot-password flow).
     * Persists to Firestore (if available) and updates the in-memory list.
     * @return true if the account was found and updated.
     */
    public static boolean resetPassword(String email, String newPassword) {
        if (email == null || email.trim().isEmpty()
                || newPassword == null || newPassword.trim().length() < 4) {
            return false;
        }
        CoachModel coach = getCoachByEmail(email);
        if (coach == null) {
            return false;
        }
        coach.setPassword(newPassword);
        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.add(coach);
        }
        for (CoachModel c : CoachDao.getAll()) {
            if (c.getEmail() != null && c.getEmail().equalsIgnoreCase(email.trim())) {
                c.setPassword(newPassword);
            }
        }
        return true;
    }

    public static boolean login(String email, String password) {
        return authenticate(email, password) != null;
    }

    public static CoachModel authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        String cleanEmail = email.trim().toLowerCase();
        String cleanPassword = password.trim();

        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.ensureSeeded();
            CoachModel coach = CoachFirestoreDao.getByEmail(cleanEmail);

            if (coach != null && coach.getPassword() != null && coach.getPassword().equals(cleanPassword)) {
                return coach;
            }
        }

        CoachModel local = CoachDao.login(cleanEmail, cleanPassword);
        if (local != null) {
            local.setAvatarData(cloudCoachAvatar(cleanEmail));
        }
        return local;
    }

    /**
     * Sets (or clears, when avatarData is null) a coach's circular profile
     * picture and persists it to local storage and Firestore. Returns true if
     * the coach account was found and updated.
     */
    public static boolean updateAvatar(String email, String avatarData) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String clean = email.trim().toLowerCase();

        boolean updated = false;
        CoachModel cloud = CoachFirestoreDao.isAvailable() ? CoachFirestoreDao.getByEmail(clean) : null;
        if (cloud != null) {
            cloud.setAvatarData(avatarData);
            CoachFirestoreDao.add(cloud); // set() overwrites cloud
            updated = true;
        }
        for (CoachModel c : CoachDao.getAll()) {
            if (c.getEmail() != null && c.getEmail().equalsIgnoreCase(clean)) {
                c.setAvatarData(avatarData);
                CoachFirestoreDao.add(c);
                updated = true;
            }
        }
        return updated;
    }

    /** Avatar for a coach by id (scans the merged cloud+local list), or null. */
    public static String avatarForCoachId(int coachId) {
        for (CoachModel c : getAllCoaches()) {
            if (c.getId() == coachId && c.getAvatarData() != null && !c.getAvatarData().isEmpty()) {
                return c.getAvatarData();
            }
        }
        // Merged list may not expose the field; fall back to email lookup.
        CoachModel byId = getCoachById(coachId);
        if (byId != null) {
            String a = avatarForEmail(byId.getEmail());
            if (a != null) {
                return a;
            }
        }
        return null;
    }

    /** Avatar for a coach by email (cloud first), or null if none set. */
    public static String avatarForEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String clean = email.trim().toLowerCase();
        if (CoachFirestoreDao.isAvailable()) {
            String a = cloudCoachAvatar(clean);
            if (a != null) {
                return a;
            }
        }
        for (CoachModel c : CoachDao.getAll()) {
            if (c.getEmail() != null && c.getEmail().equalsIgnoreCase(clean) && c.getAvatarData() != null) {
                return c.getAvatarData();
            }
        }
        return null;
    }

    private static String cloudCoachAvatar(String email) {
        try {
            CoachModel c = CoachFirestoreDao.getByEmail(email);
            return c == null ? null : c.getAvatarData();
        } catch (Exception e) {
            return null;
        }
    }
}