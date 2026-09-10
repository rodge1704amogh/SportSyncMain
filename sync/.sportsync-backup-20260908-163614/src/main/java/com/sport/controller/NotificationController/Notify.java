package com.sport.controller.NotificationController;

import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SupportModel.SupportModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.VerificationModel.VerificationModel;

import java.util.Locale;

/**
 * In-app notification producers for every platform event. One call per event,
 * every notification carries a colour, an audience and an action type that
 * {@code NotificationActions} turns into a one-tap button for the receiving
 * role. E-mail (when configured) is sent by {@link NotificationController};
 * this class is what the user sees inside the app regardless of e-mail set-up.
 *
 * Colours: green #3fb950 good news, amber #d29922 needs attention, red #f85149
 * cancelled / rejected, purple #a371f7 tournaments & coaching, blue #58a6ff info.
 */
public final class Notify {

    public static final String GREEN = "#3fb950";
    public static final String AMBER = "#d29922";
    public static final String RED = "#f85149";
    public static final String PURPLE = "#a371f7";
    public static final String BLUE = "#58a6ff";
    public static final String MUTED = "#8b949e";

    private Notify() {
    }

    /** Low-level publish; never throws (a failed notification must not break a booking). */
    public static NotificationModel push(String id, String type, String message, String color, String audience,
                                         String actionType, String actionRef) {
        try {
            if (audience == null || audience.trim().isEmpty() || message == null || message.trim().isEmpty()) {
                return null;
            }
            NotificationModel n = new NotificationModel(
                    id == null || id.trim().isEmpty() ? "ntf-" + System.nanoTime() : id.trim(),
                    type == null ? "UPDATE" : type, message, "Just now",
                    color == null ? BLUE : color, audience.trim(), false);
            n.setActionType(actionType);
            n.setActionRef(actionRef == null ? "" : actionRef);
            NotificationDao.add(n);
            return n;
        } catch (Exception e) {
            System.out.println("Notification skipped: " + e.getMessage());
            return null;
        }
    }

    private static String where(BookingModel b) {
        return b.getVenueName() + " (" + b.getBookingDate() + ", " + b.getTimeSlot() + ")";
    }

    private static boolean isCoachSession(BookingModel b) {
        return b.getVenueName() != null && b.getVenueName().trim().toLowerCase(Locale.ROOT).startsWith("coach session");
    }

    private static String rupees(int amount) {
        return "\u20b9" + amount;
    }

    /* ------------------------------ bookings ------------------------------ */

    /**
     * A confirmed, paid booking: the player gets the pass notice, the venue owner
     * / coach gets a "new booking" with the money, admins get the activity line.
     */
    public static void bookingConfirmed(BookingModel b) {
        if (b == null) {
            return;
        }
        boolean coach = isCoachSession(b);
        String owner = com.sport.controller.PlayerController.BookingController.ownerEmailFor(b);
        if (b.getPlayerEmail() != null && b.getPlayerEmail().contains("@")) {
            push("BK-OK-" + b.getBookingId(), coach ? "SESSION CONFIRMED" : "BOOKING CONFIRMED",
                    (coach ? "Your coaching session is confirmed: " : "Your digital pass is ready: ")
                            + where(b) + ". Booking ID " + b.getBookingId() + " \u2022 " + rupees(b.getAmount())
                            + " paid. Show the pass at the counter.",
                    GREEN, b.getPlayerEmail(), "MY_BOOKINGS", b.getBookingId());
        }
        if (owner != null && !owner.equalsIgnoreCase(b.getPlayerEmail())) {
            push("BK-NEW-" + b.getBookingId(), coach ? "NEW SESSION BOOKED" : "NEW BOOKING",
                    (b.getPlayerName() == null ? "A player" : b.getPlayerName()) + " booked " + where(b)
                            + " for " + b.getPlayerCount() + (b.getPlayerCount() == 1 ? " player" : " players")
                            + " \u2022 " + rupees(b.getAmount()) + " received. Booking ID " + b.getBookingId() + ".",
                    GREEN, owner, "BOOKING", b.getBookingId());
        }
        push("BK-ADM-" + b.getBookingId(), coach ? "SESSION BOOKED" : "BOOKING PAID",
                (b.getPlayerName() == null ? "A player" : b.getPlayerName()) + " paid " + rupees(b.getAmount())
                        + " for " + where(b) + ". Booking ID " + b.getBookingId() + ".",
                BLUE, NotificationDao.ALL_ADMINS, "BOOKING", b.getBookingId());
    }

