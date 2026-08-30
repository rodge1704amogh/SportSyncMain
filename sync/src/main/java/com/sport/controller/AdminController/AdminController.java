package com.sport.controller.AdminController;

import com.sport.dao.AdminDao.AdminDao;
import com.sport.dao.AdminDao.AdminFirestoreDao;
import com.sport.model.AdminModel.AdminModel;

import java.util.ArrayList;

public class AdminController {
    public static ArrayList<AdminModel> getAllAdmins() {
        return AdminDao.getAll();
    }

    public static AdminModel getAdminById(int id) {
        return AdminDao.getById(id);
    }

    public static void addAdmin(AdminModel admin) {
        if (AdminFirestoreDao.isAvailable()) {
            AdminFirestoreDao.add(admin);
        }

        AdminDao.add(admin);
    }

    public static boolean login(String username, String password) {
        return authenticate(username, password) != null;
    }

    public static AdminModel authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        String cleanUser = username.trim();
        String cleanPass = password.trim();

        if (AdminFirestoreDao.isAvailable()) {
            AdminFirestoreDao.ensureSeeded();

            AdminModel admin = cleanUser.contains("@")
                    ? AdminFirestoreDao.getByEmail(cleanUser.toLowerCase())
                    : AdminFirestoreDao.getByUsername(cleanUser);

            if (admin != null && admin.getPassword() != null && admin.getPassword().equals(cleanPass)) {
                return admin;
            }
        }

        return AdminDao.login(cleanUser, cleanPass);
    }
}
