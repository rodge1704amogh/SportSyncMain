 package com.sport.dao.BusinessDao;

import com.sport.model.BusinessModel.BusinessModel;
import java.util.ArrayList;

public class BusinessDao {
    private static ArrayList<BusinessModel> businessList = new ArrayList<>();

    static {
        businessList.add(new BusinessModel(1, "Turf Arena", "Rajesh Patil", "rajesh@turfarena.com", "9876543210", 2));
        businessList.add(new BusinessModel(2, "Smash Point", "Priya Sharma", "priya@smashpoint.com", "9876543211", 1));
        businessList.add(new BusinessModel(3, "Greenfield Cricket", "Vikram Singh", "vikram@greenfield.com", "9876543212", 3));
    }

    public static ArrayList<BusinessModel> getAll() {
        return businessList;
    }

    public static BusinessModel getById(int id) {
        for (BusinessModel business : businessList) {
            if (business.getId() == id) {
                return business;
            }
        }
        return null;
    }

    public static void add(BusinessModel business) {
        businessList.add(business);
    }
}
