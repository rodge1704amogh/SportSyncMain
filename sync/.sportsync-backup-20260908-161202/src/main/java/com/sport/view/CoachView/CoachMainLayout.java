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
import com.sport.view.Shared.LiveRefresh;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
    private Button btnMyKyc;
    private Button btnProfile;
    private Button btnHelp;
    private Button btnTournaments;
    private Button btnNotifications;
    private Button topBell;
    private LiveRefresh liveRefresh;
    private String currentPage = "DASHBOARD";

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
        Homepage.show(root);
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

        topBell = bellButton();
        liveRefresh = new LiveRefresh(this::rerenderCurrentPage);
        HBox.setMargin(liveRefresh.getNode(), new Insets(0, 0, 0, 18));

        bar.getChildren().addAll(
                sectionTitle,
                liveRefresh.getNode(),
                PremiumUI.spacer(),
                topBell,
                PremiumUI.badge("COACH • " + AppSession.getDisplayName().toUpperCase(), COACH_ACCENT),
                logoutButton()
        );
        return bar;
    }

    /** Bell with an unread count; opens the console notification center. */
    private Button bellButton() {
        Button bell = new Button();
        bell.setMnemonicParsing(false);
        styleBell(bell, NotificationDao.unreadCount("COACH", AppSession.getEmail()));
        bell.setOnAction(e -> select("NOTIFICATIONS"));
        return bell;
    }

    /** Re-reads the unread count (called by Refresh / Live re-renders). */
    private void refreshBell() {
        if (topBell != null) {
            styleBell(topBell, NotificationDao.unreadCount("COACH", AppSession.getEmail()));
        }
    }

    private static void styleBell(Button bell, int unread) {
        bell.setText(unread > 0 ? "🔔 " + unread : "🔔");
        bell.setStyle(
                "-fx-background-color: " + (unread > 0 ? "#3b2f1a" : "#21262d") + ";" +
                "-fx-text-fill: " + (unread > 0 ? "#f39c12" : "#c9d1d9") + ";" +
                "-fx-border-color: " + (unread > 0 ? "#f39c12" : "#30363d") + ";" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;");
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

        btnDashboard = navButton("🎮", "Dashboard", () -> select("DASHBOARD"));
        btnSessions = navButton("📅", "Session Center", () -> select("SESSIONS"));
        btnStudents = navButton("🧑‍🎓", "Student Progress", () -> select("STUDENTS"));
        btnAvailability = navButton("🕒", "Availability", () -> select("AVAILABILITY"));
        btnEarnings = navButton("💼", "Earnings & Payouts", () -> select("EARNINGS"));
        btnKyc = navButton("📝", "KYC Verification", () -> new CoachKYCFormView().run());
        btnMyKyc = navButton("🗂", "My KYC Form", () -> select("MYKYC"));
        btnProfile = navButton("👤", "My Profile", () -> new com.sport.view.Homepage.ProfileView().run());
        btnHelp = navButton("🎧", "Help & Support", () -> select("HELP"));
        btnTournaments = navButton("🏆", "Organize Tournament", () -> select("TOURNAMENTS"));
        btnNotifications = navButton("🔔", "Notifications", () -> select("NOTIFICATIONS"));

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
                btnDashboard, btnSessions, btnStudents, btnAvailability, btnEarnings, btnKyc, btnMyKyc, btnProfile, btnHelp, btnTournaments, btnNotifications,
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
            if (liveRefresh != null) {
                liveRefresh.stop();
            }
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

    /** Re-runs the current page's factory so it is rebuilt from fresh data (Refresh / Live). */
    private void rerenderCurrentPage() {
        refreshBell();
        select(currentPage);
    }

    private void select(String page) {
        currentPage = (page == null || page.trim().isEmpty()) ? "DASHBOARD" : page.trim().toUpperCase();
        if ("NOTIFICATIONS".equals(page)) {
            showPage(new ConsoleNotificationsView("COACH", this::refreshBell), btnNotifications, "Notifications");
        } else if ("TOURNAMENTS".equals(page)) {
            showPage(new TournamentOrganizerView("COACH"), btnTournaments, "Organize Tournament");
        } else if ("HELP".equals(page)) {
            showPage(new HelpSupportView("COACH"), btnHelp, "Help & Support");
        } else if ("MYKYC".equals(page) || "KYC".equals(page)) {
            showPage(new CoachProfileView(), btnMyKyc, "My KYC Form");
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
        // Same page being rebuilt (Refresh / Live)? Keep the reader's scroll position.
        double keepV = -1;
        if (title != null && title.equals(sectionTitle.getText())
                && !pageHolder.getChildren().isEmpty()
                && pageHolder.getChildren().get(0) instanceof ScrollPane) {
            keepV = ((ScrollPane) pageHolder.getChildren().get(0)).getVvalue();
        }
        sectionTitle.setText(title);

        ScrollPane scroll = PremiumUI.scroll(page);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        pageHolder.getChildren().setAll(scroll);
        markActive(active);

        if (keepV > 0) {
            final double v = keepV;
            scroll.setVvalue(v);
            javafx.application.Platform.runLater(() -> scroll.setVvalue(v));
        }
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
        left.setPrefWidth(760); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(todayCard(), leadersCard());

        VBox right = new VBox(20);
        right.setPrefWidth(380); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(nextSessionCard(), kycCard(), focusCard());

        PremiumUI.twoColumn(body, left, right);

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
            if (b.getStatus() != null && b.getStatus().toUpperCase().contains("CANCEL")) {
                continue; // cancelled sessions: no athletes, hours or earnings
            }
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
        ic.setStyle("-fx-background-color: #21262d; -fx-background-radius: 12px;");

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
