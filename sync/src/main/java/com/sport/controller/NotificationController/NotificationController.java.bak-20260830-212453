package com.sport.controller.NotificationController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SupportModel.SupportModel;

public class NotificationController {

    public static void sendBookingPass(BookingModel booking) {
        if (booking == null) {
            return;
        }

        if (booking.getPlayerEmail() != null && booking.getPlayerEmail().contains("@")) {
            new Thread(() -> {
                String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                        + "<h2 style=\"color:#3fb950;margin:0 0 6px 0;\">Booking confirmed</h2>"
                        + "<p style=\"color:#8b949e;margin:0 0 18px 0;\">Your SportSync digital pass - show this at the venue counter.</p>"
                        + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:16px;\">"
                        + row("Booking ID", booking.getBookingId())
                        + row("Venue", booking.getVenueName())
                        + row("Sport", booking.getSport())
                        + row("Date", booking.getBookingDate())
                        + row("Slot", booking.getTimeSlot())
                        + row("Players", String.valueOf(booking.getPlayerCount()))
                        + row("Amount paid", "Rs. " + booking.getAmount())
                        + "</div><p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">SportSync • Pune sports network</p></div>";
                EmailApiClient.send(booking.getPlayerEmail(), "SportSync booking confirmed • " + booking.getBookingId(), body);
            }).start();
        }

        notifyVenueOwner(booking);
        notifyCoach(booking);
    }

    private static void notifyVenueOwner(BookingModel booking) {
        new Thread(() -> {
            BusinessModel business = findBusiness(booking.getVenueName());
            if (business == null) {
                return;
            }
            String email = business.getEmail();
            if (email == null || !email.contains("@")) {
                return;
            }

            String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                    + "<h2 style=\"color:#d29922;margin:0 0 6px 0;\">New booking at your venue</h2>"
                    + "<p style=\"color:#8b949e;margin:0 0 18px 0;\">A player just booked a slot at " + safe(business.getBusinessName()) + ".</p>"
                    + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:16px;\">"
                    + row("Booking ID", booking.getBookingId())
                    + row("Player", booking.getPlayerName())
                    + row("Date", booking.getBookingDate())
                    + row("Slot", booking.getTimeSlot())
                    + row("Players", String.valueOf(booking.getPlayerCount()))
                    + row("Amount", "Rs. " + booking.getAmount())
                    + "</div><p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">Manage it under Incoming Bookings in your Partner console.</p></div>";
            EmailApiClient.send(email, "SportSync • New booking at " + safe(business.getBusinessName()), body);
        }).start();
    }

    private static void notifyCoach(BookingModel booking) {
        new Thread(() -> {
            if (findBusiness(booking.getVenueName()) != null) {
                return;
            }

            CoachModel coach = findCoach(booking.getVenueName());
            if (coach == null) {
                coach = findCoach(booking.getSport());
            }
            if (coach == null) {
                return;
            }
            String email = coach.getEmail();
            if (email == null || !email.contains("@")) {
                return;
            }

            String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                    + "<h2 style=\"color:#a371f7;margin:0 0 6px 0;\">New session booked</h2>"
                    + "<p style=\"color:#8b949e;margin:0 0 18px 0;\">A player booked a session with you.</p>"
                    + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:16px;\">"
                    + row("Booking ID", booking.getBookingId())
                    + row("Player", booking.getPlayerName())
                    + row("Date", booking.getBookingDate())
                    + row("Slot", booking.getTimeSlot())
                    + row("Amount", "Rs. " + booking.getAmount())
                    + "</div><p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">See your Session Command Center in the Coach console.</p></div>";
            EmailApiClient.send(email, "SportSync • New session booked with " + safe(coach.getName()), body);
        }).start();
    }

    private static BusinessModel findBusiness(String venueName) {
        if (venueName == null || venueName.trim().isEmpty()) {
            return null;
        }
        try {
            String target = venueName.trim();
            for (BusinessModel business : BusinessController.getAllBusinesses()) {
                if (business.getBusinessName() != null
                        && business.getBusinessName().equalsIgnoreCase(target)) {
                    return business;
                }
            }
            for (BusinessModel business : BusinessController.getAllBusinesses()) {
                if (business.getBusinessName() != null
                        && (target.toLowerCase().contains(business.getBusinessName().toLowerCase())
                        || business.getBusinessName().toLowerCase().contains(target.toLowerCase()))) {
                    return business;
                }
            }
        } catch (Exception e) {
            System.out.println("Business lookup for email failed: " + e.getMessage());
        }
        return null;
    }

    private static CoachModel findCoach(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            String target = text.trim();
            for (CoachModel coach : CoachController.getAllCoaches()) {
                if (coach.getName() != null && target.toLowerCase().contains(coach.getName().toLowerCase())) {
                    return coach;
                }
            }
        } catch (Exception e) {
            System.out.println("Coach lookup for email failed: " + e.getMessage());
        }
        return null;
    }

    public static void sendTicketCreated(SupportModel ticket) {
        if (ticket == null) {
            return;
        }

        new Thread(() -> {
            String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                    + "<h2 style=\"color:#d29922;margin:0 0 6px 0;\">Support request received</h2>"
                    + "<p style=\"color:#8b949e;margin:0 0 18px 0;\">The SportSync admin team has your ticket and will respond shortly.</p>"
                    + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:16px;\">"
                    + row("Ticket ID", ticket.getTicketId())
                    + row("Category", ticket.getCategory())
                    + row("Status", ticket.getStatus() == null ? "OPEN" : ticket.getStatus())
                    + row("Raised on", ticket.getCreatedAt())
                    + "</div></div>";
            EmailApiClient.send(ticket.getUserEmail(), "SportSync ticket " + ticket.getTicketId() + " received", body);
        }).start();
    }

    public static void sendTicketResolved(SupportModel ticket) {
        if (ticket == null) {
            return;
        }

        new Thread(() -> {
            String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                    + "<h2 style=\"color:#3fb950;margin:0 0 6px 0;\">Ticket resolved</h2>"
                    + "<p style=\"color:#8b949e;margin:0 0 18px 0;\">Good news - your support request has been closed by the admin team.</p>"
                    + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:16px;\">"
                    + row("Ticket ID", ticket.getTicketId())
                    + row("Category", ticket.getCategory())
                    + row("Status", "RESOLVED")
                    + "</div></div>";
            EmailApiClient.send(ticket.getUserEmail(), "SportSync ticket " + ticket.getTicketId() + " resolved", body);
        }).start();
    }

    private static String row(String key, String value) {
        return "<p style=\"margin:4px 0;font-size:14px;\"><span style=\"color:#8b949e;\">" + safe(key)
                + ":</span> <b style=\"color:#c9d1d9;\">" + safe(value) + "</b></p>";
    }

    private static String safe(String value) {
        return value == null ? "-" : value;
    }
}
