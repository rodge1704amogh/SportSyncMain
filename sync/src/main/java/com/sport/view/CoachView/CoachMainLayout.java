package com.sport.view.CoachView;

import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.HomeView;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.CoachController.CoachStats;
import com.sport.controller.PlayerController.BookingController;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.ConsoleNotificationsView;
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
import javafx.scene.Cursor;
import javafx.scene.paint.Color;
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
    private Button btnMyKyc;
    private Button btnProfile;
    private Button btnHelp;
    private Button btnTournaments;
    private Button btnNotifications;
    private Button topBell;
    private Runnable currentSection;   // rebuilds the visible section with fresh data
    private static final String BELL_ROLE = "COACH";

    public CoachMainLayout() {
        this("DASHBOARD");
    }

    public CoachMainLayout(String page) {
        root.setBackground(bgFill(PremiumUI.BG, 0));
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
        Homepage.show(root);
        com.sport.view.Shared.WelcomeOverlay.playOnce(
                com.sport.view.Shared.AppSession.getRole(),
                com.sport.view.Shared.AppSession.getDisplayName());
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 28, 16, 28));
        bar.setBackground(bgFill("#0d1117", 0));
        bar.setBorder(stroke("#30363d", 0, 0, 0, 1, 0));

        sectionTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 19));
        sectionTitle.setTextFill(Color.web("#e6edf3"));

        topBell = bellButton();

        Button refresh = refreshButton();

        bar.getChildren().addAll(
                sectionTitle,
                PremiumUI.spacer(),
                refresh,
                topBell,
                PremiumUI.badge("COACH • " + AppSession.getDisplayName().toUpperCase(), COACH_ACCENT),
                logoutButton()
        );
        return bar;
    }

    /** Bell with an unread count; opens the console notification center. */
    private Button bellButton() {
        int unread = NotificationDao.unreadCount("COACH", AppSession.getEmail());
        Button bell = new Button(unread > 0 ? "🔔 " + unread : "🔔");
        bell.setMnemonicParsing(false);
        bell.setBackground(bgFill(unread > 0 ? "#3b2f1a" : "#21262d", 10));
        bell.setTextFill(Color.web(unread > 0 ? "#f39c12" : "#c9d1d9"));
        bell.setBorder(stroke(unread > 0 ? "#f39c12" : "#30363d", 10));
        bell.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        bell.setPadding(new Insets(8, 14, 8, 14));
        bell.setCursor(Cursor.HAND);
        bell.setOnAction(e -> {
            currentSection = () -> showPage(new ConsoleNotificationsView("COACH", this::refreshBell), btnNotifications, "Notifications");
            currentSection.run();
        });
        return bell;
    }

    private ScrollPane buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPrefWidth(250);
        sidebar.setPadding(new Insets(18, 12, 18, 12));
        sidebar.setBackground(bgFill("#0d1117", 0));
        sidebar.setBorder(stroke("#30363d", 0, 0, 1, 0, 0));

        Label brand = new Label("🎓 Coach Console");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        brand.setTextFill(Color.web("#e6edf3"));
        VBox.setMargin(brand, new Insets(0, 0, 2, 8));

        Label tagline = PremiumUI.small("SportSync workspace");
        VBox.setMargin(tagline, new Insets(0, 0, 14, 8));

        btnDashboard = navButton("🎮", "Dashboard", () -> showPage(overviewPage(), btnDashboard, "Dashboard"));
        btnSessions = navButton("📅", "Session Center", () -> showPage(new CoachSessionsView(), btnSessions, "Session Center"));
        btnStudents = navButton("🧑‍🎓", "Student Progress", () -> showPage(new CoachStudentsView(), btnStudents, "Student Progress"));
        btnAvailability = navButton("🕒", "Availability", () -> showPage(new CoachAvailabilityView(), btnAvailability, "Availability"));
        btnEarnings = navButton("💼", "Earnings & Payouts", () -> showPage(new CoachEarningsView(), btnEarnings, "Earnings & Payouts"));
        btnKyc = navButton("📝", "KYC Verification", () -> new CoachKYCFormView().run());
        btnMyKyc = navButton("🪪", "My KYC Form", () -> showPage(new CoachProfileView(), btnMyKyc, "My KYC Form"));
        btnProfile = navButton("👤", "My Profile", () -> new com.sport.view.Homepage.ProfileView().run());
        btnHelp = navButton("🎧", "Help & Support", () -> showPage(new HelpSupportView("COACH"), btnHelp, "Help & Support"));
        btnTournaments = navButton("🏆", "Organize Tournament", () -> showPage(new TournamentOrganizerView("COACH"), btnTournaments, "Organize Tournament"));
        btnNotifications = navButton("🔔", "Notifications", () -> showPage(new ConsoleNotificationsView("COACH", this::refreshBell), btnNotifications, "Notifications"));

        Region gap = new Region();
        VBox.setVgrow(gap, Priority.ALWAYS);

        VBox sessionCard = new VBox(5);
        sessionCard.setPadding(new Insets(12));
        sessionCard.setBackground(bgFill("#161b22", 10));
        sessionCard.setBorder(stroke("#30363d", 0));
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
                btnDashboard, btnSessions, btnStudents, btnAvailability, btnEarnings, btnKyc, btnProfile, btnHelp, btnTournaments, btnNotifications,
                gap, sessionCard, back, logoutSide
        );

        ScrollPane scroll = new ScrollPane(sidebar);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(266);
        scroll.setBackground(bgFill("#0d1117", 0));
        scroll.setBorder(stroke("#30363d", 0, 0, 1, 0, 0));
        return scroll;
    }

    private Button logoutButton() {
        Button button = new Button("🚪  Logout");
        button.setMnemonicParsing(false);
        button.setBackground(bgFill("#21262d", 10));
        button.setTextFill(Color.web("#f85149"));
        button.setBorder(stroke("#f85149", 10));
        button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        button.setPadding(new Insets(8, 14, 8, 14));
        button.setCursor(Cursor.HAND);
        button.setOnAction(e -> {
            AppSession.logout();
            new HomeView().run();
        });
        return button;
    }

    private Button navButton(String icon, String text, Runnable action) {
        Runnable tracked = () -> { currentSection = action; action.run(); };
        Button button = new Button(icon + "  " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMnemonicParsing(false);
        button.setOnAction(e -> tracked.run());
        navButtons.add(button);
        return button;
    }

    private Button sideAction(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMnemonicParsing(false);
        button.setBackground(bgFill("transparent", 10));
        button.setTextFill(Color.web("#8b949e"));
        button.setFont(Font.font("Segoe UI", 12));
        button.setPadding(new Insets(9, 14, 9, 14));
        button.setCursor(Cursor.HAND);
        return button;
    }

    private void select(String page) {
        if ("NOTIFICATIONS".equals(page)) {
            showPage(new ConsoleNotificationsView("COACH", this::refreshBell), btnNotifications, "Notifications");
        } else if ("TOURNAMENTS".equals(page)) {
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
        } else if ("MYKYC".equals(page)) {
            showPage(new CoachProfileView(), btnMyKyc, "My KYC Form");
        } else {
            showPage(overviewPage(), btnDashboard, "Dashboard");
        }
    }

    /**
     * Recompute the header bell's unread count and restyle it live. Called on
     * every navigation and by the notification page after marking read, so the
     * badge never lags the real unread count.
     */
    private void refreshBell() {
        if (topBell == null) {
            return;
        }
        int unread = NotificationDao.unreadCount(BELL_ROLE, AppSession.getEmail());
        topBell.setText(unread > 0 ? "🔔 " + unread : "🔔");
        topBell.setBackground(bgFill(unread > 0 ? "#3b2f1a" : "#21262d", 10));
        topBell.setTextFill(Color.web(unread > 0 ? "#f39c12" : "#c9d1d9"));
        topBell.setBorder(stroke(unread > 0 ? "#f39c12" : "#30363d", 10));
        topBell.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        topBell.setPadding(new Insets(8, 14, 8, 14));
        topBell.setCursor(Cursor.HAND);
    }

    /** Header button that rebuilds the current section with live data. */
    private Button refreshButton() {
        Button b = new Button("\u21bb  Refresh");
        b.setMnemonicParsing(false);
        b.setBackground(bgFill("#21262d", 10));
        b.setTextFill(Color.web("#58a6ff"));
        b.setBorder(stroke("#30363d", 10));
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        b.setPadding(new Insets(8, 14, 8, 14));
        b.setCursor(Cursor.HAND);
        b.setOnAction(e -> refreshCurrent());
        return b;
    }

    /** Rebuild whatever section is on screen so every stat re-queries live. */
    private void refreshCurrent() {
        if (currentSection == null) {
            currentSection = () -> showPage(overviewPage(), btnDashboard, "Dashboard");
        }
        refreshBell();
        currentSection.run();
        refreshBell();
    }

    private void showPage(Node page, Button active, String title) {
        sectionTitle.setText(title);

        ScrollPane scroll = PremiumUI.scroll(page);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        pageHolder.getChildren().setAll(scroll);
        markActive(active);
        refreshBell();
    }

    private void markActive(Button active) {
        for (Button button : navButtons) {
            boolean isActive = (button == active);
            button.setBackground(bgFill(isActive ? "#161b22" : "transparent", 10));
            button.setBorder(stroke(isActive ? "#30363d" : "transparent", 10));
            button.setTextFill(Color.web(isActive ? "#ffffff" : "#c9d1d9"));
            button.setFont(Font.font("Segoe UI", isActive ? FontWeight.BOLD : FontWeight.NORMAL, 13));
            button.setPadding(new Insets(8, 14, 8, 14));
            button.setCursor(Cursor.HAND);
            button.setFocusTraversable(false);
        }
    }

    private VBox overviewPage() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(28, 40, 40, 40));
        content.setBackground(bgFill(PremiumUI.BG, 0));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("COACH WORKSPACE", COACH_ACCENT),
                PremiumUI.badge("BOOKED SESSIONS • " + liveSessionCount(), PremiumUI.BLUE),
                PremiumUI.badge("PUNE NETWORK", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Welcome back, Coach " + AppSession.getDisplayName(), 32);
        Label subtitle = PremiumUI.subtitle(
                "Your squads, sessions, availability and payouts — one console, zero clutter. Everything below updates from your coaching workflow."
        );

        content.getChildren().addAll(badges, title, subtitle);

        content.getChildren().add(liveStatsRow());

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

    private int liveSessionCount() {
        try {
            ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentCoach();
            return mine == null ? 0 : mine.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Live stat cards computed from the coach's actual booked sessions. */
    private HBox liveStatsRow() {
        ArrayList<BookingModel> sessions = new ArrayList<>();
        try {
            ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentCoach();
            if (mine != null) {
                sessions = mine;
            }
        } catch (Exception e) {
            sessions = new ArrayList<>();
        }

        int sessionCount = sessions.size();
        int athletes = 0;
        int hours = 0;
        long earned = 0;
        int paid = 0;
        for (BookingModel b : sessions) {
            athletes += Math.max(1, b.getPlayerCount());
            hours += Math.max(1, b.getDurationHours());
            earned += b.getAmount();
            String ps = b.getPaymentStatus();
            if (ps == null || !ps.toLowerCase().contains("unpaid")) {
                paid++;
            }
        }

        String ratingLabel = CoachStats.ratingLabel();
        String ratingCard = ratingLabel.equals("New") ? "New" : ratingLabel + " ★";

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(sessionCount), "Booked sessions", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(athletes), "Athletes coached", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(hours), "Coaching hours", PremiumUI.PURPLE),
                PremiumUI.statCard("₹" + earned, "Session earnings", PremiumUI.GOLD),
                PremiumUI.statCard(ratingCard,
                        "Coach rating" + (sessionCount > 0 ? " • " + paid + " paid" : ""), PremiumUI.GREEN)
        );
        return stats;
    }

    /** The coach's real rating, or 0 when none yet (never a fabricated 4.8). */
    private double currentCoachRating() {
        try {
            String email = AppSession.getEmail();
            String name = AppSession.getDisplayName();
            for (CoachModel c : CoachController.getAllCoaches()) {
                if ((email != null && !email.isBlank() && email.equalsIgnoreCase(c.getEmail()))
                        || (name != null && !name.isBlank() && name.equalsIgnoreCase(c.getName()))) {
                    return c.getRating();
                }
            }
        } catch (Exception e) {
            // fall through to 0
        }
        return 0;
    }

    private VBox todayCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Recent Booked Sessions", "All sessions →", () -> new CoachSessionsView().run());

        VBox list = new VBox(12);
        ArrayList<BookingModel> mine = CoachStats.mySessions();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        int shown = 0;
        for (BookingModel b : mine) {
            if (shown >= 4) break;
            String who = b.getPlayerName() == null ? "Player" : b.getPlayerName();
            String meta = safe(b.getSport()) + " • " + safe(b.getBookingDate()) + " • " + safe(b.getTimeSlot());
            String reg = Math.max(1, b.getPlayerCount()) + " player(s)";
            list.getChildren().add(miniSession("🧑‍🏫", who, meta, reg, "#a371f7"));
            shown++;
        }

        if (shown == 0) {
            Label empty = PremiumUI.small("No session bookings yet. When a player books a session it appears here instantly.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private static String safe(String v) {
        return v == null || v.trim().isEmpty() ? "—" : v;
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
        ic.setBackground(bgFill("#21262d", 12));

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(name, 15), PremiumUI.small(meta));

        line.getChildren().addAll(ic, info, PremiumUI.spacer(), PremiumUI.badge(reg, color));
        row.getChildren().add(line);
        return row;
    }

    private VBox leadersCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Recent Athletes", "Student progress →", () -> new CoachStudentsView().run());

        ArrayList<BookingModel> mine = CoachStats.mySessions();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        VBox list = new VBox(8);
        int shown = 0;
        for (BookingModel b : mine) {
            if (shown >= 4) break;
            String who = b.getPlayerName() == null ? "Player" : b.getPlayerName();
            String stat = safe(b.getSport()) + " • " + Math.max(1, b.getPlayerCount()) + " booking(s)";
            list.getChildren().add(leaderRow("🧑‍🎓", who, stat, "#a371f7"));
            shown++;
        }
        if (shown == 0) {
            Label empty = PremiumUI.small("No athletes yet — they appear here as soon as they book.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private HBox leaderRow(String medal, String name, String stat, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setBackground(bgFill("#161b22", 10));
        row.setBorder(stroke("#30363d", 10));

        Label m = new Label(medal);
        m.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(name, 15), PremiumUI.small(stat));

        Label dot = new Label("●");
        dot.setTextFill(Color.web(color));
        dot.setFont(Font.font(14));

        row.getChildren().addAll(m, info, PremiumUI.spacer(), dot);
        return row;
    }

    private VBox nextSessionCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Latest Booked Session", 20);

        ArrayList<BookingModel> mine = CoachStats.mySessions();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        if (mine.isEmpty()) {
            Label empty = PremiumUI.subtitle("No sessions booked yet. Publish slots from Availability so players can book.");
            empty.setWrapText(true);

            Button open = PremiumUI.primaryButton("Manage Availability");
            open.setMaxWidth(Double.MAX_VALUE);
            open.setOnAction(e -> new CoachAvailabilityView().run());

            card.getChildren().addAll(title, empty, open);
            return card;
        }

        BookingModel b = mine.get(0);
        Label name = PremiumUI.title((b.getPlayerName() == null ? "Player" : b.getPlayerName())
                + " • " + safe(b.getSport()), 18);
        Label meta = PremiumUI.small(safe(b.getBookingDate()) + " • " + safe(b.getTimeSlot())
                + " • " + Math.max(1, b.getPlayerCount()) + " player(s)");
        Label status = PremiumUI.badge(
                (b.getPaymentStatus() == null ? "PAID" : b.getPaymentStatus().toUpperCase())
                        + " • ₹" + b.getAmount(), "#3fb950");

        Button open = PremiumUI.primaryButton("Open Session Center");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new CoachSessionsView().run());

        card.getChildren().addAll(title, name, meta, status, open);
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

        Label title = PremiumUI.title("Your Published Slots", 20);

        ArrayList<SlotModel> slots = CoachStats.mySlots();
        if (slots.isEmpty()) {
            Label empty = PremiumUI.subtitle("No slots published yet. Open availability to broadcast a slot to every player.");
            empty.setWrapText(true);
            Button add = PremiumUI.blueButton("Publish a Slot");
            add.setMaxWidth(Double.MAX_VALUE);
            add.setOnAction(e -> new CoachAvailabilityView().run());
            card.getChildren().addAll(title, empty, add);
            return card;
        }

        int shown = 0;
        for (SlotModel s : slots) {
            if (shown >= 3) break;
            String sport = s.getSport() == null || s.getSport().isBlank() ? "Coaching" : s.getSport();
            String desc = safe(s.getDate()) + " • " + safe(s.getTimeSlot()) + " • " + safe(s.getDuration());
            card.getChildren().add(focusRow(sport + " slot", desc, "#a371f7"));
            shown++;
        }
        if (slots.size() > shown) {
            card.getChildren().add(PremiumUI.small("+ " + (slots.size() - shown) + " more published slot(s)."));
        }
        return card;
    }

    private VBox focusRow(String titleText, String desc, String color) {
        VBox row = new VBox(3);
        row.setPadding(new Insets(10));
        row.setBackground(bgFill("#161b22", 10));
        row.setBorder(stroke("#30363d", 10));

        Label t = PremiumUI.title(titleText, 14);
        t.setTextFill(Color.web(color));
        row.getChildren().addAll(t, PremiumUI.small(desc));
        return row;
    }

    private static Background bgFill(String hex, double radius) {
        return new Background(new BackgroundFill(Color.web(hex), new CornerRadii(radius), Insets.EMPTY));
    }

    private static Border stroke(String hex, double radius) {
        return new Border(new BorderStroke(Color.web(hex), BorderStrokeStyle.SOLID,
                new CornerRadii(radius), BorderWidths.DEFAULT));
    }

    private static Border stroke(String hex, double radius, double top, double right, double bottom, double left) {
        return new Border(new BorderStroke(Color.web(hex), BorderStrokeStyle.SOLID,
                new CornerRadii(radius), new BorderWidths(top, right, bottom, left)));
    }

}
