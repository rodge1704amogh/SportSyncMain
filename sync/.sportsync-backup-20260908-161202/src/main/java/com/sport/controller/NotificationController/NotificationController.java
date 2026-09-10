package com.sport.controller.NotificationController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SupportModel.SupportModel;

public class NotificationController {

    /** Public entry point so BookingController can notify a coach of a new session. */
    public static void notifyCoachOfBooking(BookingModel booking) {
        if (booking == null) {
            return;
        }
        notifyCoach(booking);
    }

    /** Booking ids whose pass e-mail has already been queued (guards against double sends across paths). */
    private static final java.util.Set<String> passMailed = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Outcome of the last pass e-mail per booking id: "SENT", "FAILED", "OFF" (mail not configured) or "NO_ADDRESS". */
    private static final java.util.Map<String, String> passMailStatus = new java.util.concurrent.ConcurrentHashMap<>();

    /** Delivery status of the digital-pass e-mail for a booking (null = nothing attempted yet). */
    public static String passMailStatus(String bookingId) {
        return bookingId == null ? null : passMailStatus.get(bookingId);
    }

    /** Human line for the confirmation page / bookings list. */
    public static String passMailLabel(String bookingId) {
        String st = passMailStatus(bookingId);
        if (st == null) {
            return EmailApiClient.isConfigured() ? "Pass e-mail queued" : "E-mail off - pass available in the app";
        }
        switch (st) {
            case "SENT": return "Pass e-mailed";
            case "SENDING": return "Pass e-mail sending\u2026";
            case "FAILED": return "Pass e-mail failed" + (EmailApiClient.lastError() == null ? "" : " (" + EmailApiClient.lastError() + ")");
            case "NO_ADDRESS": return "No e-mail address on the booking";
            default: return "E-mail off - pass available in the app";
        }
    }

