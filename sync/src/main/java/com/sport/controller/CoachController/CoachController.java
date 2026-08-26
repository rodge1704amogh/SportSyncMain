package com.sport.controller.CoachController;

import com.sport.dao.CoachDao.CoachDao;
import com.sport.dao.CoachDao.CoachFirestoreDao;
import com.sport.model.CoachModel.CoachModel;

import java.util.ArrayList;

public class CoachController {
    public static ArrayList<CoachModel> getAllCoaches() {
        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.ensureSeeded();
            ArrayList<CoachModel> fromCloud = CoachFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        return CoachDao.getAll();
    }

    public static CoachModel getCoachById(int id) {
        return CoachDao.getById(id);
    }

    public static void addCoach(CoachModel coach) {
        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.add(coach);
        }

        CoachDao.add(coach);
    }

    public static boolean login(String email, String password) {
        return authenticate(email, password) != null;
    }

    public static CoachModel authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        String cleanEmail = email.trim().toLowerCase();
        String cleanPassword = password.trim();

        if (CoachFirestoreDao.isAvailable()) {
            CoachFirestoreDao.ensureSeeded();
            CoachModel coach = CoachFirestoreDao.getByEmail(cleanEmail);

            if (coach != null && coach.getPassword() != null && coach.getPassword().equals(cleanPassword)) {
                return coach;
            }
        }

        return CoachDao.login(cleanEmail, cleanPassword);
    }
}
