package com.sport.controller.CoachController;

import com.sport.dao.CoachDao.CoachDao; 
import com.sport.model.CoachModel.CoachModel; 
/*import java.util.ArrayList;
public class CoachController {
public static ArrayList<CoachModel> getAllCoaches() {
return CoachDao.getAllCoaches(); }
public static CoachModel getCoachById(int id) { return CoachDao.getCoachById(id);
}
public static ArrayList<CoachModel> getCoachesBySport(String sport) { return CoachDao.getCoachesBySport(sport);
}
public static void addCoach(CoachModel coach) { CoachDao.addCoach(coach);
}
public static double getAverageRating() { ArrayList<CoachModel> list = CoachDao.getAllCoaches(); if (list.isEmpty()) return 0.0;
double sum = 0;
for (CoachModel c : list) {
sum += c.getRating(); }
return sum / list.size(); }
}
*/


import java.util.ArrayList;


public class CoachController {
    public static ArrayList<CoachModel> getAllCoaches() { return CoachDao.getAll(); }
    public static CoachModel getCoachById(int id) { return CoachDao.getById(id); }
    public static void addCoach(CoachModel coach) { CoachDao.add(coach); }
    public static boolean login(String email, String password) { return CoachDao.login(email, password) != null; }
}