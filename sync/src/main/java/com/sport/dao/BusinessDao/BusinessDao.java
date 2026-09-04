package com.sport.dao.BusinessDao;

import com.sport.model.BusinessModel.BusinessModel;
import java.util.ArrayList;

public class BusinessDao {
    private static final ArrayList<BusinessModel> businessList = new ArrayList<>();
    static {
        businessList.add(new BusinessModel(1, "Turf Arena Baner", "Rajesh Patil", "rajesh@turfarena.com", "9876543210", 2, "password123"));
        businessList.add(new BusinessModel(2, "Smash Point Kothrud", "Priya Sharma", "priya@smashpoint.com", "9876543211", 1, "password123"));
        businessList.add(new BusinessModel(3, "Greenfield Cricket Hub", "Vikram Singh", "vikram@greenfield.com", "9876543212", 3, "password123"));
    }
    public static ArrayList<BusinessModel> getAll() { return businessList; }
    public static BusinessModel getById(int id) {
        for (BusinessModel b : businessList) if (b.getId() == id) return b;
        return null;
    }
    public static void add(BusinessModel business) { businessList.add(0, business); }

    /** Replaces the business with the same email (used when an admin approves profile changes). */
    public static void update(BusinessModel business) {
        if (business == null || business.getEmail() == null) {
            return;
        }
        for (int i = 0; i < businessList.size(); i++) {
            if (businessList.get(i).getEmail() != null
                    && businessList.get(i).getEmail().equalsIgnoreCase(business.getEmail().trim())) {
                businessList.set(i, business);
                return;
            }
        }
        businessList.add(0, business);
    }

    public static BusinessModel login(String email, String password) {
        for (BusinessModel b : businessList) {
            if (b.getEmail().equalsIgnoreCase(email) && b.getPassword().equals(password)) return b;
        }
        return null;
    }
}