package com.sport.dao.CoachDao;

import com.sport.model.CoachModel.CoachModel;
import java.util.ArrayList;
/* 
public class CoachDao {
    private static ArrayList<CoachModel> coaches = new ArrayList<>();

    static {
        coaches.add(new CoachModel(1, "Rohit Deshmukh", "Cricket", "Baner", 4.9,
            "Ex-Maharashtra U-23 batter. Specialises in top-order technique.", 1500));
        coaches.add(new CoachModel(2, "Aisha Khan", "Badminton", "Kothrud", 4.8,
            "State-level player with 10 years of coaching experience.", 1200));
        coaches.add(new CoachModel(3, "Vikram Patil", "Football", "Hinjawadi", 4.7,
            "AIFF licensed coach focused on finishing and pressing.", 1800));
        coaches.add(new CoachModel(4, "Neha Joshi", "Swimming", "Kalyani Nagar", 4.9,
            "Certified swim instructor and open-water finisher.", 2000));
    }

    public static ArrayList<CoachModel> getAllCoaches() {
        return coaches;
    }

    public static CoachModel getCoachById(int id) {
        for (CoachModel c : coaches) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    public static ArrayList<CoachModel> getCoachesBySport(String sport) {
        ArrayList<CoachModel> result = new ArrayList<>();
        for (CoachModel c : coaches) {
            if (c.getSport().equalsIgnoreCase(sport)) result.add(c);
        }
        return result;
    }

    public static void addCoach(CoachModel coach) {
        coaches.add(coach);
    }
}
*/



/*public class CoachDao {
    private static ArrayList<CoachModel> coaches = new ArrayList<>();

    static {
        coaches.add(new CoachModel(1, "Rohit Deshmukh", "Cricket", "Baner", 4.9, "Ex-Maharashtra U-23 batter. Specialises in top-order technique.", 1500));
        coaches.add(new CoachModel(2, "Aisha Khan", "Badminton", "Kothrud", 4.8, "State-level player with 10 years of coaching experience.", 1200));
        coaches.add(new CoachModel(3, "Vikram Patil", "Football", "Hinjawadi", 4.7, "AIFF licensed coach focused on finishing and pressing.", 1800));
        coaches.add(new CoachModel(4, "Neha Joshi", "Swimming", "Kalyani Nagar", 4.9, "Certified swim instructor and open-water finisher.", 2000));
    }

    public static ArrayList<CoachModel> getAll() {
        return coaches;
    }

    public static CoachModel getById(int id) {
        for (CoachModel coach : coaches) {
            if (coach.getId() == id) {
                return coach;
            }
        }
        return null;
    }

    public static void add(CoachModel coach) {
        coaches.add(coach);
    }
}*/

public class CoachDao {
    private static final ArrayList<CoachModel> coachList = new ArrayList<>();
    static {
        coachList.add(new CoachModel(1, "Abhishek Kulkarni", "Badminton", "Pune", 4.8, "Passionate badminton coach with state-level coaching accreditation.", 700, "abhishek@coach.com", "password123"));
        coachList.add(new CoachModel(2, "Rohan Deshmukh", "Cricket", "Pune", 4.9, "Cricket coach with 8 years of experience. Ex-Maharashtra U-23 batter.", 700, "rohan@coach.com", "password123"));
        coachList.add(new CoachModel(3, "Vikram Patil", "Football", "Hinjawadi", 4.7, "AIFF licensed coach focused on match fitness and tactical passing.", 900, "vikram@coach.com", "password123"));
        coachList.add(new CoachModel(4, "Neha Joshi", "Swimming", "Kalyani Nagar", 4.9, "Certified swim instructor and open-water competitive finisher.", 1000, "neha@coach.com", "password123"));
    }
    public static ArrayList<CoachModel> getAll() { return coachList; }
    public static CoachModel getById(int id) {
        for (CoachModel c : coachList) if (c.getId() == id) return c;
        return null;
    }
    public static void add(CoachModel coach) { coachList.add(coach); }
    public static CoachModel login(String email, String password) {
        for (CoachModel c : coachList) {
            if (c.getEmail().equalsIgnoreCase(email) && c.getPassword().equals(password)) return c;
        }
        return null;
    }
}