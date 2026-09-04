package com.sport.controller.TournamentController;

import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.TournamentDao.TournamentDao;
import com.sport.dao.TournamentDao.TournamentFirestoreDao;
import com.sport.dao.TournamentDao.TournamentRegistrationDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.TournamentModel.TournamentRegistrationModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;

public class TournamentController {

    private static boolean seedAttempted = false;

    public static TournamentModel createTournament(String organizerEmail, String organizerName, String organizerRole,
                                                   String name, String sport, String format, String venue,
                                                   String date, String slot, int maxTeams,
                                                   String entryFee, String prizes) {
        if (organizerEmail == null || organizerEmail.trim().isEmpty()
                || name == null || name.trim().isEmpty()
                || sport == null || sport.trim().isEmpty()
                || venue == null || venue.trim().isEmpty()
                || date == null || date.trim().isEmpty()) {
            return null;
        }

        TournamentModel tournament = new TournamentModel(
                generateTournamentId(),
                name.trim(),
                sport.trim(),
                format == null || format.trim().isEmpty() ? "Knockout" : format.trim(),
                venue.trim(),
                date.trim(),
                slot == null || slot.trim().isEmpty() ? "Morning" : slot.trim(),
                maxTeams <= 0 ? 8 : maxTeams,
                entryFee == null || entryFee.trim().isEmpty() ? "Free" : entryFee.trim(),
                prizes == null ? "" : prizes.trim(),
                organizerEmail.trim().toLowerCase(),
                organizerName == null || organizerName.trim().isEmpty() ? "Organizer" : organizerName.trim(),
                organizerRole == null ? "PLAYER" : organizerRole.trim().toUpperCase(),
                "OPEN",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.add(tournament);
        }

        TournamentDao.add(tournament);

        // Notify every console (players, coaches, partners) — same pattern as slot broadcasts.
        broadcastTournamentNotification(tournament);

        return tournament;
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

        NotificationDao.add(new NotificationModel(
                t.getTournamentId(),
                "NEW TOURNAMENT",
                message,
                "Just now",
                "#8957e5",
                NotificationDao.ALL_ROLES,
                false
        ));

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

            if (!seedAttempted) {
                seedAttempted = true;
                System.out.println("Seeding Firestore tournaments collection with demo cups...");
                seedDemoTournaments();
                return TournamentDao.getAll();
            }
        }

