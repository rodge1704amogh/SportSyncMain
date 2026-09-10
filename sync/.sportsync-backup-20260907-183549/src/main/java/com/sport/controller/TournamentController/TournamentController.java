package com.sport.controller.TournamentController;

import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.TournamentDao.TournamentDao;
import com.sport.dao.TournamentDao.TournamentFirestoreDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.TournamentModel.TournamentRegistrationModel;
import com.sport.dao.TournamentDao.TournamentRegistrationDao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;

public class TournamentController {

    private static boolean seedAttempted = false;

    /** Result of a validated create/register call: either a value or a human-readable reason. */
    public static final class Outcome<T> {
        public final T value;
        public final String error;

        private Outcome(T value, String error) {
            this.value = value;
            this.error = error;
        }

        public boolean ok() {
            return error == null;
        }

        static <T> Outcome<T> ok(T v) {
            return new Outcome<>(v, null);
        }

        static <T> Outcome<T> fail(String why) {
            return new Outcome<>(null, why);
        }
    }

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    /** Date formats organizers may type ("14 Sep 2026", "14/09/2026", "2026-09-14", "Sun, 14 Sep 2026"). */
    private static final String[] DATE_PATTERNS = {
            "d MMM yyyy", "dd MMM yyyy", "d MMMM yyyy", "EEE, d MMM yyyy", "EEE, dd MMM yyyy",
            "d/M/yyyy", "dd/MM/yyyy", "d-M-yyyy", "dd-MM-yyyy", "yyyy-MM-dd"
    };

