package com.sport.controller.BusinessController;

import com.sport.dao.BusinessDao.BusinessDao;
import com.sport.model.BusinessModel.BusinessModel;
import java.util.ArrayList;

public class BusinessController {

    public static ArrayList<BusinessModel> getAllBusinesses() {
        return BusinessDao.getAll();
    }

    public static BusinessModel getBusinessById(int id) {
        return BusinessDao.getById(id);
    }

    public static void addBusiness(BusinessModel business) {
        BusinessDao.add(business);
    }
}