    /** Admin settled the refund: player told in-app (+ e-mail when configured), admins get the audit line. */
    public static void refunded(BookingModel b, String byAdminEmail) {
        if (b == null) {
            return;
        }
        if (b.getPlayerEmail() != null && b.getPlayerEmail().contains("@")) {
            push("BK-RFD-" + b.getBookingId(), "REFUND COMPLETED",
                    "Your refund of " + rupees(b.getAmount()) + " for booking " + b.getBookingId() + " (" + where(b)
                            + ") has been issued to the original payment method. It shows on your statement within 3-5 working days.",
                    GREEN, b.getPlayerEmail(), "BOOKING", b.getBookingId());
            if (com.sport.dao.EmailDao.EmailApiClient.isConfigured()) {
                final String to = b.getPlayerEmail();
                final String subject = "Refund issued \u2022 " + b.getBookingId();
                final String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;padding:28px;border-radius:14px;\">"
                        + "<h2 style=\"color:#3fb950;margin:0 0 8px 0;\">Refund issued</h2>"
                        + "<p>Hi " + (b.getPlayerName() == null ? "there" : b.getPlayerName()) + ", your refund of <b>" + rupees(b.getAmount())
                        + "</b> for booking <b>" + b.getBookingId() + "</b> (" + where(b) + ", " + b.getBookingDate() + " " + b.getTimeSlot()
                        + ") has been issued to the original payment method. It usually shows on your statement within 3-5 working days.</p>"
                        + "<p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">SportSync payments</p></div>";
                Thread th = new Thread(() -> {
                    try {
                        com.sport.dao.EmailDao.EmailApiClient.send(to, subject, body);
                    } catch (Exception e) {
                        System.out.println("Refund e-mail failed: " + e.getMessage());
                    }
                }, "refund-mail");
                th.setDaemon(true);
                th.start();
            }
        }
        push("BK-RFA-" + b.getBookingId(), "REFUND SETTLED",
                rupees(b.getAmount()) + " refunded for booking " + b.getBookingId() + " (" + where(b) + ")"
                        + (byAdminEmail == null || byAdminEmail.isEmpty() ? "." : " by " + byAdminEmail + "."),
                GREEN, NotificationDao.ALL_ADMINS, "BOOKING", b.getBookingId());
    }

    /** Cancellation with a refund pending - admins settle it from Bookings & Payments. */
    public static void refundPending(BookingModel b, String cancelledByRole) {
        if (b == null) {
            return;
        }
        push("BK-RF-" + b.getBookingId(), "REFUND PENDING",
                rupees(b.getAmount()) + " to refund: booking " + b.getBookingId() + " at " + where(b)
                        + " was cancelled by " + (cancelledByRole == null ? "the user" : cancelledByRole.toLowerCase(Locale.ROOT))
                        + ". Settle it from Bookings & Payments.",
                AMBER, NotificationDao.ALL_ADMINS, "BOOKING", b.getBookingId());
        if (b.getPlayerEmail() != null && b.getPlayerEmail().contains("@") && "PLAYER".equalsIgnoreCase(cancelledByRole)) {
            push("BK-RFP-" + b.getBookingId(), "REFUND INITIATED",
                    "Your refund of " + rupees(b.getAmount()) + " for booking " + b.getBookingId()
                            + " is being processed to the original payment method (3-5 working days).",
                    BLUE, b.getPlayerEmail(), "MY_BOOKINGS", b.getBookingId());
        }
    }

    /* ------------------------------- support ------------------------------ */

    public static void ticketCreated(SupportModel t) {
        if (t == null) {
            return;
        }
        push("SUP-NEW-" + t.getTicketId(), "SUPPORT TICKET OPENED",
                "Ticket " + t.getTicketId() + " (" + t.getCategory() + ") is open. Our team replies here and by e-mail"
                        + " - you can follow it from Help & Support.",
                BLUE, t.getUserEmail(), "SUPPORT", t.getTicketId());
        push("SUP-ADM-" + t.getTicketId(), "NEW SUPPORT TICKET",
                (t.getUserName() == null ? "A user" : t.getUserName()) + " opened " + t.getTicketId()
                        + " \u2022 " + t.getCategory() + ": "
                        + (t.getMessage() == null ? "" : t.getMessage().length() > 90
                        ? t.getMessage().substring(0, 90) + "\u2026" : t.getMessage()),
                AMBER, NotificationDao.ALL_ADMINS, "SUPPORT", t.getTicketId());
    }

    public static void ticketResolved(SupportModel t) {
        if (t == null) {
            return;
        }
        push("SUP-OK-" + t.getTicketId(), "SUPPORT TICKET RESOLVED",
                "Ticket " + t.getTicketId() + " (" + t.getCategory() + ") has been resolved by SportSync support."
                        + " Reply from Help & Support if you still need a hand.",
                GREEN, t.getUserEmail(), "SUPPORT", t.getTicketId());
    }

    /* ---------------------------- verification ---------------------------- */

