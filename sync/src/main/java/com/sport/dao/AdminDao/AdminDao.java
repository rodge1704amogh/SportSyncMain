package com.sport.dao.AdminDao;

import java.util.ArrayList;

import com.sport.model.AdminModel.AdminModel;

/*public class AdminDao {
private static ArrayList<AdminModel> admins = new ArrayList<>();
static {
AdminDao.add(new AdminModel(1, "admin1", "password123")); 
AdminDao.add(new AdminModel(2, "superadmin", "adminpass"));
}
public static ArrayList<AdminModel> getAllAdmins() { return admins;
}
private static void add(AdminModel adminModel) {
    
    throw new UnsupportedOperationException("Unimplemented method 'add'");
}
public static AdminModel getAdminById(int id) { for (AdminModel admin : admins) {
if (admin.getId() == id) 
    return admin; }
    return null; 
}

public static void addAdmin(AdminModel admin) { admins.add(admin);
}
public static boolean validateAdmin(String username, String password) { for (AdminModel admin : admins) {
    if (admin.getUsername().equals(username) && admin.getPassword().equals(password)) {
    return true; }
    }
    return false; }
    }*/

  

/*public class AdminDao {
    private static ArrayList<AdminModel> admins = new ArrayList<>();

    static {
        admins.add(new AdminModel(1, "admin1", "password123"));
        admins.add(new AdminModel(2, "superadmin", "adminpass"));
    }

    public static ArrayList<AdminModel> getAll() {
        return admins;
    }

    public static AdminModel getById(int id) {
        for (AdminModel admin : admins) {
            if (admin.getId() == id) {
                return admin;
            }
        }
        return null;
    }

    public static void add(AdminModel admin) {
        admins.add(admin);
    }
}*/

public class AdminDao {
    private static final ArrayList<AdminModel> adminList = new ArrayList<>();
    static {
        adminList.add(new AdminModel(1, "admin1", "password123"));
        adminList.add(new AdminModel(2, "superadmin", "adminpass"));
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