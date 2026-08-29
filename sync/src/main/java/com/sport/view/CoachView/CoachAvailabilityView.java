package com.sport.view.CoachView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class CoachAvailabilityView extends VBox implements Runnable {

    public CoachAvailabilityView() {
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
        left.getChildren().addAll(weekCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(primeTimeCard(), policyCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new CoachMainLayout("AVAILABILITY").run();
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
                PremiumUI.badge("AVAILABILITY CALENDAR", "#a371f7"),
                PremiumUI.badge("4 TRAINING DAYS", PremiumUI.BLUE),
                PremiumUI.badge("22 HOURS / WEEK", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Own your weekly windows", 32);
        Label subtitle = PremiumUI.subtitle(
                "Publish the hours you coach — players see open slots instantly on SportSync and bookings land straight into your session plan."
        );

        HBox actions = new HBox(12);
        Button sessions = PremiumUI.primaryButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button earnings = PremiumUI.ghostButton("Earnings & Payouts");
        earnings.setOnAction(e -> new CoachEarningsView().run());
        actions.getChildren().addAll(sessions, earnings);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("4", "Active training days", PremiumUI.BLUE),
                PremiumUI.statCard("22", "Coaching hours / week", PremiumUI.PURPLE),
                PremiumUI.statCard("14", "Open slots for players", PremiumUI.GREEN),
                PremiumUI.statCard("06–10 AM", "Peak demand window", PremiumUI.GOLD)
        );
        return row;
    }

    private VBox weekCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Weekly Training Windows", "Sessions →", () -> new CoachSessionsView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                dayRow("MONDAY", "High demand day — both batches running", true,
                        windowChip("06:00 – 10:00", "Morning batch", "#3fb950"),
                        windowChip("16:00 – 20:00", "Evening batch", "#58a6ff")),
                dayRow("TUESDAY", "Morning batch only", true,
                        windowChip("06:00 – 10:00", "Morning batch", "#3fb950")),
                dayRow("WEDNESDAY", "Evening batch only", true,
                        windowChip("16:00 – 20:00", "Evening batch", "#58a6ff")),
                dayRow("THURSDAY", "Slot requests handled case by case", false,
                        windowChip("By appointment", "Player requests", "#d29922")),
                dayRow("FRIDAY", "Recovery & session planning", false,
                        windowChip("REST / RECOVERY", "No coaching", "#8b949e")),
                dayRow("SATURDAY", "Weekend intensive — fills fastest", true,
                        windowChip("06:00 – 12:00", "Weekend intensive", "#3fb950")),
                dayRow("SUNDAY", "Recovery + video review slot", false,
                        windowChip("REST / RECOVERY", "1 video review", "#8b949e"))
        );

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox dayRow(String day, String note, boolean trainingDay, Region... chips) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = PremiumUI.title(day, 16);
        String accent = trainingDay ? "#a371f7" : "#8b949e";

        Label type = PremiumUI.badge(trainingDay ? "TRAINING DAY" : "LIGHT DAY", accent);

        top.getChildren().addAll(name, PremiumUI.spacer(), type);

        Label noteLabel = PremiumUI.small(note);

        HBox chipRow = new HBox(10);
        chipRow.getChildren().addAll(chips);

        row.getChildren().addAll(top, noteLabel, chipRow);
        return row;
    }

    private Region windowChip(String time, String label, String color) {
        HBox chip = new HBox(8);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setPadding(new Insets(10, 14, 10, 14));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: " + color + ";" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");

        VBox text = new VBox(2);
        Label t = PremiumUI.title(time, 14);
        Label l = PremiumUI.small(label);
        text.getChildren().addAll(t, l);

        chip.getChildren().addAll(dot, text);
        return chip;
    }

    private VBox primeTimeCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Prime Time Demand", 20);
        Label desc = PremiumUI.small("Where player bookings cluster this month.");

        card.getChildren().addAll(
                title, desc,
                demandRow("Monday morning", "HIGH demand", "#3fb950"),
                demandRow("Saturday morning", "HIGH demand", "#3fb950"),
                demandRow("Wednesday evening", "MEDIUM demand", "#d29922"),
                demandRow("Tuesday morning", "MEDIUM demand", "#d29922")
        );

        return card;
    }

    private HBox demandRow(String window, String demand, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label w = PremiumUI.title(window, 14);
        Label d = PremiumUI.badge(demand, color);

        row.getChildren().addAll(w, PremiumUI.spacer(), d);
        return row;
    }

    private VBox policyCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Booking Policy", 20);

        card.getChildren().addAll(
                title,
                policyRow("Slot length", "60 / 90 minutes"),
                policyRow("Cancellation", "Free up to 12h before slot"),
                policyRow("Batch cap", "16 athletes per session"),
                policyRow("Peak pricing", "+10% on weekend intensive")
        );

        return card;
    }

    private HBox policyRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Coach Dashboard");
        dashboard.setOnAction(e -> new CoachDashboardView().run());
        Button sessions = actionButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button students = actionButton("Student Progress");
        students.setOnAction(e -> new CoachStudentsView().run());

        card.getChildren().addAll(title, dashboard, sessions, students);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
