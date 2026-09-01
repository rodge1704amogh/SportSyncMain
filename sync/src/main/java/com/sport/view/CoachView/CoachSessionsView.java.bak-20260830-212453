package com.sport.view.CoachView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachSessionsView extends VBox implements Runnable {

    public CoachSessionsView() {
        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().addAll(weekSessionsCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(todayFocusCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new CoachMainLayout("SESSIONS").run();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Coach Dashboard");
        back.setOnAction(e -> new CoachDashboardView().run());

        Label session = PremiumUI.badge("COACH SESSION • " + AppSession.getDisplayName().toUpperCase(), "#a371f7");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("SESSION COMMAND CENTER", "#a371f7"),
                PremiumUI.badge("THIS WEEK • 7 SESSIONS", PremiumUI.BLUE),
                PremiumUI.badge("PUNE NETWORK", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Run your week like a pro", 32);
        Label subtitle = PremiumUI.subtitle(
                "Track every training batch, venue, registration count and session status from one command center — synced with your SportSync coaching calendar."
        );

        HBox actions = new HBox(12);
        Button schedule = PremiumUI.primaryButton("Manage Availability");
        schedule.setOnAction(e -> new CoachAvailabilityView().run());
        Button roster = PremiumUI.blueButton("Student Progress");
        roster.setOnAction(e -> new CoachStudentsView().run());
        actions.getChildren().addAll(schedule, roster);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("7", "Sessions this week", PremiumUI.BLUE),
                PremiumUI.statCard("12", "Registered athletes", PremiumUI.GREEN),
                PremiumUI.statCard("55", "Athlete-sessions", PremiumUI.PURPLE),
                PremiumUI.statCard("78%", "Avg batch fill rate", PremiumUI.GOLD),
                PremiumUI.statCard("₹750", "Avg per session", PremiumUI.GREEN)
        );
        return row;
    }

    private VBox weekSessionsCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("This Week's Sessions", "Availability →", () -> new CoachAvailabilityView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                sessionRow("🏸", "Badminton Smash & Agility", "Smash Point Court 2", "Mon • 07:00 AM – 08:30 AM", 6, 8, "CONFIRMED", "#3fb950"),
                sessionRow("🏏", "Morning Cricket Nets", "Greenfield Practice Nets", "Tue • 06:00 AM – 07:30 AM", 9, 12, "OPEN", "#d29922"),
                sessionRow("⚽", "Evening Football Drill", "Greenfield Field 1", "Wed • 05:30 PM – 07:00 PM", 12, 16, "CONFIRMED", "#3fb950"),
                sessionRow("⚽", "Striker Finishing Clinic", "Turf Arena Baner", "Thu • 07:30 PM – 08:30 PM", 5, 10, "OPEN", "#d29922"),
                sessionRow("🏸", "Speed & Agility Ladder", "Smash Point Court 1", "Fri • 06:00 PM – 07:00 PM", 8, 8, "FULL", "#58a6ff"),
                sessionRow("🏏", "Weekend Warrior Batch", "Turf Arena Baner", "Sat • 08:00 AM – 10:00 AM", 14, 16, "CONFIRMED", "#3fb950"),
                sessionRow("🎥", "One-on-one Video Review", "Online • SportSync Meet", "Sun • 09:00 PM – 09:45 PM", 1, 1, "CONFIRMED", "#3fb950")
        );

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox sessionRow(String icon, String name, String venue, String time, int reg, int cap, String status, String statusColor) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setPrefSize(48, 48);
        iconLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        iconLabel.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 14px;"
        );

        VBox info = new VBox(5);
        Label title = PremiumUI.title(name, 17);
        Label meta = PremiumUI.small(venue + " • " + time);
        Label registered = PremiumUI.small("Registered: " + reg + " / " + cap + " athletes");
        info.getChildren().addAll(title, meta, registered);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);

        Label statusBadge = PremiumUI.badge(status, statusColor);
        Label fill = PremiumUI.badge((reg * 100 / cap) + "% FULL", "#8b949e");

        Button openRoster = PremiumUI.ghostButton("Roster");
        openRoster.setOnAction(e -> new CoachStudentsView().run());

        right.getChildren().addAll(statusBadge, fill, openRoster);

        line.getChildren().addAll(iconLabel, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox todayFocusCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Next Up Today", 20);

        Label venue = PremiumUI.title("Evening Football Drill", 18);
        Label meta = PremiumUI.small("Greenfield Field 1 • 05:30 PM – 07:00 PM");
        Label status = PremiumUI.badge("CONFIRMED • 12 / 16 REGISTERED", "#3fb950");

        Label plan = PremiumUI.subtitle("Planned focus: pressing triggers, third-man runs and finishing under fatigue.");

        card.getChildren().addAll(title, venue, meta, status, plan);
        return card;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Coach Dashboard");
        dashboard.setOnAction(e -> new CoachDashboardView().run());
        Button students = actionButton("Student Progress");
        students.setOnAction(e -> new CoachStudentsView().run());
        Button availability = actionButton("Availability Calendar");
        availability.setOnAction(e -> new CoachAvailabilityView().run());
        Button earnings = actionButton("Earnings & Payouts");
        earnings.setOnAction(e -> new CoachEarningsView().run());
        Button kyc = actionButton("KYC Verification Form");
        kyc.setOnAction(e -> new CoachKYCFormView().run());

        card.getChildren().addAll(title, dashboard, students, availability, earnings, kyc);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
