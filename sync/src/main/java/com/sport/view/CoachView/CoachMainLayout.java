package com.sport.view.CoachView;

import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.HomeView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.HelpSupportView;
import com.sport.view.Shared.TournamentOrganizerView;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class CoachMainLayout implements Runnable {

    private static final String COACH_ACCENT = "#a371f7";

    private final BorderPane root = new BorderPane();
    private final VBox pageHolder = new VBox();
    private final Label sectionTitle = new Label();
    private final ArrayList<Button> navButtons = new ArrayList<>();

    private Button btnDashboard;
    private Button btnSessions;
    private Button btnStudents;
    private Button btnAvailability;
    private Button btnEarnings;
    private Button btnKyc;
    private Button btnHelp;
    private Button btnTournaments;

    public CoachMainLayout() {
        this("DASHBOARD");
    }

    public CoachMainLayout(String page) {
        root.setStyle("-fx-background-color: " + PremiumUI.BG + ";");
        root.setLeft(buildSidebar());

        VBox center = new VBox();
        center.getChildren().addAll(buildTopBar(), pageHolder);
        root.setCenter(center);

        select(page);
    }

    @Override
    public void run() {
        if (!AuthGuard.requireCoachAccess()) {
            return;
        }
        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 28, 16, 28));
        bar.setStyle(
                "-fx-background-color: #0d1117;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 0 0 1 0;"
        );

        sectionTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 19));
        sectionTitle.setStyle("-fx-text-fill: #e6edf3;");

        bar.getChildren().addAll(
                sectionTitle,
                PremiumUI.spacer(),
                PremiumUI.badge("COACH • " + AppSession.getDisplayName().toUpperCase(), COACH_ACCENT),
                logoutButton()
        );
        return bar;
    }

    private ScrollPane buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(250);
        sidebar.setPadding(new Insets(18, 12, 18, 12));
        sidebar.setStyle(
                "-fx-background-color: #0d1117;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 0 1 0 0;"
        );

        Label brand = new Label("🎓 Coach Console");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        brand.setStyle("-fx-text-fill: #e6edf3;");
        VBox.setMargin(brand, new Insets(0, 0, 2, 8));

        Label tagline = PremiumUI.small("SportSync workspace");
        VBox.setMargin(tagline, new Insets(0, 0, 14, 8));

        btnDashboard = navButton("🎮", "Dashboard", () -> showPage(overviewPage(), btnDashboard, "Dashboard"));
        btnSessions = navButton("📅", "Session Center", () -> showPage(new CoachSessionsView(), btnSessions, "Session Center"));
        btnStudents = navButton("🧑‍🎓", "Student Progress", () -> showPage(new CoachStudentsView(), btnStudents, "Student Progress"));
        btnAvailability = navButton("🕒", "Availability", () -> showPage(new CoachAvailabilityView(), btnAvailability, "Availability"));
        btnEarnings = navButton("💼", "Earnings & Payouts", () -> showPage(new CoachEarningsView(), btnEarnings, "Earnings & Payouts"));
        btnKyc = navButton("📝", "KYC Verification", () -> new CoachKYCFormView().run());
        btnHelp = navButton("🎧", "Help & Support", () -> showPage(new HelpSupportView("COACH"), btnHelp, "Help & Support"));
        btnTournaments = navButton("🏆", "Organize Tournament", () -> showPage(new TournamentOrganizerView("COACH"), btnTournaments, "Organize Tournament"));

        Region gap = new Region();
        VBox.setVgrow(gap, Priority.ALWAYS);

        VBox sessionCard = new VBox(5);
        sessionCard.setPadding(new Insets(12));
        sessionCard.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;"
        );
        Label name = PremiumUI.title(
                AppSession.getDisplayName().isBlank() ? "Coach" : AppSession.getDisplayName(), 15
        );
        Label email = PremiumUI.small(
                AppSession.getEmail().isBlank() ? "coach@sportsync.app" : AppSession.getEmail()
        );
        sessionCard.getChildren().addAll(PremiumUI.badge("LOGGED IN", "#3fb950"), name, email);

        Button back = sideAction("🏠  Back to SportSync");
        back.setOnAction(e -> new HomeView().run());

        VBox.setMargin(back, new Insets(10, 0, 0, 0));

        Button logoutSide = logoutButton();
        logoutSide.setMaxWidth(Double.MAX_VALUE);
        logoutSide.setAlignment(Pos.CENTER_LEFT);
        logoutSide.setMnemonicParsing(false);
        VBox.setMargin(logoutSide, new Insets(6, 0, 0, 0));

        sidebar.getChildren().addAll(
                brand, tagline,
                btnDashboard, btnSessions, btnStudents, btnAvailability, btnEarnings, btnKyc, btnHelp, btnTournaments,
                gap, sessionCard, back, logoutSide
        );

        ScrollPane scroll = new ScrollPane(sidebar);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefWidth(266);
        scroll.setStyle(
                "-fx-background: #0d1117;" +
                "-fx-background-color: #0d1117;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 0 1 0 0;"
        );
        return scroll;
    }

    private Button logoutButton() {
        Button button = new Button("🚪  Logout");
        button.setMnemonicParsing(false);
        button.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: #f85149;" +
                "-fx-border-color: #f85149;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        button.setOnAction(e -> {
            AppSession.logout();
            new HomeView().run();
        });
        return button;
    }

    private Button navButton(String icon, String text, Runnable action) {
        Button button = new Button(icon + "  " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMnemonicParsing(false);
        button.setOnAction(e -> action.run());
        navButtons.add(button);
        return button;
    }

    private Button sideAction(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMnemonicParsing(false);
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #8b949e;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 9 14;" +
                "-fx-background-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private void select(String page) {
        if ("TOURNAMENTS".equals(page)) {
            showPage(new TournamentOrganizerView("COACH"), btnTournaments, "Organize Tournament");
        } else if ("HELP".equals(page)) {
            showPage(new HelpSupportView("COACH"), btnHelp, "Help & Support");
        } else if ("SESSIONS".equals(page)) {
            showPage(new CoachSessionsView(), btnSessions, "Session Center");
        } else if ("STUDENTS".equals(page)) {
            showPage(new CoachStudentsView(), btnStudents, "Student Progress");
        } else if ("AVAILABILITY".equals(page)) {
            showPage(new CoachAvailabilityView(), btnAvailability, "Availability");
        } else if ("EARNINGS".equals(page)) {
            showPage(new CoachEarningsView(), btnEarnings, "Earnings & Payouts");
        } else {
            showPage(overviewPage(), btnDashboard, "Dashboard");
        }
    }

    private void showPage(Node page, Button active, String title) {
        sectionTitle.setText(title);

        ScrollPane scroll = PremiumUI.scroll(page);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        pageHolder.getChildren().setAll(scroll);
        markActive(active);
    }

    private void markActive(Button active) {
        for (Button button : navButtons) {
            boolean isActive = (button == active);
            button.setStyle(
                    "-fx-background-color: " + (isActive ? "#161b22" : "transparent") + ";" +
                    (isActive ? "-fx-border-color: #30363d; -fx-border-radius: 10px;" : "") +
                    "-fx-text-fill: " + (isActive ? "#ffffff" : "#8b949e") + ";" +
                    "-fx-font-family: 'Segoe UI';" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: " + (isActive ? "bold" : "normal") + ";" +
                    "-fx-padding: 10 14;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-cursor: hand;"
            );
        }
    }

    private VBox overviewPage() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(28, 40, 40, 40));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("COACH WORKSPACE", COACH_ACCENT),
                PremiumUI.badge("THIS WEEK • 7 SESSIONS", PremiumUI.BLUE),
                PremiumUI.badge("PUNE NETWORK", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Welcome back, Coach " + AppSession.getDisplayName(), 32);
        Label subtitle = PremiumUI.subtitle(
                "Your squads, sessions, availability and payouts — one console, zero clutter. Everything below updates from your coaching workflow."
        );

        content.getChildren().addAll(badges, title, subtitle);

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard("7", "Sessions this week", PremiumUI.BLUE),
                PremiumUI.statCard("12", "Athletes enrolled", PremiumUI.GREEN),
                PremiumUI.statCard("22", "Coaching hours", PremiumUI.PURPLE),
                PremiumUI.statCard("₹4,800", "Earned this month", PremiumUI.GOLD),
                PremiumUI.statCard("91%", "Avg attendance", PremiumUI.GREEN)
        );
        content.getChildren().add(stats);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(760);
        left.getChildren().addAll(todayCard(), leadersCard());

        VBox right = new VBox(20);
        right.setPrefWidth(380);
        right.getChildren().addAll(nextSessionCard(), kycCard(), focusCard());

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        return content;
    }

    private VBox todayCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Today's Sessions", "Full week →", () -> new CoachSessionsView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                miniSession("🏸", "Badminton Smash & Agility", "Smash Point Court 2 • 07:00 AM", "6 / 8", "#3fb950"),
                miniSession("⚽", "Evening Football Drill", "Greenfield Field 1 • 05:30 PM", "12 / 16", "#3fb950"),
                miniSession("🎥", "Video Review • 1-on-1", "Online • 09:00 PM", "1 / 1", "#58a6ff")
        );

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox miniSession(String icon, String name, String meta, String reg, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        Label ic = new Label(icon);
        ic.setAlignment(Pos.CENTER);
        ic.setPrefSize(42, 42);
        ic.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        ic.setStyle("-fx-background-color: #21262d; -fx-background-radius: 12px;");

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(name, 15), PremiumUI.small(meta));

        line.getChildren().addAll(ic, info, PremiumUI.spacer(), PremiumUI.badge(reg, color));
        row.getChildren().add(line);
        return row;
    }

    private VBox leadersCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Attendance Leaders", "All athletes →", () -> new CoachStudentsView().run());

        card.getChildren().addAll(
                header,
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

    private VBox nextSessionCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Next Session", 20);

        Label name = PremiumUI.title("Evening Football Drill", 18);
        Label meta = PremiumUI.small("Greenfield Field 1 • 05:30 PM – 07:00 PM");
        Label status = PremiumUI.badge("CONFIRMED • 12 / 16 REGISTERED", "#3fb950");

        Label plan = PremiumUI.subtitle("Planned focus: pressing triggers, third-man runs and finishing under fatigue.");

        Button open = PremiumUI.primaryButton("Open Session Center");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new CoachSessionsView().run());

        card.getChildren().addAll(title, name, meta, status, plan, open);
        return card;
    }

    private VBox kycCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("KYC Verification", 20);
        Label desc = PremiumUI.subtitle(
                "Submit your coaching KYC once — the SportSync admin team reviews it in the Verification desk and approves your profile."
        );

        Button open = PremiumUI.blueButton("Open KYC Form");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new CoachKYCFormView().run());

        card.getChildren().addAll(title, desc, open);
        return card;
    }

    private VBox focusCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("This Week's Focus", 20);

        card.getChildren().addAll(
                title,
                focusRow("State trials prep", "Ishita • scrimmages on Tue & Sat", "#a371f7"),
                focusRow("Finishing block", "Striker squad • Wed & Sat", "#3fb950"),
                focusRow("Recovery week", "Friday mobility + Sunday video review", "#d29922")
        );
        return card;
    }

    private VBox focusRow(String titleText, String desc, String color) {
        VBox row = new VBox(3);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label t = PremiumUI.title(titleText, 14);
        t.setStyle("-fx-text-fill: " + color + ";");
        row.getChildren().addAll(t, PremiumUI.small(desc));
        return row;
    }
}
