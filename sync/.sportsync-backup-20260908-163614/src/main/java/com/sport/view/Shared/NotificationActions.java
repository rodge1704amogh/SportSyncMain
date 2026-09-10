package com.sport.view.Shared;

import com.sport.model.NotificationModel.NotificationModel;

/**
 * One place that knows what a notification "means" and where it leads.
 *
 * Every producer tags a notification with an {@code actionType} (+ optional
 * {@code actionRef}); this class turns that into a button label and a
 * navigation for the logged-in role, so the player page, the coach/partner
 * consoles and the admin control room all open the right screen from the same
 * data.
 *
 * Action types:
 *  VENUE_SLOT   ref = venue name / search query      -> Explore (player)              / Slots (partner)
 *  COACH_SLOT   ref = sport or coach name            -> Find a Coach (player)         / Availability (coach)
 *  WAITLIST     ref = venue name                     -> My Waitlists (player)         / Bookings & demand (console)
 *  MY_BOOKINGS  ref = booking id                     -> My Bookings (player)
 *  BOOKING      ref = booking id                     -> Incoming Bookings (partner)   / Session Center (coach) / Bookings & Payments (admin)
 *  TOURNAMENT   ref = tournament id                  -> Tournaments (player)          / Organize Tournament (console) / Oversight (admin)
 *  SUPPORT      ref = ticket id                      -> Help & Support (any role)     / Support Requests (admin)
 *  KYC          ref = applicant e-mail               -> My KYC / My Application       / Verification Desk (admin)
 *  REVENUE      ref = ""                             -> Revenue (partner) / Earnings (coach) / Analytics (admin)
 *  PROFILE      ref = ""                             -> Profile (player) / dashboard (others)
 */
public final class NotificationActions {

    private NotificationActions() {
    }

    /** Button caption for the deep-link, or null when the notification has no action. */
    public static String label(NotificationModel n) {
        if (n == null) {
            return null;
        }
        String type = type(n);
        if (type.isEmpty()) {
            return null;
        }
        String role = role();
        switch (type) {
            case "VENUE_SLOT":
                return "PARTNER".equals(role) ? "Open Slots" : "Book Now";
            case "COACH_SLOT":
                return "COACH".equals(role) ? "Open Availability" : "Book Session";
            case "WAITLIST":
                return "PLAYER".equals(role) ? "View Waitlist" : "View Demand";
            case "MY_BOOKINGS":
                return "My Bookings";
            case "BOOKING":
                return "PLAYER".equals(role) ? "My Bookings"
                        : "COACH".equals(role) ? "Open Session Center"
                        : "ADMIN".equals(role) ? "Bookings & Payments" : "Open Bookings";
            case "TOURNAMENT":
                return "PLAYER".equals(role) ? "View Tournament"
                        : "ADMIN".equals(role) ? "Tournament Oversight" : "Open Tournaments";
            case "SUPPORT":
                return "ADMIN".equals(role) ? "Open Ticket" : "View Ticket";
            case "KYC":
                return "ADMIN".equals(role) ? "Open Verification Desk"
                        : "COACH".equals(role) ? "My KYC Form" : "My Application";
            case "REVENUE":
                return "COACH".equals(role) ? "Open Earnings"
                        : "ADMIN".equals(role) ? "Platform Analytics" : "Open Revenue";
            case "PROFILE":
                return "PLAYER".equals(role) ? "Open Profile" : "Open Dashboard";
            default:
                return "Open";
        }
    }

    /** Navigate to the screen the notification is about (marks it read first). */
    public static void open(NotificationModel n) {
        if (n == null) {
            return;
        }
        try {
            com.sport.dao.NotificationDao.NotificationDao.markRead(n.getId(), AppSession.getEmail());
        } catch (Exception ignore) {
        }
        String type = type(n);
        String ref = n.getActionRef() == null ? "" : n.getActionRef().trim();
        String role = role();
        switch (role) {
            case "PARTNER":
                openPartner(type, ref);
                break;
            case "COACH":
                openCoach(type, ref);
                break;
            case "ADMIN":
                openAdmin(type, ref);
                break;
            default:
                openPlayer(type, ref);
                break;
        }
    }