        return TournamentDao.getAll();
    }

    private static void seedDemoTournaments() {
        String created = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        TournamentModel[] demos = {
                new TournamentModel("TRN-DEMO1", "Pune Turf Cup 2026", "Football", "Knockout",
                        "Turf Arena Baner", "12 Sep 2026", "Evening 7 PM", 16, "Rs. 500",
                        "Winner Rs. 20,000 + trophy • Runner-up Rs. 10,000",
                        "rajesh@turfarena.com", "Rajesh Patil", "PARTNER", "OPEN", created),
                new TournamentModel("TRN-DEMO2", "Monsoon Box Cricket League", "Cricket", "Round Robin",
                        "Greenfield Cricket Hub", "20 Sep 2026", "Morning 9 AM", 8, "Rs. 200",
                        "Winner Rs. 8,000 • free venue slots for a month",
                        "abhishek@coach.com", "Abhishek Kulkarni", "COACH", "OPEN", created),
                new TournamentModel("TRN-DEMO3", "Smash Open Badminton Championship", "Badminton", "Knockout",
                        "Smash Point Kothrud", "27 Sep 2026", "Morning 9 AM", 32, "Free",
                        "Winner pro racket + goodies hamper",
                        "aarav@example.com", "Aarav Patil", "PLAYER", "OPEN", created),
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

        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.closeRegistration(tournamentId.trim());
        }

        TournamentDao.closeRegistration(tournamentId.trim());
        return true;
    }

    // ===================== Team registrations (real, persisted) =====================

    /** All team registrations across every tournament (live). */
    public static ArrayList<TournamentRegistrationModel> getAllRegistrations() {
        return TournamentRegistrationDao.getAll();
    }

    /** Real number of teams currently registered for one tournament. */
    public static int registeredCount(String tournamentId) {
        if (tournamentId == null) {
            return 0;
        }
        int n = 0;
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r.getTournamentId() != null && r.getTournamentId().equalsIgnoreCase(tournamentId.trim())) {
                n++;
            }
        }
        return n;
    }

    /** Live list of teams registered for one tournament (for organizer review). */
    public static ArrayList<TournamentRegistrationModel> registrationsFor(String tournamentId) {
        ArrayList<TournamentRegistrationModel> result = new ArrayList<>();
        if (tournamentId == null) {
            return result;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r.getTournamentId() != null && r.getTournamentId().equalsIgnoreCase(tournamentId.trim())) {
                result.add(r);
            }
        }
        return result;
    }

    /** True if this player (by email, else name) already registered a team here. */
    public static boolean hasPlayerRegistered(String tournamentId, String playerEmail, String playerName) {
        if (tournamentId == null) {
            return false;
        }
        String emailKey = playerEmail == null ? "" : playerEmail.trim().toLowerCase();
        String nameKey = playerName == null ? "" : playerName.trim().toLowerCase();
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r.getTournamentId() == null || !r.getTournamentId().equalsIgnoreCase(tournamentId.trim())) {
                continue;
            }
            String rEmail = r.getPlayerEmail() == null ? "" : r.getPlayerEmail().trim().toLowerCase();
            String rName = r.getPlayerName() == null ? "" : r.getPlayerName().trim().toLowerCase();
            if (!emailKey.isEmpty() && !rEmail.isEmpty() && rEmail.equals(emailKey)) {
                return true;
            }
            if (!nameKey.isEmpty() && rName.equals(nameKey)) {
                return true;
            }
        }
        return false;
    }

    public static TournamentModel getTournamentById(String tournamentId) {
        if (tournamentId == null) {
            return null;
        }
        for (TournamentModel t : getAllTournaments()) {
            if (t.getTournamentId() != null && t.getTournamentId().equalsIgnoreCase(tournamentId.trim())) {
                return t;
            }
        }
        return null;
    }

    /**
     * Register a team. Validates honestly and returns a status code:
     *   OK            - registration persisted
     *   NOT_FOUND     - unknown tournament
     *   CLOSED        - registration closed
     *   FULL          - all team slots taken
     *   ALREADY       - this player already registered
     */
    /** Real entry-fee collected across an organizer's tournaments (from registrations). */
    public static long entryRevenueForOrganizer(String organizerEmail) {
        long total = 0;
        if (organizerEmail == null) {
            return 0;
        }
        String email = organizerEmail.trim().toLowerCase();
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r.getTournamentId() == null) {
                continue;
            }
            TournamentModel t = getTournamentById(r.getTournamentId());
            if (t != null && t.getOrganizerEmail() != null
                    && t.getOrganizerEmail().equalsIgnoreCase(email)) {
                total += entryFeeAmount(r.getEntryFee());
            }
        }
        return total;
    }

    /** Parse an entry-fee label ("Rs. 500", "₹1,000", "Free") into a rupee amount (0 if free/unparseable). */
    public static int entryFeeAmount(String entryFee) {
        if (entryFee == null || entryFee.trim().isEmpty()) {
            return 0;
        }
        String f = entryFee.toLowerCase();
        if (f.contains("free")) {
            return 0;
        }
        StringBuilder digits = new StringBuilder();
        for (char c : entryFee.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            }
        }
        if (digits.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(digits.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Registration pre-check WITHOUT writing: returns OK / NOT_FOUND / CLOSED / ALREADY / FULL. */
    public static String registrationEligibility(String tournamentId, String playerEmail, String playerName) {
        TournamentModel tournament = getTournamentById(tournamentId);
        if (tournament == null) {
            return "NOT_FOUND";
        }
        if ("CLOSED".equalsIgnoreCase(tournament.getStatus())) {
            return "CLOSED";
        }
        if (hasPlayerRegistered(tournamentId, playerEmail, playerName)) {
            return "ALREADY";
        }
        int max = tournament.getMaxTeams();
        if (max > 0 && registeredCount(tournamentId) >= max) {
            return "FULL";
        }
        return "OK";
    }

    /**
     * Finalize a registration after successful entry-fee payment. Idempotent:
     * if the player already registered it just returns ALREADY. Returns status
     * code like registerTeam().
     */
    public static String confirmRegistrationAfterPayment(String tournamentId, String teamName,
                                                         String playerName, String playerEmail) {
        return registerTeam(tournamentId, teamName, playerName, playerEmail);
    }

    public static String registerTeam(String tournamentId, String teamName,
                                      String playerName, String playerEmail) {
        TournamentModel tournament = getTournamentById(tournamentId);
        if (tournament == null) {
            return "NOT_FOUND";
        }
        if ("CLOSED".equalsIgnoreCase(tournament.getStatus())) {
            return "CLOSED";
        }
        if (hasPlayerRegistered(tournamentId, playerEmail, playerName)) {
            return "ALREADY";
        }
        int max = tournament.getMaxTeams();
        if (max > 0 && registeredCount(tournamentId) >= max) {
            return "FULL";
        }

        String regId = generateRegistrationId();
        String when = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        String safeTeam = (teamName == null || teamName.trim().isEmpty())
                ? (playerName == null ? "Team" : playerName.trim()) + "'s Team"
                : teamName.trim();

        TournamentRegistrationModel reg = new TournamentRegistrationModel(
                regId,
                tournament.getTournamentId(),
                tournament.getName(),
                safeTeam,
                playerName == null ? "" : playerName.trim(),
                playerEmail == null ? "" : playerEmail.trim(),
                tournament.getEntryFee() == null ? "Free" : tournament.getEntryFee(),
                when,
                "REGISTERED"
        );
        TournamentRegistrationDao.add(reg);
        return "OK";
    }

    private static String generateRegistrationId() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder("TRG-");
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