package com.sport.dao.TournamentDao;

import com.sport.model.TournamentModel.TournamentRegistrationModel;
import java.util.ArrayList;

/**
 * In-session registration store. Starts empty; populated only by real
 * tournament sign-ups. Cloud (Firestore) is preferred when connected.
 */
public class TournamentRegistrationDao {
    private static final ArrayList<TournamentRegistrationModel> list = new ArrayList<>();

    public static ArrayList<TournamentRegistrationModel> getAll() {
        if (TournamentRegistrationFirestoreDao.isAvailable()) {
            ArrayList<TournamentRegistrationModel> cloud = TournamentRegistrationFirestoreDao.getAll();
            if (!cloud.isEmpty()) {
                return cloud;
            }
        }
        return new ArrayList<>(list);
    }

    public static void add(TournamentRegistrationModel registration) {
        if (registration == null) {
            return;
        }
        if (TournamentRegistrationFirestoreDao.isAvailable()) {
            TournamentRegistrationFirestoreDao.add(registration);
        }
        if (getLocalById(registration.getRegistrationId()) == null) {
            list.add(0, registration);
        }
    }

    /** Overwrites the stored registration with the same id (local list and, when connected, Firestore). */
    public static void update(TournamentRegistrationModel registration) {
        if (registration == null || registration.getRegistrationId() == null) {
            return;
        }
        if (TournamentRegistrationFirestoreDao.isAvailable()) {
            TournamentRegistrationFirestoreDao.add(registration); // set() on the same doc id = overwrite
        }
        for (int i = 0; i < list.size(); i++) {
            if (registration.getRegistrationId().equalsIgnoreCase(list.get(i).getRegistrationId())) {
                list.set(i, registration);
                return;
            }
        }
        list.add(0, registration);
    }

    public static TournamentRegistrationModel getLocalById(String registrationId) {
        for (TournamentRegistrationModel r : list) {
            if (r.getRegistrationId() != null && r.getRegistrationId().equalsIgnoreCase(registrationId)) {
                return r;
            }
        }
        return null;
    }
}
