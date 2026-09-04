package com.sport.controller.BusinessController;

import com.sport.dao.BusinessDao.BusinessDao;
import com.sport.dao.BusinessDao.BusinessFirestoreDao;
import com.sport.model.BusinessModel.BusinessModel;

import java.util.ArrayList;

public class BusinessController {
    public static ArrayList<BusinessModel> getAllBusinesses() {
        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.ensureSeeded();
            ArrayList<BusinessModel> fromCloud = BusinessFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        return BusinessDao.getAll();
    }

    public static BusinessModel getBusinessById(int id) {
        // Cloud first: newly approved venues (e.g. Legacy Arena) only exist in Firestore.
        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.ensureSeeded();
            for (BusinessModel b : BusinessFirestoreDao.getAll()) {
                if (b != null && b.getId() == id) {
                    return b;
                }
            }
        }
        return BusinessDao.getById(id);
    }

    public static void addBusiness(BusinessModel business) {
        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.add(business);
        }

        BusinessDao.add(business);
    }

    /** Persists changes to an existing partner account (local + Firestore) keyed by email. */
    public static void updateBusiness(BusinessModel business) {
        if (business == null || business.getEmail() == null) {
            return;
        }
        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.add(business);
        }
        BusinessDao.update(business);
    }

    public static BusinessModel getBusinessByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String cleanEmail = email.trim().toLowerCase();

        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.ensureSeeded();
            BusinessModel fromCloud = BusinessFirestoreDao.getByEmail(cleanEmail);
            if (fromCloud != null) {
                return fromCloud;
            }
        }

        for (BusinessModel b : BusinessDao.getAll()) {
            if (b.getEmail() != null && b.getEmail().equalsIgnoreCase(cleanEmail)) {
                return b;
            }
        }
        return null;
    }

    /**
     * Sets a new password for the partner/business with the given email (forgot-password flow).
     * Persists to Firestore (if available) and updates the in-memory list.
     * @return true if the account was found and updated.
     */
    public static boolean resetPassword(String email, String newPassword) {
        if (email == null || email.trim().isEmpty()
                || newPassword == null || newPassword.trim().length() < 4) {
            return false;
        }
        BusinessModel business = getBusinessByEmail(email);
        if (business == null) {
            return false;
        }
        business.setPassword(newPassword);
        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.add(business);
        }
        for (BusinessModel b : BusinessDao.getAll()) {
            if (b.getEmail() != null && b.getEmail().equalsIgnoreCase(email.trim())) {
                b.setPassword(newPassword);
            }
        }
        return true;
    }

    public static boolean login(String email, String password) {
        return authenticate(email, password) != null;
    }

    public static BusinessModel authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        String cleanEmail = email.trim().toLowerCase();
        String cleanPassword = password.trim();

        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.ensureSeeded();
            BusinessModel business = BusinessFirestoreDao.getByEmail(cleanEmail);

            if (business != null && business.getPassword() != null && business.getPassword().equals(cleanPassword)) {
                return business;
            }
        }

        return BusinessDao.login(cleanEmail, cleanPassword);
    }
}