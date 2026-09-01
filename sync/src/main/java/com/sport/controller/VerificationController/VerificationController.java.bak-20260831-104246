package com.sport.controller.VerificationController;

import com.sport.dao.VerificationDao.VerificationDao;
import com.sport.dao.VerificationDao.VerificationFirestoreDao;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.view.Shared.DemoState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class VerificationController {

    public static void submit(String type, String name, String email, String summary) {
        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            return;
        }

        VerificationModel request = new VerificationModel(
                type == null ? "COACH" : type.trim().toUpperCase(),
                name.trim(),
                email.trim().toLowerCase(),
                summary == null ? "" : summary.trim(),
                "PENDING",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.add(request);
        }

        VerificationDao.add(request);
    }

    public static ArrayList<VerificationModel> getAllRequests() {
        if (VerificationFirestoreDao.isAvailable()) {
            ArrayList<VerificationModel> fromCloud = VerificationFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        return VerificationDao.getAll();
    }

    public static void decide(String type, String email, String decision) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.updateStatus(email, decision);
        }

        VerificationDao.updateStatus(email, decision);

        if ("APPROVED".equals(decision)) {
            if ("COACH".equalsIgnoreCase(type)) {
                DemoState.approve("COACH");
            } else if ("PARTNER".equalsIgnoreCase(type)) {
                DemoState.approve("PARTNER");
            }
        }
    }
}
