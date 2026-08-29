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
        left.setPrefWidth(770);
        left.getChildren().addAll(rosterCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(leadersCard(), milestonesCard(), quickActionsCard());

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

        Label session = PremiumUI.badge("COACH SESSION • " + AppSession.getDisplayName().toUpperCase(), "#a371f7");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("STUDENT PROGRESS", "#a371f7"),
                PremiumUI.badge("12 ATHLETES • 3 SQUADS", PremiumUI.BLUE),
                PremiumUI.badge("NEXT EVALS • OCT 12", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Every athlete, one scoreboard", 32);
        Label subtitle = PremiumUI.subtitle(
                "Attendance, skill milestones and squad progress for your full roster — measured week over week inside SportSync."
        );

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
                PremiumUI.statCard("12", "Athletes enrolled", PremiumUI.BLUE),
                PremiumUI.statCard("91%", "Avg attendance", PremiumUI.GREEN),
                PremiumUI.statCard("3", "Training squads", PremiumUI.PURPLE),
                PremiumUI.statCard("6", "Active milestones", PremiumUI.GOLD)
        );
        return row;
    }

    private VBox rosterCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Enrolled Athletes", "Sessions →", () -> new CoachSessionsView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                studentRow("SR", "Sneha Rane", "Football • Striker squad", 95, 81, "Finishing under pressure — Oct eval"),
                studentRow("IK", "Ishita Kulkarni", "Badminton • Intermediate", 92, 78, "State trials prep — Oct"),
                studentRow("KI", "Kavya Iyer", "Badminton • Beginner", 90, 52, "Consistent service clearing"),
                studentRow("AM", "Arjun Mehta", "Cricket • Fast bowling", 88, 64, "Yorker accuracy drills"),
                studentRow("RD", "Rohan Deshpande", "Football • Midfield squad", 84, 58, "Vision & switching play"),
                studentRow("AN", "Aditya Naik", "Cricket • Batting", 79, 47, "Spin reading — front foot")
        );

        Label more = PremiumUI.small("+ 6 more athletes in the full roster — tracked in weekly batch reviews.");

        card.getChildren().addAll(header, list, more);
        return card;
    }

    private VBox studentRow(String initials, String name, String squad, int attendance, int progress, String milestone) {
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
                "-fx-background-radius: 24px;"
        );

        VBox info = new VBox(5);
        Label title = PremiumUI.title(name, 17);
        Label meta = PremiumUI.small(squad);
        Label goal = PremiumUI.small("🎯 " + milestone);
        info.getChildren().addAll(title, meta, goal);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setPrefWidth(190);

        String attColor = attendance >= 90 ? "#3fb950" : (attendance >= 80 ? "#d29922" : "#f85149");
        Label attBadge = PremiumUI.badge(attendance + "% ATTENDANCE", attColor);

        HBox barTrack = new HBox();
        barTrack.setPrefHeight(8);
        barTrack.setMaxWidth(180);
        barTrack.setStyle("-fx-background-color: #21262d; -fx-background-radius: 8px;");

        Region barFill = new Region();
        barFill.setPrefWidth(Math.max(6, 180 * progress / 100.0));
        barFill.setStyle("-fx-background-color: #a371f7; -fx-background-radius: 8px;");
        barTrack.getChildren().add(barFill);

        Label progressLabel = PremiumUI.small("Skill progress " + progress + "%");

        right.getChildren().addAll(attBadge, barTrack, progressLabel);

        line.getChildren().addAll(avatar, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox leadersCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Attendance Leaders", 20);

        card.getChildren().addAll(
                title,
                leaderRow("🥇", "Sneha Rane", "95% attendance", "#3fb950"),
                leaderRow("🥈", "Ishita Kulkarni", "92% attendance", "#58a6ff"),
                leaderRow("🥉", "Kavya Iyer", "90% attendance", "#d29922")
        );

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
                "-fx-border-radius: 10px;"
        );

        Label m = new Label(medal);
        m.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(name, 15), PremiumUI.small(stat));

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px;");

        row.getChildren().addAll(m, info, PremiumUI.spacer(), dot);
        return row;
    }

    private VBox milestonesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Milestones This Month", 20);

        card.getChildren().addAll(
                title,
                milestoneRow("State trials shortlist", "Ishita cleared the district scrimmage review.", "#3fb950"),
                milestoneRow("First competitive match", "Kavya completed 6 beginner batches.", "#58a6ff"),
                milestoneRow("Speed benchmark", "Sneha hit 100m shuttle target time.", "#a371f7")
        );

        return card;
    }

    private VBox milestoneRow(String title, String desc, String color) {
        VBox row = new VBox(4);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label t = PremiumUI.title(title, 14);
        t.setStyle("-fx-text-fill: " + color + ";");
        Label d = PremiumUI.small(desc);

        row.getChildren().addAll(t, d);
        return row;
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