    /** Parses an organizer-typed date; null when it isn't a real calendar date. */
    public static java.time.LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String t = text.trim().replaceAll("\\s+", " ");
        for (String p : DATE_PATTERNS) {
            try {
                return java.time.LocalDate.parse(t, DateTimeFormatter.ofPattern(p, java.util.Locale.ENGLISH));
            } catch (Exception ignore) {
                // next pattern
            }
        }
        return null;
    }

    /** Canonical date text stored on tournaments ("Sun, 14 Sep 2026"). */
    public static String formatDate(java.time.LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", java.util.Locale.ENGLISH));
    }

    /** Numeric entry fee in rupees ("Free" / blank / "₹1,000" / "Rs. 500" → 0 / 0 / 1000 / 500). */
    public static int feeRupees(String entryFee) {
        if (entryFee == null) {
            return 0;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(entryFee.replace(",", ""));
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    /** Legacy signature kept for older callers; delegates to the validated version and returns null on failure. */
    public static TournamentModel createTournament(String organizerEmail, String organizerName, String organizerRole,
                                                   String name, String sport, String format, String venue,
                                                   String date, String slot, int maxTeams,
                                                   String entryFee, String prizes) {
        Outcome<TournamentModel> r = publish(organizerEmail, organizerName, organizerRole, name, sport, format,
                venue, date, slot, maxTeams, entryFee, prizes);
        return r.value;
    }

    /**
     * Validates and publishes a tournament. Every check reflects the live data:
     * the organizer must be logged in, the venue must be a listed venue (a partner
     * may only host at a venue they own), the date must be a real date today or
     * later, and the name must be unique for that organizer.
     */
    public static synchronized Outcome<TournamentModel> publish(String organizerEmail, String organizerName,
                                                                String organizerRole, String name, String sport,
                                                                String format, String venue, String date,
                                                                String slot, int maxTeams, String entryFee,
                                                                String prizes) {
        if (organizerEmail == null || organizerEmail.trim().isEmpty()) {
            return Outcome.fail("Please log in again - the organizer account is missing.");
        }
        if (name == null || name.trim().length() < 3) {
            return Outcome.fail("Give the tournament a name (at least 3 characters).");
        }
        if (sport == null || sport.trim().isEmpty()) {
            return Outcome.fail("Pick the sport.");
        }
        String venueName = venue == null ? "" : venue.replaceFirst("(?i)^my venue\\s*[•\\-:]\\s*", "").trim();
        if (venueName.isEmpty()) {
            return Outcome.fail("Pick the venue that hosts the tournament.");
        }
        if (!isKnownVenue(venueName)) {
            return Outcome.fail("\"" + venueName + "\" is not a listed venue. Choose one from the catalog.");
        }
        String role = organizerRole == null ? "PLAYER" : organizerRole.trim().toUpperCase();
        if ("PARTNER".equals(role) && !partnerOwnsVenue(organizerEmail, venueName)) {
            return Outcome.fail("Partners can only host tournaments at their own venue.");
        }
        java.time.LocalDate day = parseDate(date);
        if (day == null) {
            return Outcome.fail("Enter a real date, e.g. 14 Sep " + java.time.LocalDate.now().getYear() + ".");
        }
        if (day.isBefore(java.time.LocalDate.now())) {
            return Outcome.fail("The tournament date has already passed - pick today or a later date.");
        }
        if (maxTeams < 2) {
            return Outcome.fail("A tournament needs at least 2 team slots.");
        }
        if (maxTeams > 256) {
            return Outcome.fail("Team slots are capped at 256.");
        }
        for (TournamentModel existing : getTournamentsByOrganizer(organizerEmail)) {
            if (existing.getName() != null && existing.getName().equalsIgnoreCase(name.trim())
                    && !STATUS_CANCELLED.equalsIgnoreCase(existing.getStatus())) {
                return Outcome.fail("You already have a tournament called \"" + name.trim() + "\" (" + existing.getTournamentId() + ").");
            }
        }

        TournamentModel tournament = new TournamentModel(
                generateTournamentId(),
                name.trim(),
                sport.trim(),
                format == null || format.trim().isEmpty() ? "Knockout" : format.trim(),
                venueName,
                formatDate(day),
                slot == null || slot.trim().isEmpty() ? "Morning" : slot.trim(),
                maxTeams,
                feeRupees(entryFee) <= 0 ? "Free" : "\u20B9" + String.format(java.util.Locale.forLanguageTag("en-IN"), "%,d", feeRupees(entryFee)),
                prizes == null ? "" : prizes.trim(),
                organizerEmail.trim().toLowerCase(),
                organizerName == null || organizerName.trim().isEmpty() ? "Organizer" : organizerName.trim(),
                role,
                STATUS_OPEN,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.add(tournament);
        }

        TournamentDao.add(tournament);

        // Notify every console (players, coaches, partners) - same pattern as slot broadcasts.
        broadcastTournamentNotification(tournament);

        return Outcome.ok(tournament);
    }

    /** Venues an organizer may pick: partners see only their own listing(s); everyone else sees the whole catalog. */
    public static java.util.List<String> venueOptionsFor(String role, String email) {
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        try {
            if ("PARTNER".equalsIgnoreCase(role)) {
                com.sport.model.BusinessModel.BusinessModel b =
                        com.sport.controller.BusinessController.BusinessController.getBusinessByEmail(email);
                if (b != null && b.getBusinessName() != null && !b.getBusinessName().trim().isEmpty()) {
                    out.add(b.getBusinessName().trim());
                }
                for (com.sport.model.VenueModel.VenueModel v :
                        com.sport.controller.VenueController.VenueController.getAllVenues()) {
                    if (b != null && v.getName() != null && v.getName().equalsIgnoreCase(b.getBusinessName())) {
                        out.add(v.getName().trim());
                    }
                }
                return new ArrayList<>(out);
            }
            for (com.sport.model.VenueModel.VenueModel v :
                    com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v.getName() != null && !v.getName().trim().isEmpty()) {
                    out.add(v.getName().trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Venue options unavailable: " + e.getMessage());
        }
        return new ArrayList<>(out);
    }

    /** Sports an organizer may pick: every sport listed by a verified venue or coach (deduplicated, first-seen order). */
    public static java.util.List<String> sportOptions() {
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        try {
            out.addAll(com.sport.controller.ListingController.ListingProfile.venueSports());
            for (com.sport.model.CoachModel.CoachModel c :
                    com.sport.controller.CoachController.CoachController.getAllCoaches()) {
                if (c.getSport() != null && !c.getSport().trim().isEmpty()) {
                    out.add(c.getSport().trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Sport options unavailable: " + e.getMessage());
        }
        return new ArrayList<>(out);
    }

    private static boolean isKnownVenue(String venueName) {
        try {
            for (com.sport.model.VenueModel.VenueModel v :
                    com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v.getName() != null && v.getName().equalsIgnoreCase(venueName)) {
                    return true;
                }
            }
            for (com.sport.model.BusinessModel.BusinessModel b :
                    com.sport.controller.BusinessController.BusinessController.getAllBusinesses()) {
                if (b.getBusinessName() != null && b.getBusinessName().equalsIgnoreCase(venueName)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return true; // catalog unreachable - don't block the organizer on our own outage
        }
        return false;
    }

    private static boolean partnerOwnsVenue(String email, String venueName) {
        for (String v : venueOptionsFor("PARTNER", email)) {
            if (v.equalsIgnoreCase(venueName)) {
                return true;
            }
        }
        return false;
    }

    /** Pushes a "new tournament" alert to every role and emails the network. */
    private static void broadcastTournamentNotification(TournamentModel t) {
        String organizer = t.getOrganizerName() == null || t.getOrganizerName().trim().isEmpty()
                ? "A partner" : t.getOrganizerName().trim();

        String message = organizer + " just organized a new "
                + (t.getSport() == null ? "" : t.getSport().trim() + " ")
                + "tournament — " + t.getName()
                + " at " + t.getVenue()
                + " on " + t.getDate() + " (" + t.getSlot() + ")."
                + " Format: " + t.getFormat() + " • Entry: " + t.getEntryFee()
                + ". Open SportSync to register your team.";

        NotificationModel fresh = new NotificationModel(
                t.getTournamentId(),
                "NEW TOURNAMENT",
                message,
                "Just now",
                "#8957e5",
                NotificationDao.ALL_ROLES,
                false
        );
        fresh.setActionType("TOURNAMENT");
        fresh.setActionRef(t.getTournamentId());
        NotificationDao.add(fresh);

        notifyNetworkByEmail(t, message);
    }

    private static void notifyNetworkByEmail(TournamentModel t, String message) {
        if (!EmailApiClient.isConfigured()) {
            return; // demo without email configured — the in-app alert still appears
        }

        new Thread(() -> {
            try {
                String subject = "New tournament on SportSync • " + t.getName();
                String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;"
                        + "padding:28px;border-radius:14px;\">"
                        + "<h2 style=\"color:#8957e5;margin:0 0 8px 0;\">🏆 New tournament announced</h2>"
                        + "<p style=\"color:#c9d1d9;\">" + message + "</p>"
                        + "<p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">SportSync notifications</p></div>";

                java.util.ArrayList<String> recipients = new java.util.ArrayList<>();

                for (com.sport.model.PlayerModel.PlayerModel p :
                        com.sport.dao.PlayerDao.PlayerDao.getAll()) {
                    if (p.getEmail() != null && p.getEmail().contains("@")) {
                        recipients.add(p.getEmail());
                    }
                }
                for (com.sport.model.CoachModel.CoachModel c :
                        com.sport.dao.CoachDao.CoachDao.getAll()) {
                    if (c.getEmail() != null && c.getEmail().contains("@")) {
                        recipients.add(c.getEmail());
                    }
                }
                for (com.sport.model.BusinessModel.BusinessModel b :
                        com.sport.dao.BusinessDao.BusinessDao.getAll()) {
                    if (b.getEmail() != null && b.getEmail().contains("@")) {
                        recipients.add(b.getEmail());
                    }
                }

                for (String to : recipients) {
                    EmailApiClient.send(to, subject, body);
                }
            } catch (Exception e) {
                System.out.println("Tournament notification email failed: " + e.getMessage());
            }
        }).start();
    }

    public static ArrayList<TournamentModel> getAllTournaments() {
        if (TournamentFirestoreDao.isAvailable()) {
            ArrayList<TournamentModel> fromCloud = TournamentFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        // Same idea as the venue/coach demo lists: seed the three demo cups once when the store
        // (cloud or local) is empty, so every login has something to see and test against.
        if (!seedAttempted && TournamentDao.getAll().isEmpty()
                && !Boolean.getBoolean("sportsync.noseed")) {
            seedAttempted = true;
            System.out.println("Seeding tournaments with demo cups...");
            seedDemoTournaments();
        }

        return TournamentDao.getAll();
    }

    private static void seedDemoTournaments() {
        String created = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        java.time.LocalDate today = java.time.LocalDate.now();

        TournamentModel[] demos = {
                new TournamentModel("TRN-DEMO1", "Pune Turf Cup 2026", "Football", "Knockout",
                        "Turf Arena Baner", formatDate(today.plusDays(6)), "Evening 7 PM", 16, "\u20B9500",
                        "Winner Rs. 20,000 + trophy • Runner-up Rs. 10,000",
                        "rajesh@turfarena.com", "Rajesh Patil", "PARTNER", "OPEN", created),
                new TournamentModel("TRN-DEMO2", "Monsoon Box Cricket League", "Cricket", "Round Robin",
                        "Greenfield Cricket Hub", formatDate(today.plusDays(14)), "Morning 9 AM", 8, "\u20B9200",
                        "Winner Rs. 8,000 • free venue slots for a month",
                        "abhishek@coach.com", "Abhishek Kulkarni", "COACH", "OPEN", created),
                new TournamentModel("TRN-DEMO3", "Smash Open Badminton Championship", "Badminton", "Knockout",
                        "Smash Point Kothrud", formatDate(today.plusDays(21)), "Morning 9 AM", 32, "Free",
                        "Winner pro racket + goodies hamper",
                        "aarav@example.com", "Aarav Sharma", "PLAYER", "OPEN", created),
        };

        for (TournamentModel demo : demos) {
            if (TournamentFirestoreDao.isAvailable()) {
                TournamentFirestoreDao.add(demo);
            }
            TournamentDao.add(demo);
        }
    }

    public static ArrayList<TournamentModel> getTournamentsByOrganizer(String organizerEmail) {
        ArrayList<TournamentModel> result = new ArrayList<>();
        String clean = organizerEmail == null ? "" : organizerEmail.trim().toLowerCase();

        for (TournamentModel tournament : getAllTournaments()) {
            if (tournament.getOrganizerEmail() != null && tournament.getOrganizerEmail().equalsIgnoreCase(clean)) {
                result.add(tournament);
            }
        }

        return result;
    }

    public static boolean closeRegistration(String tournamentId) {
        if (tournamentId == null || tournamentId.trim().isEmpty()) {
            return false;
        }
        TournamentModel t = getById(tournamentId.trim());
        if (t != null && STATUS_CANCELLED.equalsIgnoreCase(t.getStatus())) {
            return false;
        }

        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.closeRegistration(tournamentId.trim());
        }

        TournamentDao.closeRegistration(tournamentId.trim());
        if (t != null) {
            t.setStatus(STATUS_CLOSED);
            com.sport.controller.NotificationController.Notify.tournamentClosed(t, false);
        }
        return true;
    }

    /** Organizer cancels the tournament: every confirmed team is withdrawn and told. Returns false if not the organizer. */
    /**
     * Cancels a tournament: the organizer (matching e-mail) or - with {@code byEmail == null} - a logged-in admin
     * acting for the platform. Every live team entry is withdrawn, its fee booking released/refund-flagged and the
     * captain notified.
     */
    public static synchronized boolean cancelTournament(String tournamentId, String byEmail) {
        TournamentModel t = getById(tournamentId);
        if (t == null) {
            return false;
        }
        boolean adminOverride = byEmail == null && com.sport.view.Shared.AppSession.isAdminLoggedIn();
        if (!adminOverride && (byEmail == null || t.getOrganizerEmail() == null
                || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim()))) {
            return false;
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(t.getStatus())) {
            return true;
        }
        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.setStatus(t.getTournamentId(), STATUS_CANCELLED);
        }
        TournamentDao.setStatus(t.getTournamentId(), STATUS_CANCELLED);
        t.setStatus(STATUS_CANCELLED);
        String who = adminOverride ? "SportSync" : "the organizer";
        for (TournamentRegistrationModel r : registrationsFor(tournamentId)) {
            if (!"WITHDRAWN".equalsIgnoreCase(r.getStatus())) {
                r.setStatus("WITHDRAWN");
                TournamentRegistrationDao.update(r);
                boolean refund = releaseBooking(r);
                if (r.getPlayerEmail() != null && !r.getPlayerEmail().isEmpty()) {
                    NotificationDao.add(withAction(new NotificationModel(
                            "TRN-CXL-" + r.getRegistrationId(), "TOURNAMENT CANCELLED",
                            t.getName() + " (" + t.getTournamentId() + ") was cancelled by " + who + ". Your team "
                                    + r.getTeamName() + " has been withdrawn"
                                    + (refund ? "; the entry fee will be refunded to the original payment method." : "."),
                            "Just now", "#f85149", r.getPlayerEmail(), false), t.getTournamentId()));
                }
            }
        }
        if (adminOverride && t.getOrganizerEmail() != null && !t.getOrganizerEmail().isEmpty()) {
            NotificationDao.add(withAction(new NotificationModel(
                    "TRN-CXL-ORG-" + t.getTournamentId(), "TOURNAMENT CANCELLED",
                    "SportSync cancelled your tournament " + t.getName() + " (" + t.getTournamentId()
                            + "). All registered teams were withdrawn and notified.",
                    "Just now", "#f85149", t.getOrganizerEmail(), false), t.getTournamentId()));
        }
        return true;
    }

    /** Home-page headline: {title, description} built from the live board - never a canned sentence. */
    public static String[] headline() {
        Board b = board();
        TournamentModel pick = null;
        int pickLeft = Integer.MAX_VALUE;
        int openCount = 0;
        for (TournamentModel t : b.tournaments) {
            if (!"OPEN".equals(b.effectiveStatus(t))) {
                continue;
            }
            openCount++;
            int left = b.seatsLeft(t);
            if (left < pickLeft) {
                pickLeft = left;
                pick = t;
            }
        }
        if (pick == null) {
            return new String[]{"No open tournaments right now",
                    "Organize one from the Tournaments page - players, coaches and partners can all host."};
        }
        String more = openCount > 1 ? " " + (openCount - 1) + " more open for entry." : "";
        return new String[]{openCount + (openCount == 1 ? " tournament" : " tournaments") + " taking entries",
                pick.getName() + " has " + pickLeft + " of " + pick.getMaxTeams() + " team slot" + (pickLeft == 1 ? "" : "s")
                        + " left (" + pick.getDate() + ")." + more};
    }

    /** Cancels the fee booking behind an entry; returns true when a paid fee is now flagged for refund. */
    private static boolean releaseBooking(TournamentRegistrationModel r) {
        if (r.getBookingId() == null) {
            return false;
        }
        com.sport.model.PlayerModel.BookingModel b =
                com.sport.controller.PlayerController.BookingController.getBookingById(r.getBookingId());
        if (b == null) {
            return false;
        }
        boolean refund = "PAID".equalsIgnoreCase(b.getPaymentStatus());
        b.setStatus("CANCELLED");
        if (refund) {
            b.setPaymentStatus("REFUND_PENDING");
        }
        com.sport.dao.PlayerDao.BookingDao.update(b);
        return refund;
    }

    /** Organizer re-opens entry (e.g. after closing it by mistake). Only OPEN↔CLOSED; cancelled stays cancelled. */
    public static synchronized boolean reopenRegistration(String tournamentId, String byEmail) {
        TournamentModel t = getById(tournamentId);
        if (t == null || byEmail == null || t.getOrganizerEmail() == null
                || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim())
                || STATUS_CANCELLED.equalsIgnoreCase(t.getStatus())) {
            return false;
        }
        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.setStatus(t.getTournamentId(), STATUS_OPEN);
        }
        TournamentDao.setStatus(t.getTournamentId(), STATUS_OPEN);
        t.setStatus(STATUS_OPEN);
        com.sport.controller.NotificationController.Notify.tournamentClosed(t, true);
        return true;
    }

    public static TournamentModel getById(String tournamentId) {
        if (tournamentId == null) {
            return null;
        }
        for (TournamentModel t : getAllTournaments()) {
            if (tournamentId.equalsIgnoreCase(t.getTournamentId())) {
                return t;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    //  Team registrations (real records, one per team)
    // ------------------------------------------------------------------

    /**
     * One consistent read of tournaments + registrations. Views fetch a board
     * once (off the FX thread) and derive every count from it, so rendering a
     * list costs two reads instead of two per row - important in cloud mode.
     */
    public static final class Board {
        public final ArrayList<TournamentModel> tournaments;
        public final ArrayList<TournamentRegistrationModel> registrations;

        Board(ArrayList<TournamentModel> tournaments, ArrayList<TournamentRegistrationModel> registrations) {
            this.tournaments = tournaments == null ? new ArrayList<>() : tournaments;
            this.registrations = registrations == null ? new ArrayList<>() : registrations;
        }

        public TournamentModel get(String tournamentId) {
            if (tournamentId == null) {
                return null;
            }
            for (TournamentModel t : tournaments) {
                if (t != null && tournamentId.equalsIgnoreCase(t.getTournamentId())) {
                    return t;
                }
            }
            return null;
        }

        public ArrayList<TournamentModel> byOrganizer(String email) {
            ArrayList<TournamentModel> out = new ArrayList<>();
            if (email == null) {
                return out;
            }
            for (TournamentModel t : tournaments) {
                if (t != null && t.getOrganizerEmail() != null && t.getOrganizerEmail().equalsIgnoreCase(email.trim())) {
                    out.add(t);
                }
            }
            return out;
        }

        /** Registrations for a tournament (all statuses), newest first. */
        public ArrayList<TournamentRegistrationModel> registrationsFor(String tournamentId) {
            ArrayList<TournamentRegistrationModel> out = new ArrayList<>();
            if (tournamentId == null) {
                return out;
            }
            for (TournamentRegistrationModel r : registrations) {
                if (r != null && tournamentId.equalsIgnoreCase(r.getTournamentId())) {
                    out.add(r);
                }
            }
            return out;
        }

        /** Teams that hold a place: CONFIRMED, or PENDING_PAYMENT (fee checkout in progress). */
        public int teamsIn(String tournamentId) {
            int n = 0;
            for (TournamentRegistrationModel r : registrationsFor(tournamentId)) {
                if (holdsPlace(r)) {
                    n++;
                }
            }
            return n;
        }

        public int seatsLeft(TournamentModel t) {
            return t == null ? 0 : Math.max(0, t.getMaxTeams() - teamsIn(t.getTournamentId()));
        }

        /** Teams holding a place across several tournaments (organizer stats). */
        public int teamsAcross(java.util.Collection<TournamentModel> list) {
            int n = 0;
            for (TournamentModel t : list) {
                n += teamsIn(t.getTournamentId());
            }
            return n;
        }

        /** The player's registration for this tournament (any status except WITHDRAWN), else null. */
        public TournamentRegistrationModel mine(String tournamentId, String playerEmail) {
            if (playerEmail == null || playerEmail.trim().isEmpty()) {
                return null;
            }
            for (TournamentRegistrationModel r : registrationsFor(tournamentId)) {
                if (playerEmail.trim().equalsIgnoreCase(r.getPlayerEmail())
                        && !"WITHDRAWN".equalsIgnoreCase(r.getStatus())) {
                    return r;
                }
            }
            return null;
        }

        /** Every registration of a player across tournaments (for "My entries"), newest first. */
        public ArrayList<TournamentRegistrationModel> by(String playerEmail) {
            ArrayList<TournamentRegistrationModel> out = new ArrayList<>();
            if (playerEmail == null || playerEmail.trim().isEmpty()) {
                return out;
            }
            for (TournamentRegistrationModel r : registrations) {
                if (r != null && playerEmail.trim().equalsIgnoreCase(r.getPlayerEmail())) {
                    out.add(r);
                }
            }
            return out;
        }

        /**
         * The effective state players see, derived from stored status + live data:
         * CANCELLED, PAST (date gone by), CLOSED, FULL (all seats taken), else OPEN.
         */
        public String effectiveStatus(TournamentModel t) {
            if (t == null) {
                return STATUS_CLOSED;
            }
            String stored = t.getStatus() == null ? STATUS_OPEN : t.getStatus().toUpperCase();
            if (STATUS_CANCELLED.equals(stored)) {
                return STATUS_CANCELLED;
            }
            java.time.LocalDate day = parseDate(t.getDate());
            if (day != null && day.isBefore(java.time.LocalDate.now())) {
                return "PAST";
            }
            if (STATUS_CLOSED.equals(stored)) {
                return STATUS_CLOSED;
            }
            if (seatsLeft(t) <= 0) {
                return "FULL";
            }
            return STATUS_OPEN;
        }

        /** Whether a given player can register right now; the reason when not, null when they can. */
        public String blocker(TournamentModel t, String playerEmail) {
            if (t == null) {
                return "Tournament not found.";
            }
            if (playerEmail == null || playerEmail.trim().isEmpty()) {
                return "Log in as a player to register a team.";
            }
            if (t.getOrganizerEmail() != null && t.getOrganizerEmail().equalsIgnoreCase(playerEmail.trim())) {
                return "You are the organizer of this tournament.";
            }
            String eff = effectiveStatus(t);
            if ("PAST".equals(eff)) {
                return "This tournament date has passed.";
            }
            if (STATUS_CANCELLED.equals(eff)) {
                return "The organizer cancelled this tournament.";
            }
            if (STATUS_CLOSED.equals(eff)) {
                return "Entry is closed for this tournament.";
            }
            TournamentRegistrationModel mine = mine(t.getTournamentId(), playerEmail);
            if (mine != null) {
                return "PENDING_PAYMENT".equalsIgnoreCase(mine.getStatus())
                        ? "Your entry for team " + mine.getTeamName() + " is waiting for payment."
                        : "Your team " + mine.getTeamName() + " is already registered (" + mine.getRegistrationId() + ").";
            }
            if ("FULL".equals(eff)) {
                return "All " + t.getMaxTeams() + " team slots are taken.";
            }
            return null;
        }
    }

    /** A fresh, consistent read of everything tournament-related. */
    public static Board board() {
        return new Board(new ArrayList<>(getAllTournaments()), TournamentRegistrationDao.getAll());
    }

    public static ArrayList<TournamentRegistrationModel> registrationsFor(String tournamentId) {
        return board().registrationsFor(tournamentId);
    }

    public static int teamsIn(String tournamentId) {
        return board().teamsIn(tournamentId);
    }

    public static int seatsLeft(TournamentModel t) {
        return board().seatsLeft(t);
    }

    public static boolean holdsPlace(TournamentRegistrationModel r) {
        String st = r == null || r.getStatus() == null ? "" : r.getStatus().toUpperCase();
        return st.equals("CONFIRMED") || st.equals("PENDING_PAYMENT");
    }

    public static TournamentRegistrationModel myRegistration(String tournamentId, String playerEmail) {
        return board().mine(tournamentId, playerEmail);
    }

    public static ArrayList<TournamentRegistrationModel> registrationsBy(String playerEmail) {
        return board().by(playerEmail);
    }

    public static String effectiveStatus(TournamentModel t) {
        return board().effectiveStatus(t);
    }

    public static String registrationBlocker(TournamentModel t, String playerEmail) {
        return board().blocker(t, playerEmail);
    }

    /**
     * Registers a team. Free tournaments confirm immediately; paid ones create a
     * PENDING_PAYMENT entry plus an UNPAID booking that the secure checkout turns
     * into CONFIRMED via {@link #confirmPayment(String)}. Capacity and duplicate
     * checks run under the lock so two players can't take the last seat.
     */
    public static synchronized Outcome<TournamentRegistrationModel> registerTeam(String tournamentId, String teamName,
                                                                                int teamSize, String playerName,
                                                                                String playerEmail) {
        Board board = board();
        TournamentModel t = board.get(tournamentId);
        String blocker = board.blocker(t, playerEmail);
        if (blocker != null) {
            return Outcome.fail(blocker);
        }
        if (teamName == null || teamName.trim().length() < 2) {
            return Outcome.fail("Give your team a name (at least 2 characters).");
        }
        for (TournamentRegistrationModel r : board.registrationsFor(tournamentId)) {
            if (holdsPlace(r) && r.getTeamName() != null && r.getTeamName().equalsIgnoreCase(teamName.trim())) {
                return Outcome.fail("A team called \"" + teamName.trim() + "\" is already in - pick another name.");
            }
        }
        int fee = feeRupees(t.getEntryFee());
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        TournamentRegistrationModel reg = new TournamentRegistrationModel(
                generateRegistrationId(), t.getTournamentId(), t.getName(), teamName.trim(),
                playerName == null || playerName.trim().isEmpty() ? "Player" : playerName.trim(),
                playerEmail.trim().toLowerCase(), t.getEntryFee(), now,
                fee > 0 ? "PENDING_PAYMENT" : "CONFIRMED");
        reg.setTeamSize(Math.max(0, teamSize));
        if (fee > 0) {
            com.sport.model.PlayerModel.BookingModel booking =
                    com.sport.controller.PlayerController.BookingController.createPendingBooking(
                            reg.getPlayerName(), reg.getPlayerEmail(),
                            "Tournament - " + t.getName(), t.getSport(), t.getDate(), t.getSlot(),
                            1, Math.max(1, teamSize), fee);
            reg.setBookingId(booking.getBookingId());
        }
        TournamentRegistrationDao.add(reg);
        if (fee <= 0) {
            notifyRegistered(t, reg);
        }
        return Outcome.ok(reg);
    }

    /** Called by the secure checkout after the entry fee was paid: confirms the team and its booking. */
    public static synchronized TournamentRegistrationModel confirmPayment(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return null;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r != null && bookingId.trim().equalsIgnoreCase(r.getBookingId())) {
                com.sport.controller.PlayerController.BookingController.markBookingPaid(bookingId.trim());
                if (!"CONFIRMED".equalsIgnoreCase(r.getStatus())) {
                    r.setStatus("CONFIRMED");
                    TournamentRegistrationDao.update(r);
                    TournamentModel t = getById(r.getTournamentId());
                    if (t != null) {
                        notifyRegistered(t, r);
                    }
                }
                return r;
            }
        }
        return null;
    }

    /** True when this booking is a tournament entry fee (used by the checkout to route the confirmation). */
    public static TournamentRegistrationModel registrationForBooking(String bookingId) {
        if (bookingId == null) {
            return null;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r != null && bookingId.equalsIgnoreCase(r.getBookingId())) {
                return r;
            }
        }
        return null;
    }

    /** Player withdraws their team (frees the seat; a paid entry is marked for refund). */
    public static synchronized boolean withdraw(String registrationId, String playerEmail) {
        if (registrationId == null || playerEmail == null) {
            return false;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r != null && registrationId.equalsIgnoreCase(r.getRegistrationId())
                    && playerEmail.trim().equalsIgnoreCase(r.getPlayerEmail())) {
                if ("WITHDRAWN".equalsIgnoreCase(r.getStatus())) {
                    return true;
                }
                r.setStatus("WITHDRAWN");
                TournamentRegistrationDao.update(r);
                releaseBooking(r);
                TournamentModel t = getById(r.getTournamentId());
                if (t != null && t.getOrganizerEmail() != null) {
                    NotificationDao.add(withAction(new NotificationModel(
                            "TRN-WD-" + r.getRegistrationId(), "TEAM WITHDREW",
                            r.getTeamName() + " withdrew from " + t.getName() + " (" + t.getTournamentId() + "). "
                                    + seatsLeft(t) + " of " + t.getMaxTeams() + " team slots are now open.",
                            "Just now", "#d29922", t.getOrganizerEmail(), false), t.getTournamentId()));
                }
                return true;
            }
        }
        return false;
    }

    private static void notifyRegistered(TournamentModel t, TournamentRegistrationModel reg) {
        int left = seatsLeft(t);
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-REG-" + reg.getRegistrationId(), "TEAM REGISTERED",
                reg.getTeamName() + " (" + reg.getPlayerName() + ") registered for " + t.getName()
                        + " - " + teamsIn(t.getTournamentId()) + " of " + t.getMaxTeams() + " teams in"
                        + (left == 0 ? ". The tournament is now FULL." : ", " + left + " slot" + (left == 1 ? "" : "s") + " left."),
                "Just now", "#3fb950", t.getOrganizerEmail(), false), t.getTournamentId()));
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-OK-" + reg.getRegistrationId(), "ENTRY CONFIRMED",
                "Your team " + reg.getTeamName() + " is confirmed for " + t.getName() + " on " + t.getDate()
                        + " (" + t.getSlot() + ") at " + t.getVenue() + ". Entry id " + reg.getRegistrationId() + ".",
                "Just now", "#3fb950", reg.getPlayerEmail(), false), t.getTournamentId()));
    }

    /** Tags a tournament notification with the "View Tournament" deep-link. */
    private static NotificationModel withAction(NotificationModel n, String tournamentId) {
        n.setActionType("TOURNAMENT");
        n.setActionRef(tournamentId == null ? "" : tournamentId);
        return n;
    }

    private static String generateRegistrationId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder("REG-");
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    private static String generateTournamentId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 5; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        return "TRN-" + code;
    }
}
