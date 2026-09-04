package com.sport.view.BusinessView;

import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.HomeView;
import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.BusinessController.PartnerStats;
import com.sport.controller.PlayerController.BookingController;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.PlayerModel.BookingModel;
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

public class PartnerMainLayout implements Runnable {

    private final BorderPane root = new BorderPane();
    private final VBox pageHolder = new VBox();
    private final Label sectionTitle = new Label();
    private final ArrayList<Button> navButtons = new ArrayList<>();

    private Button btnDashboard;
    private Button btnVenues;
    private Button btnBookings;
    private Button btnSlots;
    private Button btnPricing;
    private Button btnRevenue;
    private Button btnOnboarding;
    private Button btnMyForm;
    private Button btnHelp;
    private Button btnTournaments;
    private Button btnNotifications;
    private Button topBell;
    private Runnable currentSection;   // rebuilds the visible section with fresh data
    private static final String BELL_ROLE = "PARTNER";

    public PartnerMainLayout() {
        this("DASHBOARD");
    }

    public PartnerMainLayout(String page) {
        root.setBackground(bgFill(PremiumUI.BG, 0));
        root.setLeft(buildSidebar());

        VBox center = new VBox();
        center.getChildren().addAll(buildTopBar(), pageHolder);
        root.setCenter(center);

        select(page);
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePartnerAccess()) {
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
                PremiumUI.badge("PARTNER • " + AppSession.getDisplayName().toUpperCase(), "#d29922"),
                logoutButton()
        );
        return bar;
    }

    /** Bell with an unread count; opens the console notification center. */
    private Button bellButton() {
        int unread = NotificationDao.unreadCount("PARTNER", AppSession.getEmail());
        Button bell = new Button(unread > 0 ? "🔔 " + unread : "🔔");
        bell.setMnemonicParsing(false);
        bell.setBackground(bgFill(unread > 0 ? "#3b2f1a" : "#21262d", 10));
        bell.setTextFill(Color.web(unread > 0 ? "#f39c12" : "#c9d1d9"));
        bell.setBorder(stroke(unread > 0 ? "#f39c12" : "#30363d", 10));
        bell.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        bell.setPadding(new Insets(8, 14, 8, 14));
        bell.setCursor(Cursor.HAND);
        bell.setOnAction(e -> {
            currentSection = () -> showPage(new ConsoleNotificationsView("PARTNER", this::refreshBell), btnNotifications, "Notifications");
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

        Label brand = new Label("🏟 Partner Console");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        brand.setTextFill(Color.web("#e6edf3"));
        VBox.setMargin(brand, new Insets(0, 0, 2, 8));

        Label tagline = PremiumUI.small("SportSync workspace");
        VBox.setMargin(tagline, new Insets(0, 0, 14, 8));

        btnDashboard = navButton("🎮", "Dashboard", () -> showPage(overviewPage(), btnDashboard, "Dashboard"));
        btnVenues = navButton("📍", "Venue Manager", () -> showPage(new PartnerVenuesView(), btnVenues, "Venue Manager"));
        btnBookings = navButton("📥", "Incoming Bookings", () -> showPage(new PartnerBookingsView(), btnBookings, "Incoming Bookings"));
        btnSlots = navButton("🕒", "Slots & Availability", () -> showPage(new PartnerSlotsView(), btnSlots, "Slots & Availability"));
        btnPricing = navButton("💲", "Pricing Rules", () -> showPage(new PartnerPricingView(), btnPricing, "Pricing Rules"));
        btnRevenue = navButton("💼", "Revenue & Payouts", () -> showPage(new PartnerRevenueView(), btnRevenue, "Revenue & Payouts"));
        btnOnboarding = navButton("➕", "Venue Onboarding", () -> new PartnerOnboardingView().run());
        btnMyForm = navButton("📋", "My Onboarding", () -> showPage(new PartnerProfileView(), btnMyForm, "My Onboarding"));
        btnHelp = navButton("🎧", "Help & Support", () -> showPage(new HelpSupportView("PARTNER"), btnHelp, "Help & Support"));
        btnTournaments = navButton("🏆", "Organize Tournament", () -> showPage(new TournamentOrganizerView("PARTNER"), btnTournaments, "Organize Tournament"));
        btnNotifications = navButton("🔔", "Notifications", () -> showPage(new ConsoleNotificationsView("PARTNER", this::refreshBell), btnNotifications, "Notifications"));

        Region gap = new Region();
        VBox.setVgrow(gap, Priority.ALWAYS);

        VBox sessionCard = new VBox(5);
        sessionCard.setPadding(new Insets(12));
        sessionCard.setBackground(bgFill("#161b22", 10));
        sessionCard.setBorder(stroke("#30363d", 0));
        Label name = PremiumUI.title(
                AppSession.getDisplayName().isBlank() ? "Partner" : AppSession.getDisplayName(), 15
        );
        Label email = PremiumUI.small(
                AppSession.getEmail().isBlank() ? "partner@sportsync.app" : AppSession.getEmail()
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
                btnDashboard, btnVenues, btnBookings, btnSlots, btnPricing, btnRevenue, btnOnboarding, btnHelp, btnTournaments, btnNotifications,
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
            showPage(new ConsoleNotificationsView("PARTNER", this::refreshBell), btnNotifications, "Notifications");
        } else if ("TOURNAMENTS".equals(page)) {
            showPage(new TournamentOrganizerView("PARTNER"), btnTournaments, "Organize Tournament");
        } else if ("HELP".equals(page)) {
            showPage(new HelpSupportView("PARTNER"), btnHelp, "Help & Support");
        } else if ("VENUES".equals(page)) {
            showPage(new PartnerVenuesView(), btnVenues, "Venue Manager");
        } else if ("BOOKINGS".equals(page)) {
            showPage(new PartnerBookingsView(), btnBookings, "Incoming Bookings");
        } else if ("SLOTS".equals(page)) {
            showPage(new PartnerSlotsView(), btnSlots, "Slots & Availability");
        } else if ("PRICING".equals(page)) {
            showPage(new PartnerPricingView(), btnPricing, "Pricing Rules");
        } else if ("REVENUE".equals(page)) {
            showPage(new PartnerRevenueView(), btnRevenue, "Revenue & Payouts");
        } else if ("MYFORM".equals(page)) {
            showPage(new PartnerProfileView(), btnMyForm, "My Onboarding");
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
        int liveVenues = PartnerStats.venueCount();
        badges.getChildren().addAll(
                PremiumUI.badge("PARTNER WORKSPACE", "#d29922"),
                PremiumUI.badge(liveVenues + (liveVenues == 1 ? " LIVE VENUE" : " LIVE VENUES"), PremiumUI.GREEN),
                PremiumUI.badge("PUNE NETWORK", PremiumUI.BLUE)
        );

        Label title = PremiumUI.title("Welcome back, " + AppSession.getDisplayName(), 32);
        Label subtitle = PremiumUI.subtitle(
                "Your venues, booking pipeline, slot inventory, pricing and payouts — one console, zero clutter."
        );

        content.getChildren().addAll(badges, title, subtitle);

        content.getChildren().add(partnerLiveStatsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(760);
        left.getChildren().addAll(requestsCard(), portfolioCard());

        VBox right = new VBox(20);
        right.setPrefWidth(380);
        right.getChildren().addAll(revenueSnapshotCard(), growthCard(), alertsCard());

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        return content;
    }

    /** Live partner stat cards computed from real bookings/businesses. */
    private HBox partnerLiveStatsRow() {
        ArrayList<BookingModel> bookings = new ArrayList<>();
        try {
            ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentPartner();
            if (mine != null) {
                bookings = mine;
            }
        } catch (Exception e) {
            bookings = new ArrayList<>();
        }

        // Venues live = businesses owned by the logged-in partner email.
        int venuesLive = 0;
        String email = AppSession.getEmail();
        try {
            for (BusinessModel b : BusinessController.getAllBusinesses()) {
                if (email != null && !email.isBlank() && b.getEmail() != null
                        && b.getEmail().equalsIgnoreCase(email.trim())) {
                    venuesLive++;
                }
            }
        } catch (Exception ignored) {
        }
        if (venuesLive == 0 && !bookings.isEmpty()) {
            // Fallback: at least the venues inferred from bookings.
            java.util.HashSet<String> names = new java.util.HashSet<>();
            for (BookingModel b : bookings) {
                if (b.getVenueName() != null) {
                    names.add(b.getVenueName().toLowerCase());
                }
            }
            venuesLive = Math.max(1, names.size());
        }

        long revenue = 0;
        int paid = 0;
        for (BookingModel b : bookings) {
            String ps = b.getPaymentStatus();
            boolean isPaid = ps == null || !ps.toLowerCase().contains("unpaid");
            revenue += isPaid ? b.getAmount() : 0;
            if (isPaid) {
                paid++;
            }
        }
        long avg = paid > 0 ? revenue / paid : 0;

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(venuesLive), "Venues live", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(bookings.size()), "Incoming bookings", PremiumUI.GREEN),
                PremiumUI.statCard("₹" + revenue, "Revenue collected", PremiumUI.GOLD),
                PremiumUI.statCard("₹" + avg, "Avg booking value", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(paid), "Paid bookings", PremiumUI.GREEN)
        );
        return stats;
    }

    private VBox requestsCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Latest Bookings", "View all →", () -> new PartnerBookingsView().run());

        ArrayList<BookingModel> mine = PartnerStats.myBookings();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small("No bookings yet. When players book your venues they appear here instantly.");
            empty.setWrapText(true);
            card.getChildren().addAll(header, empty);
            return card;
        }

        card.getChildren().add(header);
        int shown = 0;
        for (BookingModel b : mine) {
            if (shown >= 4) break;
            String who = b.getPlayerName() == null ? "Player" : b.getPlayerName();
            String detail = safe(b.getVenueName()) + " • " + safe(b.getSport())
                    + " • " + safe(b.getBookingDate()) + ", " + safe(b.getTimeSlot());
            boolean paid = b.getPaymentStatus() == null
                    || !b.getPaymentStatus().toLowerCase().contains("unpaid");
            card.getChildren().add(requestRow(who, detail,
                    "₹" + b.getAmount(), paid ? "CONFIRMED" : "PENDING",
                    paid ? "#3fb950" : "#d29922"));
            shown++;
        }
        return card;
    }

    private static String safe(String v) {
        return v == null || v.trim().isEmpty() ? "—" : v;
    }

    private VBox requestRow(String player, String detail, String amount, String status, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(player, 15), PremiumUI.small(detail));

        VBox right = new VBox(4);
        right.setAlignment(Pos.CENTER_RIGHT);
        Label amt = PremiumUI.title(amount, 15);
        amt.setWrapText(false);
        amt.setMinWidth(Region.USE_PREF_SIZE);
        amt.setTextFill(Color.web(PremiumUI.GREEN));
        right.getChildren().addAll(amt, PremiumUI.badge(status, color));

        line.getChildren().addAll(info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox portfolioCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Venue Portfolio", "Manage →", () -> new PartnerVenuesView().run());
        card.getChildren().add(header);

        ArrayList<BusinessModel> businesses = PartnerStats.myBusinesses();
        if (businesses.isEmpty()) {
            Label empty = PremiumUI.small("No venues live yet. Onboard a venue to get listed and start receiving bookings.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        for (BusinessModel bz : businesses) {
            String detail = bz.getVenueCount() + " listing(s)"
                    + " • " + (bz.getPhone() == null ? "—" : bz.getPhone());
            card.getChildren().add(requestRow(
                    bz.getBusinessName() == null ? "Venue" : bz.getBusinessName(),
                    detail, String.valueOf(bookingsForVenue(bz.getBusinessName())),
                    "BOOKINGS", "#3fb950"));
        }
        return card;
    }

    private int bookingsForVenue(String venueName) {
        if (venueName == null) {
            return 0;
        }
        int n = 0;
        for (BookingModel b : PartnerStats.myBookings()) {
            if (b.getVenueName() != null && b.getVenueName().equalsIgnoreCase(venueName.trim())) {
                n++;
            }
        }
        return n;
    }

    private VBox revenueSnapshotCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Revenue Snapshot", 20);

        Label big = PremiumUI.title("₹" + PartnerStats.revenue(), 30);
        big.setTextFill(Color.web(PremiumUI.GOLD));

        Label sub = PremiumUI.small(PartnerStats.paidCount() + " paid booking(s) • "
                + PartnerStats.bookingCount() + " total");

        Button open = PremiumUI.primaryButton("Open Revenue & Payouts");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new PartnerRevenueView().run());

        card.getChildren().addAll(title, big, sub, open);
        return card;
    }

    private VBox growthCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Grow Your Network", 20);
        Label desc = PremiumUI.subtitle(
                "Onboard a new venue — the SportSync admin team reviews it in the Verification desk and takes it live."
        );

        Button open = PremiumUI.blueButton("Start Venue Onboarding");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new PartnerOnboardingView().run());

        card.getChildren().addAll(title, desc, open);
        return card;
    }

    private VBox alertsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Live Activity", 20);
        card.getChildren().add(title);

        card.getChildren().add(alertRow(
                PartnerStats.pendingCount() + " booking(s) awaiting payment", "#d29922"));
        card.getChildren().add(alertRow(
                PartnerStats.openSlotCount() + " slot(s) published for players", "#3fb950"));
        card.getChildren().add(alertRow(
                "Revenue collected ₹" + PartnerStats.revenue(), "#58a6ff"));

        return card;
    }

    private HBox alertRow(String text, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setBackground(bgFill("#161b22", 10));
        row.setBorder(stroke("#30363d", 10));

        Label dot = new Label("●");
        dot.setTextFill(Color.web(color));
        dot.setFont(Font.font(13));
        Label t = PremiumUI.small(text);

        row.getChildren().addAll(dot, t);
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
