package com.sport.view.AdminView;

import com.sport.controller.AdminController.AdminController;
import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.PlayerController.PlayerController;
import com.sport.controller.SlotController.SlotController;
import com.sport.controller.SupportController.SupportController;
import com.sport.controller.TournamentController.TournamentController;
import com.sport.controller.VerificationController.VerificationController;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.model.SupportModel.SupportModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.HomeView;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.ConsoleNotificationsView;
import com.sport.view.Shared.LiveRefresh;
import com.sport.view.Shared.AuthGuard;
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
import java.util.function.Supplier;

public class AdminMainLayout extends BorderPane implements Runnable {

    private static final String ADMIN_ACCENT = "#3fb950";

    private final VBox pageHolder = new VBox();
    private final Label sectionTitle = new Label();
    private final ArrayList<Button> navButtons = new ArrayList<>();

    private Button btnOverview;
    private Button btnUsers;
    private Button btnListings;
    private Button btnBookings;
    private Button btnAnalytics;
    private Button btnSupport;
    private Button btnVerify;
    private Button btnTournaments;
    private Button btnNotifications;
    private Button topBell;
    private LiveRefresh liveRefresh;
    private String currentPage = "OVERVIEW";

    public AdminMainLayout() {
        this("OVERVIEW");
    }

    public AdminMainLayout(String page) {
        // Light looked-up text color so default labels, table cells and placeholders
        // stay readable on the dark admin theme (pure JavaFX, no stylesheet).
        setStyle("-fx-background-color: " + PremiumUI.BG + ";"
                + " -fx-text-background-color: #e6edf3;"
                + " -fx-text-fill: #e6edf3;");
        setLeft(buildSidebar());

        VBox center = new VBox();
        center.getChildren().addAll(buildTopBar(), pageHolder);
        setCenter(center);

        select(page);
    }

