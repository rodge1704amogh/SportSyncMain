package com.sport.dao.CoachDao;

import com.sport.model.CoachModel.CoachModel;
import java.util.ArrayList;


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
    public static void add(CoachModel coach) { coachList.add(0, coach); }

    /** Replaces the coach with the same email (used when an admin approves profile changes). */
    public static void update(CoachModel coach) {
        if (coach == null || coach.getEmail() == null) {
            return;
        }
        for (int i = 0; i < coachList.size(); i++) {
            if (coachList.get(i).getEmail() != null
                    && coachList.get(i).getEmail().equalsIgnoreCase(coach.getEmail().trim())) {
                coachList.set(i, coach);
                return;
            }
        }
        coachList.add(0, coach);
    }

    public static CoachModel login(String email, String password) {
        for (CoachModel c : coachList) {
            if (c.getEmail().equalsIgnoreCase(email) && c.getPassword().equals(password)) return c;
        }
        return null;
    }
}