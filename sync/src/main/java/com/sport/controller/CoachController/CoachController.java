package com.sport.controller.CoachController;

import com.sport.dao.CoachDao.CoachDao;
import com.sport.model.CoachModel.CoachModel;
import java.util.ArrayList;

public class CoachController {

    public static ArrayList<CoachModel> getAllCoaches() {
        return CoachDao.getAll();
    }

    public static CoachModel getCoachById(int id) {
        return CoachDao.getById(id);
    }

    public static void addCoach(CoachModel coach) {
        CoachDao.add(coach);
    }

    public static CoachModel getCoachByName(String name) {
        return CoachDao.getByName(name);
    }
}