    @Override
    public void run() {
        if (!AuthGuard.requireAdminAccess()) {
            return;
        }
        Homepage.show(this);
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
                PremiumUI.badge("ADMIN • " + AppSession.getDisplayName().toUpperCase(), ADMIN_ACCENT),
                logoutButton()
        );
        return bar;
    }

    /** Bell with an unread count; opens the admin notification center. */
    private Button bellButton() {
        Button bell = new Button();
        bell.setMnemonicParsing(false);
        styleBell(bell, NotificationDao.unreadCount("ADMIN", AppSession.getEmail()));
        bell.setOnAction(e -> select("NOTIFICATIONS"));
        return bell;
    }

    /** Re-reads the unread count (called by Refresh / Live re-renders and by the feed). */
    private void refreshBell() {
        if (topBell != null) {
            styleBell(topBell, NotificationDao.unreadCount("ADMIN", AppSession.getEmail()));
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
                "-fx-cursor: hand;"
        );
    }

    /** Re-runs the current page's factory so it is rebuilt from fresh data (Refresh / Live). */
    private void rerenderCurrentPage() {
        refreshBell();
        select(currentPage);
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

        Label brand = new Label("🛡 Admin Console");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        brand.setStyle("-fx-text-fill: #e6edf3;");
        VBox.setMargin(brand, new Insets(0, 0, 2, 8));

        Label tagline = PremiumUI.small("Control room");
        VBox.setMargin(tagline, new Insets(0, 0, 14, 8));

        btnOverview = navButton("🎮", "Overview", () -> select("OVERVIEW"));
        btnUsers = navButton("👥", "Users & Roles", () -> select("USERS"));
        btnListings = navButton("🏟", "Listings Approval", () -> select("LISTINGS"));
        btnBookings = navButton("📅", "Bookings & Payments", () -> select("BOOKINGS"));
        btnAnalytics = navButton("📈", "Platform Analytics", () -> select("ANALYTICS"));
        btnSupport = navButton("🎧", "Support Requests", () -> select("SUPPORT"));
        btnVerify = navButton("🛡", "Verification Desk", () -> select("VERIFY"));
        btnTournaments = navButton("🏆", "Tournaments", () -> select("TOURNAMENTS"));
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
                AppSession.getDisplayName().isBlank() ? "Admin" : AppSession.getDisplayName(), 15
        );
        Label email = PremiumUI.small(
                AppSession.getEmail().isBlank() ? "admin@sportsync.com" : AppSession.getEmail()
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
                btnOverview, btnUsers, btnListings, btnBookings, btnAnalytics, btnSupport, btnVerify, btnTournaments, btnNotifications,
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

    private void select(String page) {
        currentPage = (page == null || page.trim().isEmpty()) ? "OVERVIEW" : page.trim().toUpperCase();
        page = currentPage;
        if ("NOTIFICATIONS".equals(page)) {
            showPage(new ConsoleNotificationsView("ADMIN", this::refreshBell), btnNotifications, "Notifications");
        } else if ("USERS".equals(page)) {
            showPage(new UsersAndRolesView(), btnUsers, "Users & Roles");
        } else if ("LISTINGS".equals(page)) {
            showPage(new ListingsApprovalView(), btnListings, "Listings Approval");
        } else if ("BOOKINGS".equals(page)) {
            showPage(new BookingsAndPaymentsView(), btnBookings, "Bookings & Payments");
        } else if ("ANALYTICS".equals(page)) {
            showPage(new PlatformAnalyticsView(), btnAnalytics, "Platform Analytics");
        } else if ("SUPPORT".equals(page)) {
            showPage(new SupportRequestsView(), btnSupport, "Support Requests");
        } else if ("VERIFY".equals(page)) {
            showPage(new VerificationDeskView(), btnVerify, "Verification Desk");
        } else if ("TOURNAMENTS".equals(page)) {
            showPage(new TournamentOversightView(), btnTournaments, "Tournaments");
        } else {
            showPage(overviewPage(), btnOverview, "Overview");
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

    private int safeCount(Supplier<Integer> counter) {
        try {
            return counter.get();
        } catch (Exception e) {
            return 0;
        }
    }

    private ArrayList<BookingModel> liveBookings() {
        try {
            return com.sport.util.Recency.newestFirst(BookingController.getAllBookings(), BookingModel::getBookedAt);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private VBox overviewPage() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(28, 40, 40, 40));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        int players = safeCount(() -> PlayerController.getAllPlayers().size());
        int coaches = safeCount(() -> CoachController.getAllCoaches().size());
        int partners = safeCount(() -> BusinessController.getAllBusinesses().size());
        int admins = safeCount(() -> AdminController.getAllAdmins().size());

        ArrayList<BookingModel> bookings = liveBookings();

        int paidCount = 0;
        int revenue = 0;
        for (BookingModel booking : bookings) {
            if (booking.getStatus() != null && booking.getStatus().toUpperCase().contains("CANCEL")) {
                continue; // refunded - not revenue
            }
            if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                paidCount++;
                revenue += booking.getAmount();
            }
        }

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("ADMIN CONTROL ROOM", ADMIN_ACCENT),
                PremiumUI.badge("LIVE FIRESTORE DATA", PremiumUI.BLUE),
                PremiumUI.badge("PUNE NETWORK", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Welcome back, " + AppSession.getDisplayName(), 32);
        Label subtitle = PremiumUI.subtitle(
                "The whole SportSync network in one control room — accounts, listings, bookings, analytics, support and verification, all live."
        );

        content.getChildren().addAll(badges, title, subtitle);

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(players), "Players", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(coaches), "Coaches", "#a371f7"),
                PremiumUI.statCard(String.valueOf(partners), "Venue partners", "#d29922"),
                PremiumUI.statCard(String.valueOf(bookings.size()), "Total bookings", PremiumUI.GREEN),
                PremiumUI.statCard("₹" + revenue, "Collected (" + paidCount + " paid)", PremiumUI.GOLD)
        );
        content.getChildren().add(stats);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(760); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(bookingFeedCard(bookings), accountsCard(players, coaches, partners, admins));

        VBox right = new VBox(20);
        right.setPrefWidth(380); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(activityCard(), verifyCard(), supportCard(), healthCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        return content;
    }

    private VBox bookingFeedCard(ArrayList<BookingModel> bookings) {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Live Booking Feed", "All bookings →", () ->
                select("BOOKINGS"));

        VBox list = new VBox(12);

        if (bookings.isEmpty()) {
            Label empty = PremiumUI.subtitle("No bookings in the system yet — the feed fills up as players book venues.");
            list.getChildren().add(empty);
        } else {
            int shown = 0;
            for (BookingModel booking : bookings) {
                list.getChildren().add(bookingRow(booking));
                shown++;
                if (shown >= 5) {
                    break;
                }
            }
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox bookingRow(BookingModel booking) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(3);
        Label venue = PremiumUI.title(
                booking.getVenueName() == null ? "Venue" : booking.getVenueName(), 15
        );
        Label meta = PremiumUI.small(
                (booking.getPlayerName() == null ? "Player" : booking.getPlayerName())
                        + " • " + booking.getBookingDate() + " • " + booking.getTimeSlot()
        );
        info.getChildren().addAll(venue, meta);

        VBox right = new VBox(4);
        right.setAlignment(Pos.CENTER_RIGHT);

        Label amount = PremiumUI.title("₹" + booking.getAmount(), 15);
        amount.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        String payment = booking.getPaymentStatus() == null ? "PENDING" : booking.getPaymentStatus().toUpperCase();
        String paymentColor = "PAID".equals(payment) ? "#3fb950" : ("FAILED".equals(payment) ? "#f85149" : "#d29922");
        right.getChildren().addAll(amount, PremiumUI.badge(payment, paymentColor));

        line.getChildren().addAll(info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox accountsCard(int players, int coaches, int partners, int admins) {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Accounts On Platform", "Manage users →", () ->
                select("USERS"));

        card.getChildren().addAll(
                header,
                accountRow("Players", players, "#58a6ff"),
                accountRow("Coaches", coaches, "#a371f7"),
                accountRow("Venue partners", partners, "#d29922"),
                accountRow("Admins", admins, "#3fb950")
        );
        return card;
    }

    private HBox accountRow(String label, int count, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");

        Label name = PremiumUI.title(label, 14);

        row.getChildren().addAll(dot, name, PremiumUI.spacer(), PremiumUI.badge(String.valueOf(count), color));
        return row;
    }

    /** Live, cross-role activity feed: bookings, published slots, tickets, verifications. */
    private VBox activityCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Live Network Activity", 20));

        ArrayList<BookingModel> bookings = liveBookings();
        ArrayList<SlotModel> slots = com.sport.util.Recency.newestFirst(safeList(() -> SlotController.getAllSlots()), SlotModel::getAddedAt);
        ArrayList<TournamentModel> tournaments = com.sport.util.Recency.newestFirst(safeList(() -> TournamentController.getAllTournaments()), TournamentModel::getCreatedAt);
        ArrayList<SupportModel> tickets = com.sport.util.Recency.newestFirst(safeList(() -> SupportController.getAllTickets()), SupportModel::getCreatedAt);
        ArrayList<VerificationModel> verifications = com.sport.util.Recency.newestFirst(safeList(() -> VerificationController.getAllRequests()), VerificationModel::getSubmittedAt);

        int shown = 0;

        // Latest bookings (player activity)
        for (BookingModel b : bookings) {
            if (shown >= 8) break;
            String who = b.getPlayerName() == null ? "Player" : b.getPlayerName();
            card.getChildren().add(activityRow(
                    "₹" + b.getAmount() + " • " + who,
                    "booked " + (b.getVenueName() == null ? "a slot" : b.getVenueName()),
                    "#3fb950"));
            shown++;
        }

        // Published slots (partner / coach activity)
        for (SlotModel s : slots) {
            if (shown >= 8) break;
            String actor = s.getProviderName() == null
                    ? (SlotController.COACH.equalsIgnoreCase(s.getProviderType()) ? "Coach" : "Partner")
                    : s.getProviderName();
            String label = SlotController.COACH.equalsIgnoreCase(s.getProviderType()) ? "Coach" : "Partner";
            card.getChildren().add(activityRow(
                    label + " • " + actor,
                    "opened slot " + safe(s.getDate()) + " " + safe(s.getTimeSlot()),
                    SlotController.COACH.equalsIgnoreCase(s.getProviderType()) ? "#a371f7" : "#d29922"));
            shown++;
        }

        // Newly organized tournaments (any role)
        for (TournamentModel tr : tournaments) {
            if (shown >= 8) break;
            String role = tr.getOrganizerRole() == null ? "ORGANIZER" : tr.getOrganizerRole().toUpperCase();
            String actor = tr.getOrganizerName() == null ? role : tr.getOrganizerName();
            card.getChildren().add(activityRow(
                    "🏆 " + role + " • " + actor,
                    "organized " + safe(tr.getName()) + " • " + safe(tr.getSport())
                            + " • " + safe(tr.getDate()) + " at " + safe(tr.getVenue()),
                    "#8957e5"));
            shown++;
        }

        // Support tickets
        for (SupportModel t : tickets) {
            if (shown >= 8) break;
            card.getChildren().add(activityRow(
                    "Support • " + (t.getUserName() == null ? "User" : t.getUserName()),
                    safe(t.getCategory()) + (t.getStatus() == null ? "" : " (" + t.getStatus() + ")"),
                    "#58a6ff"));
            shown++;
        }

        // Verification requests
        for (VerificationModel v : verifications) {
            if (shown >= 8) break;
            card.getChildren().add(activityRow(
                    "Verification • " + (v.getName() == null ? "Applicant" : v.getName()),
                    safe(v.getType()) + (v.getStatus() == null ? "" : " (" + v.getStatus() + ")"),
                    "#f39c12"));
            shown++;
        }

        if (shown == 0) {
            Label empty = PremiumUI.subtitle("No network activity yet - this feed updates live as players, partners and coaches act.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
        }

        return card;
    }

    private HBox activityRow(String title, String detail, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(9, 10, 9, 10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;");

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");

        VBox text = new VBox(2);
        Label t = PremiumUI.title(title, 13);
        t.setWrapText(true);
        Label d = PremiumUI.small(detail);
        d.setWrapText(true);
        text.getChildren().addAll(t, d);

        row.getChildren().addAll(dot, text);
        return row;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private <T> ArrayList<T> safeList(java.util.function.Supplier<ArrayList<T>> supplier) {
        try {
            ArrayList<T> result = supplier.get();
            return result == null ? new ArrayList<>() : result;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private VBox verifyCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Verification Desk", 20);
        Label desc = PremiumUI.subtitle(
                "Coach KYC and partner onboarding applications land here — open one to review the full submitted form before approving."
        );

        Button open = PremiumUI.primaryButton("Review Applications");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> select("VERIFY"));

        card.getChildren().addAll(title, desc, open);
        return card;
    }

    private VBox supportCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Support Queue", 20);
        Label desc = PremiumUI.subtitle(
                "Player-raised tickets with priority chips — resolve or escalate, straight from the console."
        );

        Button open = PremiumUI.blueButton("Open Support Requests");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> select("SUPPORT"));

        card.getChildren().addAll(title, desc, open);
        return card;
    }

    private VBox healthCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("System Health", 20);

        boolean cloud = false;
        try {
            cloud = FirebaseService.isAvailable();
        } catch (Exception ignored) {
            cloud = false;
        }

        String cloudText = cloud ? "Firestore connected" : "Offline mode — in-memory data";
        String cloudColor = cloud ? "#3fb950" : "#d29922";

        // Real counts derived from live data (not hardcoded figures).
        long users = PlayerController.getAllPlayers().size()
                + CoachController.getAllCoaches().size()
                + BusinessController.getAllBusinesses().size();
        long openSupport = 0;
        try {
            openSupport = SupportController.getAllTickets().stream()
                    .filter(t -> t.getStatus() != null && t.getStatus().toLowerCase().contains("open"))
                    .count();
        } catch (Exception ignored) {
        }

        card.getChildren().addAll(
                title,
                healthRow(cloudText, cloudColor),
                healthRow(users + " registered users on platform", "#3fb950"),
                healthRow(BookingController.getAllBookings().size() + " total bookings in pipeline", "#58a6ff"),
                healthRow(openSupport + " open support ticket(s)", openSupport > 0 ? "#d29922" : "#3fb950")
        );
        return card;
    }

    private HBox healthRow(String text, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
        Label t = PremiumUI.small(text);

        row.getChildren().addAll(dot, t);
        return row;
    }
}
