package com.sport.controller.AdminController;


import com.sport.dao.AdminDao.AdminDao; 
import com.sport.model.AdminModel.AdminModel; 
/*import java.util.ArrayList;

public class AdminController {

    public static ArrayList<AdminModel> getAllAdmins() {

        return AdminDao.getAllAdmins(); 
    }
public static AdminModel getAdminById(int id) { return AdminDao.getAdminById(id);
}
public static boolean login(String username, String password) { return AdminDao.validateAdmin(username, password);
}
public static void addAdmin(AdminModel admin) { AdminDao.addAdmin(admin);
} 

}
*/

/*import com.sport.dao.BookingDAO;
import com.sport.dao.UserDAO;
import com.sport.dao.VenueDAO;

public class AdminController {

    private final UserDAO userDAO = new UserDAO();
    private final VenueDAO venueDAO = new VenueDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    public String getPlatformSummary() {
        return "Users: " + userDAO.findAll().size()
                + " | Venues: " + venueDAO.findAll().size()
                + " | Bookings: " + bookingDAO.findAll().size();
    }
}*/



import java.util.ArrayList;

public class AdminController {
    public static ArrayList<AdminModel> getAllAdmins() { return AdminDao.getAll(); }
    public static AdminModel getAdminById(int id) { return AdminDao.getById(id); }
    public static void addAdmin(AdminModel admin) { AdminDao.add(admin); }
    public static boolean login(String username, String password) { return AdminDao.login(username, password) != null; }
}