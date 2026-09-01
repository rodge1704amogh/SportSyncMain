package com.sport.view.BusinessView;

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
    private Button btnHelp;
    private Button btnTournaments;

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
                PremiumUI.badge("PARTNER • " + AppSession.getDisplayName().toUpperCase(), "#d29922"),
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

        Label brand = new Label("🏟 Partner Console");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        brand.setStyle("-fx-text-fill: #e6edf3;");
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
        btnHelp = navButton("🎧", "Help & Support", () -> showPage(new HelpSupportView("PARTNER"), btnHelp, "Help & Support"));
        btnTournaments = navButton("🏆", "Organize Tournament", () -> showPage(new TournamentOrganizerView("PARTNER"), btnTournaments, "Organize Tournament"));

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
                btnDashboard, btnVenues, btnBookings, btnSlots, btnPricing, btnRevenue, btnOnboarding, btnHelp, btnTournaments,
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
                PremiumUI.badge("PARTNER WORKSPACE", "#d29922"),
                PremiumUI.badge("3 LIVE VENUES", PremiumUI.GREEN),
                PremiumUI.badge("PUNE NETWORK", PremiumUI.BLUE)
        );

        Label title = PremiumUI.title("Welcome back, " + AppSession.getDisplayName(), 32);
        Label subtitle = PremiumUI.subtitle(
                "Your venues, booking pipeline, slot inventory, pricing and payouts — one console, zero clutter."
        );

        content.getChildren().addAll(badges, title, subtitle);

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard("3", "Venues live", PremiumUI.BLUE),
                PremiumUI.statCard("128", "Bookings this month", PremiumUI.GREEN),
                PremiumUI.statCard("₹1,84,500", "Revenue this month", PremiumUI.GOLD),
                PremiumUI.statCard("82%", "Peak slot utilization", PremiumUI.PURPLE),
                PremiumUI.statCard("4.7★", "Avg venue rating", PremiumUI.GREEN)
        );
        content.getChildren().add(stats);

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

    private VBox requestsCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Latest Booking Requests", "View all →", () -> new PartnerBookingsView().run());

        card.getChildren().addAll(
                header,
                requestRow("Aarav Patil", "Turf Arena Baner • Box Cricket • Sat 29 Aug, 07:00 PM", "₹1,350", "PENDING", "#d29922"),
                requestRow("Kunal Shah", "Greenfield Cricket Hub • Nets • Sun 30 Aug, 08:00 AM", "₹1,200", "PENDING", "#d29922"),
                requestRow("Sneha Rane", "Smash Point Kothrud • Court 3 • Fri 28 Aug, 07:30 PM", "₹400", "CONFIRMED", "#3fb950")
        );
        return card;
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

        card.getChildren().addAll(
                header,
                requestRow("Turf Arena Baner", "Football 7s • Box Cricket • ₹900/hr • 07 AM – 11 PM", "82%", "LIVE", "#3fb950"),
                requestRow("Smash Point Kothrud", "Badminton • 4 courts • ₹400/hr • 06 AM – 10 PM", "76%", "LIVE", "#3fb950"),
                requestRow("Greenfield Cricket Hub", "Cricket nets • Box cricket • ₹1,200/hr • 06 AM – 09 PM", "88%", "LIVE", "#3fb950")
        );
        return card;
    }

    private VBox revenueSnapshotCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Revenue Snapshot", 20);

        Label big = PremiumUI.title("₹1,84,500", 30);
        big.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label sub = PremiumUI.small("This month • 128 paid bookings");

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

        Label title = PremiumUI.title("Alerts", 20);

        card.getChildren().addAll(
                title,
                alertRow("9 requests awaiting confirmation", "#d29922"),
                alertRow("Weekend slots 92% full", "#3fb950"),
                alertRow("Payout Friday • ₹48,200 payable", "#58a6ff")
        );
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
