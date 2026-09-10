package com.sport.controller.SupportController;

import com.sport.dao.SupportDao.SupportDao;
import com.sport.dao.SupportDao.SupportFirestoreDao;
import com.sport.model.SupportModel.SupportModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;

public class SupportController {

    public static SupportModel createTicket(String userEmail, String userName, String category, String message) {
        if (userEmail == null || userEmail.trim().isEmpty()
                || category == null || category.trim().isEmpty()
                || message == null || message.trim().isEmpty()) {
            return null;
        }

        SupportModel ticket = new SupportModel(
                generateTicketId(),
                userEmail.trim().toLowerCase(),
                userName == null || userName.trim().isEmpty() ? "User" : userName.trim(),
                category.trim(),
                message.trim(),
                "OPEN",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        if (SupportFirestoreDao.isAvailable()) {
            SupportFirestoreDao.add(ticket);
        }

        SupportDao.add(ticket);
        com.sport.controller.NotificationController.Notify.ticketCreated(ticket);
        return ticket;
    }

    public static ArrayList<SupportModel> getAllTickets() {
        if (SupportFirestoreDao.isAvailable()) {
            ArrayList<SupportModel> fromCloud = SupportFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        return SupportDao.getAll();
    }

    public static ArrayList<SupportModel> getTicketsForUser(String userEmail) {
        ArrayList<SupportModel> result = new ArrayList<>();
        String clean = userEmail == null ? "" : userEmail.trim().toLowerCase();

        for (SupportModel ticket : getAllTickets()) {
            if (ticket.getUserEmail() != null && ticket.getUserEmail().equalsIgnoreCase(clean)) {
                result.add(ticket);
            }
        }

        return result;
    }

    public static boolean resolveTicket(String ticketId) {
        if (ticketId == null || ticketId.trim().isEmpty()) {
            return false;
        }

        if (SupportFirestoreDao.isAvailable()) {
            SupportFirestoreDao.markResolved(ticketId.trim());
        }

        SupportDao.markResolved(ticketId.trim());
        for (SupportModel t : getAllTickets()) {
            if (t != null && ticketId.trim().equalsIgnoreCase(t.getTicketId())) {
                com.sport.controller.NotificationController.Notify.ticketResolved(t);
                break;
            }
        }
        return true;
    }

    private static String generateTicketId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 5; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        return "SUP-" + code;
    }
}
