package com.sport.controller.TournamentController;

import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.TournamentDao.TournamentDao;
import com.sport.dao.TournamentDao.TournamentFirestoreDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.TournamentModel.TournamentModel;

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