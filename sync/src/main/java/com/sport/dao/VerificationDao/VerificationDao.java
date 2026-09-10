package com.sport.dao.VerificationDao;

import com.sport.model.VerificationModel.VerificationModel;

import java.util.ArrayList;

public class VerificationDao {
    private static final ArrayList<VerificationModel> requestList = new ArrayList<>();

    public static void add(VerificationModel request) {
        for (int i = 0; i < requestList.size(); i++) {
            if (requestList.get(i).getEmail().equalsIgnoreCase(request.getEmail())) {
                requestList.set(i, request);
                return;
            }
        }

        requestList.add(0, request);
    }

    public static ArrayList<VerificationModel> getAll() {
        return requestList;
    }

    public static void updateStatus(String email, String status) {
        for (VerificationModel request : requestList) {
            if (request.getEmail().equalsIgnoreCase(email)) {
                request.setStatus(status);
                return;
            }
        }
    }

    /** Replaces the stored request for this email (or inserts it if unknown). */
    public static void update(VerificationModel request) {
        if (request == null || request.getEmail() == null) {
            return;
        }
        add(request); // add() already does replace-by-email
    }
}