    /** The console page key a notification maps to for a console role (used by the layouts' Live badge). */
    public static String consolePage(String role, String actionType) {
        String type = actionType == null ? "" : actionType.trim().toUpperCase();
        String r = role == null ? "" : role.trim().toUpperCase();
        if ("PARTNER".equals(r)) {
            switch (type) {
                case "VENUE_SLOT": return "SLOTS";
                case "BOOKING":
                case "WAITLIST":
                case "MY_BOOKINGS": return "BOOKINGS";
                case "TOURNAMENT": return "TOURNAMENTS";
                case "SUPPORT": return "HELP";
                case "KYC": return "MYAPPLICATION";
                case "REVENUE": return "REVENUE";
                default: return "NOTIFICATIONS";
            }
        }
        if ("COACH".equals(r)) {
            switch (type) {
                case "COACH_SLOT": return "AVAILABILITY";
                case "BOOKING":
                case "WAITLIST":
                case "MY_BOOKINGS": return "SESSIONS";
                case "TOURNAMENT": return "TOURNAMENTS";
                case "SUPPORT": return "HELP";
                case "KYC": return "MYKYC";
                case "REVENUE": return "EARNINGS";
                default: return "NOTIFICATIONS";
            }
        }
        if ("ADMIN".equals(r)) {
            switch (type) {
                case "BOOKING":
                case "MY_BOOKINGS":
                case "WAITLIST": return "BOOKINGS";
                case "TOURNAMENT": return "TOURNAMENTS";
                case "SUPPORT": return "SUPPORT";
                case "KYC": return "VERIFY";
                case "REVENUE": return "ANALYTICS";
                case "VENUE_SLOT":
                case "COACH_SLOT": return "LISTINGS";
                default: return "NOTIFICATIONS";
            }
        }
        return "";
    }

    // ------------------------------------------------------------------

    private static void openPlayer(String type, String ref) {
        switch (type) {
            case "WAITLIST":
                AuthGuard.requirePlayer(() -> new com.sport.view.PlayerView.PlayerDashboardView().run());
                break;
            case "MY_BOOKINGS":
            case "BOOKING":
                AuthGuard.requirePlayer(() -> new com.sport.view.Homepage.BookingsView().run());
                break;
            case "COACH_SLOT":
                AuthGuard.requirePlayer(() -> new com.sport.view.Homepage.CoachesView().run());
                break;
            case "TOURNAMENT":
                AuthGuard.requirePlayer(() -> new com.sport.view.Homepage.TournamentsView().run());
                break;
            case "SUPPORT":
                AuthGuard.requirePlayer(() -> new com.sport.view.PlayerView.SupportView().run());
                break;
            case "PROFILE":
                AuthGuard.requirePlayer(() -> new com.sport.view.Homepage.ProfileView().run());
                break;
            case "KYC":
            case "REVENUE":
                AuthGuard.requirePlayer(() -> new com.sport.view.PlayerView.PlayerDashboardView().run());
                break;
            default: // VENUE_SLOT and anything else bookable
                AuthGuard.requirePlayer(() -> new com.sport.view.Homepage.ExploreView(ref).run());
                break;
        }
    }

    private static void openPartner(String type, String ref) {
        new com.sport.view.BusinessView.PartnerMainLayout(consolePage("PARTNER", type)).run();
    }

    private static void openCoach(String type, String ref) {
        new com.sport.view.CoachView.CoachMainLayout(consolePage("COACH", type)).run();
    }

    private static void openAdmin(String type, String ref) {
        new com.sport.view.AdminView.AdminMainLayout(consolePage("ADMIN", type)).run();
    }

    private static String type(NotificationModel n) {
        return n.getActionType() == null ? "" : n.getActionType().trim().toUpperCase();
    }

    private static String role() {
        return AppSession.getRole() == null ? "" : AppSession.getRole().trim().toUpperCase();
    }
}
