package com.sport.dao.BusinessDao;

/*import com.sport.model.BusinessModel.BusinessModel;
import java.util.ArrayList;

public class BusinessDao {
    private static ArrayList<BusinessModel> businesses = new ArrayList<>();

    static {
        businesses.add(new BusinessModel(1, "Turf Arena", "Rajesh Patil", "rajesh@turfarena.com", "9876543210", 2));
        businesses.add(new BusinessModel(2, "Smash Point", "Priya Sharma", "priya@smashpoint.com", "9876543211", 1));
        businesses.add(new BusinessModel(3, "Greenfield Cricket", "Vikram Singh", "vikram@greenfield.com", "9876543212", 3));
    }

    public static ArrayList<BusinessModel> getAllBusinesses() {
        return businesses;
    }

    public static BusinessModel getBusinessById(int id) {
        for (BusinessModel b : businesses) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    public static void addBusiness(BusinessModel business) {
        businesses.add(business);
    }

    public static void updateBusiness(BusinessModel updated) {
        for (int i = 0; i < businesses.size(); i++) {
            if (businesses.get(i).getId() == updated.getId()) {
                businesses.set(i, updated);
                return;
            }
        }
    }
}
    */



import com.sport.model.BusinessModel.BusinessModel;
import java.util.ArrayList;

/*public class BusinessDao {
    private static ArrayList<BusinessModel> businesses = new ArrayList<>();

    static {
        businesses.add(new BusinessModel(1, "Turf Arena", "Rajesh Patil", "rajesh@turfarena.com", "9876543210", 2));
        businesses.add(new BusinessModel(2, "Smash Point", "Priya Sharma", "priya@smashpoint.com", "9876543211", 1));
        businesses.add(new BusinessModel(3, "Greenfield Cricket", "Vikram Singh", "vikram@greenfield.com", "9876543212", 3));
    }

    public static ArrayList<BusinessModel> getAll() {
        return businesses;
    }

    public static BusinessModel getById(int id) {
        for (BusinessModel business : businesses) {
            if (business.getId() == id) {
                return business;
            }
        }
        return null;
    }

    public static void add(BusinessModel business) {
        businesses.add(business);
    }
}*/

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
    public static void add(BusinessModel business) { businessList.add(business); }
    public static BusinessModel login(String email, String password) {
        for (BusinessModel b : businessList) {
            if (b.getEmail().equalsIgnoreCase(email) && b.getPassword().equals(password)) return b;
        }
        return null;
    }
}