    public static void kycSubmitted(VerificationModel v) {
        if (v == null) {
            return;
        }
        boolean coach = "COACH".equalsIgnoreCase(v.getType());
        push("KYC-NEW-" + key(v.getEmail()), coach ? "NEW COACH KYC" : "NEW PARTNER APPLICATION",
                (v.getName() == null ? "An applicant" : v.getName()) + " submitted a "
                        + (coach ? "coach KYC form" : "venue partner application")
                        + (v.getSport() == null || v.getSport().isEmpty() ? "" : " \u2022 " + v.getSport())
                        + (v.getCity() == null || v.getCity().isEmpty() ? "" : " \u2022 " + v.getCity())
                        + ". Review it on the Verification Desk.",
                AMBER, NotificationDao.ALL_ADMINS, "KYC", v.getEmail());
        if (v.getEmail() != null && v.getEmail().contains("@")) {
            push("KYC-RCV-" + key(v.getEmail()), coach ? "KYC RECEIVED" : "APPLICATION RECEIVED",
                    "We received your " + (coach ? "coach KYC form" : "venue partner application")
                            + ". The verification team reviews it - you'll be notified here and by e-mail once approved.",
                    BLUE, v.getEmail(), "KYC", v.getEmail());
        }
    }

    public static void kycEditsSubmitted(VerificationModel v) {
        if (v == null) {
            return;
        }
        boolean coach = "COACH".equalsIgnoreCase(v.getType());
        push("KYC-EDIT-" + key(v.getEmail()) + "-" + System.currentTimeMillis(), "PROFILE CHANGES TO REVIEW",
                (v.getName() == null ? "A verified " + (coach ? "coach" : "partner") : v.getName())
                        + " proposed changes to their " + (coach ? "KYC profile" : "venue application")
                        + ". Approve or reject them on the Verification Desk.",
                AMBER, NotificationDao.ALL_ADMINS, "KYC", v.getEmail());
    }

    /** Approve / reject outcome to the applicant (+ admin activity). */
    public static void kycDecided(VerificationModel v, boolean approved, boolean wasEditRequest) {
        if (v == null || v.getEmail() == null || !v.getEmail().contains("@")) {
            return;
        }
        boolean coach = "COACH".equalsIgnoreCase(v.getType());
        String stamp = "-" + System.currentTimeMillis();
        if (wasEditRequest) {
            push("KYC-CHG-" + key(v.getEmail()) + stamp, approved ? "CHANGES APPROVED" : "CHANGES REJECTED",
                    approved ? "Your proposed profile changes were approved and are live on your listing."
                            : "Your proposed profile changes were not approved - your live listing is unchanged."
                            + " You can edit and resubmit from your " + (coach ? "KYC form." : "application."),
                    approved ? GREEN : RED, v.getEmail(), "KYC", v.getEmail());
            return;
        }
        if (approved) {
            push("KYC-OK-" + key(v.getEmail()) + stamp, coach ? "KYC APPROVED" : "PARTNER APPROVED",
                    "Welcome aboard! Your " + (coach ? "coach verification" : "venue partner application")
                            + " is approved. Sign in with " + v.getEmail() + " to publish "
                            + (coach ? "your availability" : "your slots") + " and start taking bookings.",
                    GREEN, v.getEmail(), coach ? "COACH_SLOT" : "VENUE_SLOT", "");
        } else {
            push("KYC-NO-" + key(v.getEmail()) + stamp, coach ? "KYC REJECTED" : "APPLICATION REJECTED",
                    "Your " + (coach ? "coach verification" : "venue partner application")
                            + " was not approved. Check your e-mail for the reasons and resubmit clear documents.",
                    RED, v.getEmail(), "KYC", v.getEmail());
        }
    }

    /* ----------------------------- tournaments ---------------------------- */

    public static void tournamentClosed(TournamentModel t, boolean reopened) {
        if (t == null || t.getOrganizerEmail() == null) {
            return;
        }
        push("TRN-ST-" + t.getTournamentId() + "-" + System.currentTimeMillis(),
                reopened ? "REGISTRATION REOPENED" : "REGISTRATION CLOSED",
                t.getName() + " (" + t.getTournamentId() + "): registration is now "
                        + (reopened ? "open again - new teams can register." : "closed - no new teams will be accepted."),
                reopened ? GREEN : AMBER, t.getOrganizerEmail(), "TOURNAMENT", t.getTournamentId());
    }

    /* ------------------------------- account ------------------------------ */

    public static void welcomePlayer(String name, String email) {
        if (email == null || !email.contains("@")) {
            return;
        }
        push("WELCOME-" + key(email), "WELCOME TO SPORTSYNC",
                "Hi " + (name == null || name.isEmpty() ? "there" : name)
                        + "! Explore venues and coaches, join waitlists on full hours and track every pass from My Bookings.",
                GREEN, email, "VENUE_SLOT", "");
    }

    public static void passwordChanged(String email, String role) {
        if (email == null || !email.contains("@")) {
            return;
        }
        push("PWD-" + key(email) + "-" + System.currentTimeMillis(), "PASSWORD CHANGED",
                "Your " + (role == null ? "" : role.toLowerCase(Locale.ROOT) + " ") + "account password was changed just now."
                        + " If this wasn't you, contact support immediately.",
                AMBER, email, "SUPPORT", "");
    }

    private static String key(String email) {
        return email == null ? "x" : email.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "_");
    }
}
