package com.sport.view.CoachView;

import com.sport.controller.CoachController.CoachStats;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class CoachStudentsView extends VBox implements Runnable {

    public CoachStudentsView() {
        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(rosterCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(topAthletesCard(), sportSplitCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new CoachMainLayout("STUDENTS").run();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Coach Dashboard");
        back.setOnAction(e -> new CoachDashboardView().run());

        Label session = PremiumUI.badge("COACH • " + AppSession.getDisplayName().toUpperCase(), "#a371f7");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("STUDENT PROGRESS", "#a371f7"),
                PremiumUI.badge(CoachStats.athleteCount() + " ATHLETES • " + CoachStats.sportsCovered().size() + " SPORT(S)", PremiumUI.BLUE),
                PremiumUI.badge("LIVE FROM BOOKINGS", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Athletes who train with you", 32);
        Label subtitle = PremiumUI.subtitle(
                "This roster is built live from the sessions players have booked with you — every booking adds an athlete, their sport and their session count.");

        HBox actions = new HBox(12);
        Button sessions = PremiumUI.primaryButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button availability = PremiumUI.ghostButton("Availability Calendar");
        availability.setOnAction(e -> new CoachAvailabilityView().run());
        actions.getChildren().addAll(sessions, availability);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(CoachStats.athleteCount()), "Athletes booked", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(CoachStats.sessionCount()), "Booked sessions", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(CoachStats.totalAthleteSessions()), "Athlete-sessions", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(CoachStats.coachingHours()), "Coaching hours", PremiumUI.GOLD)
        );
        return row;
    }

    /** Aggregate per-athlete: sessions count + sports, derived from real bookings. */
    private LinkedHashMap<String, int[]> athleteAggregates() {
        // key = lowercase name, value = [sessions, players]
        LinkedHashMap<String, int[]> agg = new LinkedHashMap<>();
        LinkedHashMap<String, String> display = new LinkedHashMap<>();
        ArrayList<BookingModel> mine = CoachStats.mySessions();
        for (BookingModel b : mine) {
            String name = b.getPlayerName() == null || b.getPlayerName().isBlank()
                    ? "Player " + b.getBookingId() : b.getPlayerName().trim();
            String key = name.toLowerCase();
            display.putIfAbsent(key, name);
            int[] cur = agg.getOrDefault(key, new int[2]);
            cur[0] += 1;
            cur[1] += Math.max(1, b.getPlayerCount());
            agg.put(key, cur);
        }
        LinkedHashMap<String, int[]> ordered = new LinkedHashMap<>();
        // order by session count desc
        agg.entrySet().stream()
                .sorted((x, y) -> Integer.compare(y.getValue()[0], x.getValue()[0]))
                .forEach(e -> ordered.put(display.get(e.getKey()), e.getValue()));
        return ordered;
    }

    private VBox rosterCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Enrolled Athletes", "Sessions →", () -> new CoachSessionsView().run());

        VBox list = new VBox(12);

        LinkedHashMap<String, int[]> agg = athleteAggregates();
        if (agg.isEmpty()) {
            Label empty = PremiumUI.small("No athletes yet. When players book your coaching sessions they show up here automatically.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            int shown = 0;
            for (var e : agg.entrySet()) {
                if (shown >= 8) break;
                String name = e.getKey();
                int sessions = e.getValue()[0];
                int players = e.getValue()[1];
                String sport = sportFor(name);
                list.getChildren().add(studentRow(initials(name), name,
                        sport + " • " + sessions + " session(s)",
                        sessions, players,
                        "Booked " + sessions + " session(s) with you"));
                shown++;
            }
            if (agg.size() > shown) {
                list.getChildren().add(PremiumUI.small("+ " + (agg.size() - shown) + " more athletes."));
            }
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private String sportFor(String name) {
        for (BookingModel b : CoachStats.mySessions()) {
            String n = b.getPlayerName() == null ? "" : b.getPlayerName().trim();
            if (n.equalsIgnoreCase(name) && b.getSport() != null && !b.getSport().isBlank()) {
                return b.getSport().trim();
            }
        }
        return "Coaching";
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        String a = parts.length > 0 && !parts[0].isEmpty() ? parts[0].substring(0, 1) : "?";
        String b = parts.length > 1 && !parts[1].isEmpty() ? parts[1].substring(0, 1) : "";
        return (a + b).toUpperCase();
    }

    private VBox studentRow(String initials, String name, String meta, int sessions, int players, String note) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(initials);
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(46, 46);
        avatar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        avatar.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: #a371f7;" +
                "-fx-background-radius: 24px;");

        VBox info = new VBox(5);
        Label title = PremiumUI.title(name, 17);
        Label m = PremiumUI.small(meta);
        Label goal = PremiumUI.small("🎯 " + note);
        info.getChildren().addAll(title, m, goal);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setPrefWidth(190);

        Label badge = PremiumUI.badge(sessions + " SESSION(S)", "#a371f7");

        HBox barTrack = new HBox();
        barTrack.setPrefHeight(8);
        barTrack.setMaxWidth(180);
        barTrack.setStyle("-fx-background-color: #21262d; -fx-background-radius: 8px;");

        // Fill reflects share of total athlete-sessions (real, relative).
        int total = Math.max(1, CoachStats.totalAthleteSessions());
        double pct = Math.max(6, 180.0 * Math.min(players, total) / total);
        Region barFill = new Region();
        barFill.setPrefWidth(pct);
        barFill.setStyle("-fx-background-color: #a371f7; -fx-background-radius: 8px;");
        barTrack.getChildren().add(barFill);

        Label progressLabel = PremiumUI.small(players + " athlete-session(s)");

        right.getChildren().addAll(badge, barTrack, progressLabel);

        line.getChildren().addAll(avatar, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox topAthletesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Most Sessions", 20);
        card.getChildren().add(title);

        LinkedHashMap<String, int[]> agg = athleteAggregates();
        if (agg.isEmpty()) {
            Label empty = PremiumUI.small("Bookings will rank your athletes here.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        String[] medals = {"🥇", "🥈", "🥉"};
        String[] colors = {"#3fb950", "#58a6ff", "#d29922"};
        int i = 0;
        for (var e : agg.entrySet()) {
            if (i >= 3) break;
            card.getChildren().add(leaderRow(medals[i], e.getKey(),
                    e.getValue()[0] + " session(s)", colors[i]));
            i++;
        }
        return card;
    }

    private HBox leaderRow(String medal, String name, String stat, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;");

        Label m = new Label(medal);
        m.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(name, 15), PremiumUI.small(stat));

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px;");

        row.getChildren().addAll(m, info, PremiumUI.spacer(), dot);
        return row;
    }

    private VBox sportSplitCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Sports You Coach (live)", 20));

        ArrayList<String> sports = CoachStats.sportsCovered();
        if (sports.isEmpty()) {
            card.getChildren().add(PremiumUI.small("No sessions or slots yet."));
        } else {
            for (String s : sports) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8));
                row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d;"
                        + " -fx-background-radius: 10px; -fx-border-radius: 10px;");
                row.getChildren().addAll(new Label("🏅"), PremiumUI.title(s, 14), PremiumUI.spacer(),
                        PremiumUI.badge("ACTIVE", "#3fb950"));
                card.getChildren().add(row);
            }
        }
        return card;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Coach Dashboard");
        dashboard.setOnAction(e -> new CoachDashboardView().run());
        Button sessions = actionButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button earnings = actionButton("Earnings & Payouts");
        earnings.setOnAction(e -> new CoachEarningsView().run());
        Button kyc = actionButton("KYC Verification Form");
        kyc.setOnAction(e -> new CoachKYCFormView().run());

        card.getChildren().addAll(title, dashboard, sessions, earnings, kyc);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
