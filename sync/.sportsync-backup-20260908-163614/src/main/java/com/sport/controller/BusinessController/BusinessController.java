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
        return BusinessDao.getById(id);
    }

    public static void addBusiness(BusinessModel business) {
        if (BusinessFirestoreDao.isAvailable()) {
            BusinessFirestoreDao.add(business);
        }

        BusinessDao.add(business);
    }

    /**
     * Applies admin-approved onboarding edits to the live business account
     * (matched by email) in every store it lives in. Blank / null values keep
     * the current one. Same in-place pattern as CoachController.
     * @return true if at least one record was updated.
     */
    public static boolean applyApprovedEdits(String email, String businessName, String phone,
                                             String locationUrl, java.util.List<String> photos) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        boolean updated = false;
        for (BusinessModel b : getAllBusinesses()) {
            if (b.getEmail() != null && b.getEmail().equalsIgnoreCase(email.trim())) {
                applyTo(b, businessName, phone, locationUrl, photos);
                if (BusinessFirestoreDao.isAvailable()) {
                    BusinessFirestoreDao.add(b);
                }
                updated = true;
            }
        }
        for (BusinessModel b : BusinessDao.getAll()) {
            if (b.getEmail() != null && b.getEmail().equalsIgnoreCase(email.trim())) {
                applyTo(b, businessName, phone, locationUrl, photos);
                updated = true;
            }
        }
        return updated;
    }

    private static void applyTo(BusinessModel b, String businessName, String phone,
                                String locationUrl, java.util.List<String> photos) {
        if (businessName != null && !businessName.trim().isEmpty()) {
            b.setBusinessName(businessName.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            b.setPhone(phone.trim());
        }
        if (locationUrl != null && !locationUrl.trim().isEmpty()) {
            b.setLocationUrl(locationUrl.trim());
        }
        if (photos != null && !photos.isEmpty()) {
            b.setPhotos(new java.util.ArrayList<>(photos));
            b.setImageData(photos.get(0));
        }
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
