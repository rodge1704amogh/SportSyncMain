package com.sport.dao.AdminDao;

import java.util.ArrayList;

import com.sport.model.AdminModel.AdminModel;

public class AdminDao {
    private static final ArrayList<AdminModel> adminList = new ArrayList<>();
    static {
        // Canonical demo admin - identical to the account seeded into the
        // Firestore "admins" collection (doc ID = email). Keep these in sync so
        // the login screen, the local DAO and the cloud collection all agree.
        adminList.add(new AdminModel(1, "admin@sportsync.com", "password123",
                "SportSync Admin", "admin@sportsync.com"));
    }
    public static ArrayList<AdminModel> getAll() { return adminList; }
    public static AdminModel getById(int id) {
        for (AdminModel a : adminList) if (a.getId() == id) return a;
        return null;
    }
    public static void add(AdminModel admin) { adminList.add(admin); }
    public static AdminModel login(String username, String password) {
        for (AdminModel a : adminList) {
            if (a.getUsername().equalsIgnoreCase(username) && a.getPassword().equals(password)) return a;
        }
        return null;
    }
}