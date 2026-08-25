package com.sport.controller.BusinessController;

import com.sport.dao.BusinessDao.BusinessDao; 
import com.sport.model.BusinessModel.BusinessModel; 
/*import java.util.ArrayList;
public class BusinessController {
public static ArrayList<BusinessModel> getAllBusinesses() {
return BusinessDao.getAllBusinesses(); }
public static BusinessModel getBusinessById(int id) { return BusinessDao.getBusinessById(id);
}
public static void addBusiness(BusinessModel business) { BusinessDao.addBusiness(business);
}
public static void updateBusiness(BusinessModel business) {
BusinessDao.updateBusiness(business); }
public static int getTotalVenues() {
int total = 0;
for (BusinessModel b : BusinessDao.getAllBusinesses()) {
total += b.getVenueCount(); }
return total; }
}
*/



import java.util.ArrayList;

public class BusinessController {
    public static ArrayList<BusinessModel> getAllBusinesses() { return BusinessDao.getAll(); }
    public static BusinessModel getBusinessById(int id) { return BusinessDao.getById(id); }
    public static void addBusiness(BusinessModel business) { BusinessDao.add(business); }
    public static boolean login(String email, String password) { return BusinessDao.login(email, password) != null; }
}