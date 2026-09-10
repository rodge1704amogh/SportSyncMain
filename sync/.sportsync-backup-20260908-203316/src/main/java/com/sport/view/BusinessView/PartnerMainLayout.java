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
    private Button btnMyApplication;
    private Button btnHelp;
    private Button btnTournaments;
    private Button btnNotifications;
    private Button topBell;
    private LiveRefresh liveRefresh;
    private String currentPage = "DASHBOARD";

    public PartnerMainLayout() {
        this("DASHBOARD");
    }

    public PartnerMainLayout(String page) {
        root.setStyle("-fx-background-color: " + PremiumUI.BG + ";");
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
                PremiumUI.badge("PARTNER • " + AppSession.getDisplayName().toUpperCase(), "#d29922"),
                logoutButton()
        );
        return bar;
    }

    /** Bell with an unread count; opens the console notification center. */
    private Button bellButton() {
        Button bell = new Button();
        bell.setMnemonicParsing(false);
        styleBell(bell, NotificationDao.unreadCount("PARTNER", AppSession.getEmail()));
        bell.setOnAction(e -> select("NOTIFICATIONS"));
        return bell;
    }

    /** Re-reads the unread count (called by Refresh / Live re-renders). */
    private void refreshBell() {
        if (topBell != null) {
            styleBell(topBell, NotificationDao.unreadCount("PARTNER", AppSession.getEmail()));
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

        Label brand = new Label("🏟 Partner Console");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        brand.setStyle("-fx-text-fill: #e6edf3;");
        VBox.setMargin(brand, new Insets(0, 0, 2, 8));

        Label tagline = PremiumUI.small("SportSync workspace");
        VBox.setMargin(tagline, new Insets(0, 0, 14, 8));

        btnDashboard = navButton("🎮", "Dashboard", () -> select("DASHBOARD"));
        btnVenues = navButton("📍", "Venue Manager", () -> select("VENUES"));
        btnBookings = navButton("📥", "Incoming Bookings", () -> select("BOOKINGS"));
        btnSlots = navButton("🕒", "Slots & Availability", () -> select("SLOTS"));
        btnPricing = navButton("💲", "Pricing Rules", () -> select("PRICING"));
        btnRevenue = navButton("💼", "Revenue & Payouts", () -> select("REVENUE"));
        btnOnboarding = navButton("➕", "Venue Onboarding", () -> new PartnerOnboardingView().run());
        btnMyApplication = navButton("🗂", "My Application (KYC)", () -> select("MYAPPLICATION"));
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
                btnDashboard, btnVenues, btnBookings, btnSlots, btnPricing, btnRevenue, btnOnboarding, btnMyApplication, btnHelp, btnTournaments, btnNotifications,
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
            showPage(new ConsoleNotificationsView("PARTNER", this::refreshBell), btnNotifications, "Notifications");
        } else if ("TOURNAMENTS".equals(page)) {
            showPage(new TournamentOrganizerView("PARTNER"), btnTournaments, "Organize Tournament");
        } else if ("HELP".equals(page)) {
            showPage(new HelpSupportView("PARTNER"), btnHelp, "Help & Support");
        } else if ("MYAPPLICATION".equals(page) || "KYC".equals(page)) {
            showPage(new PartnerProfileView(), btnMyApplication, "My Application");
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
        left.setPrefWidth(760); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(requestsCard(), portfolioCard());

        VBox right = new VBox(20);
        right.setPrefWidth(380); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(revenueSnapshotCard(), growthCard(), alertsCard());

        PremiumUI.twoColumn(body, left, right);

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
            boolean cancelled = b.getStatus() != null && b.getStatus().toUpperCase().contains("CANCEL");
            boolean isPaid = !cancelled && (ps == null || !ps.toLowerCase().contains("unpaid"));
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
        amt.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");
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
        big.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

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
                PartnerStats.mySlots().size() + " slot(s) published for players, " + PartnerStats.openSlotCount() + " still open", "#3fb950"));
        card.getChildren().add(alertRow(
                "Revenue collected ₹" + PartnerStats.revenue(), "#58a6ff"));

        return card;
    }

    private HBox alertRow(String text, String color) {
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