    public static void sendBookingPass(BookingModel booking) {
        if (booking == null) {
            return;
        }
        if (booking.getBookingId() != null && !passMailed.add(booking.getBookingId())) {
            return; // already handled for this booking (e.g. waitlist + booking controller)
        }
        if (!EmailApiClient.isConfigured()) {
            passMailStatus.put(String.valueOf(booking.getBookingId()), "OFF");
            return; // in-app notifications already posted by Notify.bookingConfirmed
        }
        if (booking.getPlayerEmail() == null || !booking.getPlayerEmail().contains("@")) {
            passMailStatus.put(String.valueOf(booking.getBookingId()), "NO_ADDRESS");
        }

        if (booking.getPlayerEmail() != null && booking.getPlayerEmail().contains("@")) {
            passMailStatus.put(String.valueOf(booking.getBookingId()), "SENDING");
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
                boolean ok = EmailApiClient.send(booking.getPlayerEmail(), "SportSync booking confirmed • " + booking.getBookingId(), body);
                passMailStatus.put(String.valueOf(booking.getBookingId()), ok ? "SENT" : "FAILED");
            }, "pass-mail").start();
        }

        // Exactly one provider mail: the coach for a coach session, otherwise the venue owner.
        // Tournament entry fees are not venue bookings - the organizer flow has its own notices.
        if (booking.getVenueName() != null && booking.getVenueName().trim().toLowerCase().startsWith("tournament")) {
            return;
        }
        if (isCoachSession(booking)) {
            notifyCoach(booking);
        } else {
            notifyVenueOwner(booking);
        }
    }

    private static boolean isCoachSession(BookingModel booking) {
        return booking.getVenueName() != null
                && booking.getVenueName().trim().toLowerCase().startsWith("coach session");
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
            String venue = booking.getVenueName() == null ? "" : booking.getVenueName();

            CoachModel coach = null;

            // Coach sessions are stored as "Coach Session • <coach name>".
            if (venue.trim().toLowerCase().startsWith("coach session")) {
                String name = venue.replaceAll("(?i)coach session", "").replace("•", "").trim();
                if (!name.isEmpty()) {
                    coach = findCoachByName(name);
                }
            }

            if (coach == null) {
                coach = findCoach(venue);
            }
            if (coach == null) {
                return; // never guess a coach from the sport - that could mail the wrong person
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

    private static CoachModel findCoachByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        try {
            String target = name.trim().toLowerCase();
            CoachModel best = null;
            for (CoachModel coach : CoachController.getAllCoaches()) {
                if (coach.getName() != null && coach.getName().trim().equalsIgnoreCase(name.trim())) {
                    return coach;
                }
                if (coach.getName() != null && target.contains(coach.getName().trim().toLowerCase())) {
                    best = coach;
                }
            }
            return best;
        } catch (Exception e) {
            System.out.println("Coach name lookup failed: " + e.getMessage());
            return null;
        }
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

    /**
     * Sends the applicant an email when the AI authenticity scan flags their
     * documents (and the admin rejects them), plus a matching in-app
     * notification so the message also appears inside the app.
     *
     * @return true if an email was actually handed to the mail service.
     */
    public static boolean sendVerificationRejection(com.sport.model.VerificationModel.VerificationModel req,
                                                     String reasonSummary) {
        if (req == null || req.getEmail() == null || !req.getEmail().contains("@")) {
            return false;
        }
        String to = req.getEmail().trim().toLowerCase();
        String kind = "COACH".equalsIgnoreCase(req.getType()) ? "coach verification (KYC)" : "venue partner onboarding";
        String name = req.getName() == null ? "Applicant" : req.getName();
        String reasons = reasonSummary == null || reasonSummary.trim().isEmpty()
                ? "The supporting documents could not be authenticated." : reasonSummary.trim();

        String subject = "SportSync " + kind + " - documents need to be resubmitted";
        String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                + "<h2 style=\"color:#f85149;margin:0 0 6px 0;\">Verification not approved</h2>"
                + "<p style=\"color:#8b949e;margin:0 0 18px 0;\">Hi " + safe(name)
                + ", our authenticity review of your " + kind + " submission could not verify the uploaded images.</p>"
                + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:16px;\">"
                + "<p style=\"margin:0 0 8px 0;color:#d29922;\"><b>What was flagged:</b></p>"
                + "<p style=\"margin:0;color:#c9d1d9;\">" + safe(reasons) + "</p>"
                + "</div>"
                + "<p style=\"color:#8b949e;margin:18px 0 0 0;\">Please re-submit clear, original and legible scans/photos "
                + "(JPG or PNG) of your documents. You can re-apply from your verification/KYC screen.</p>"
                + "<p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">SportSync • Trust &amp; Safety team, Pune</p>"
                + "</div>";

        final boolean[] mailed = {false};
        new Thread(() -> mailed[0] = EmailApiClient.send(to, subject, body)).start();

        // In-app notification with the flagged reasons (the generic "rejected" notice is
        // posted by VerificationController.decide -> Notify.kycDecided).
        com.sport.controller.NotificationController.Notify.push(
                "verif-rej-" + System.currentTimeMillis(), "VERIFICATION FLAGGED",
                ("COACH".equalsIgnoreCase(req.getType()) ? "Coach" : "Partner")
                        + " verification: " + reasons + " Resubmit clear, original JPG/PNG scans from your "
                        + ("COACH".equalsIgnoreCase(req.getType()) ? "KYC form." : "application."),
                "#f85149", to, "KYC", to);

        return EmailApiClient.isConfigured();
    }

    private static String row(String key, String value) {
        return "<p style=\"margin:4px 0;font-size:14px;\"><span style=\"color:#8b949e;\">" + safe(key)
                + ":</span> <b style=\"color:#c9d1d9;\">" + safe(value) + "</b></p>";
    }

    private static String safe(String value) {
        return value == null ? "-" : value;
    }
}
