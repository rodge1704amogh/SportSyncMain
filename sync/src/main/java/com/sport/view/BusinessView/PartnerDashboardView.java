package com.sport.view.BusinessView;

import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.DemoState;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PartnerDashboardView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePartnerAccess()) {
            return;
        }

        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        content.getChildren().add(topActions());
        content.getChildren().add(heroSection());
        content.getChildren().add(metricsSection());
        content.getChildren().add(verificationPanel());

        HBox body = new HBox(20);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(760);
        left.getChildren().addAll(recentBookingsSection(), slotHeatmapSection());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(quickActionsSection(), revenueSection(), venueHealthSection());

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private HBox topActions() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button logout = PremiumUI.ghostButton("← Logout / Back to Partner Login");
        logout.setOnAction(e -> {
            AppSession.logout();
            new PartnerLoginView().run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label session = PremiumUI.badge("SIGNED IN • " + AppSession.getDisplayName(), PremiumUI.PURPLE);

        row.getChildren().addAll(logout, spacer, session);
        return row;
    }

    private VBox heroSection() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(12);
        text.setPrefWidth(760);

        Label badge = PremiumUI.badge("PARTNER COMMAND CENTER", PremiumUI.PURPLE);
        Label title = PremiumUI.title("Your venue business, synchronized.", 34);
        Label subtitle = PremiumUI.subtitle(
                "Manage venues, bookings, pricing, slots, revenue, verification status and payout insights from one premium partner dashboard."
        );

        HBox chips = new HBox(10);
        chips.getChildren().addAll(
                PremiumUI.badge(DemoState.partnerApproved ? "VENUE LIVE" : DemoState.partnerSubmitted ? "PENDING ADMIN REVIEW" : "ONBOARDING REQUIRED", DemoState.partnerApproved ? PremiumUI.GREEN : PremiumUI.GOLD),
                PremiumUI.badge("PUNE SPORTS NETWORK", PremiumUI.BLUE),
                PremiumUI.badge("INSTANT BOOKING READY", PremiumUI.GREEN)
        );

        text.getChildren().addAll(badge, title, subtitle, chips);

        VBox panel = PremiumUI.card();
        panel.setPrefWidth(330);

        Label panelTitle = PremiumUI.title("Today’s Business", 20);
        Label panelSub = PremiumUI.subtitle("18 bookings, 68% occupancy and ₹18,400 revenue projected today.");

        Button openBookings = PremiumUI.primaryButton("Open Bookings");
        openBookings.setOnAction(e -> new PartnerBookingsView().run());

        panel.getChildren().addAll(panelTitle, panelSub, openBookings);

        row.getChildren().addAll(text, PremiumUI.spacer(), panel);
        hero.getChildren().add(row);

        return hero;
    }

    private HBox metricsSection() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("₹18.4K", "Today revenue", PremiumUI.GREEN),
                PremiumUI.statCard("68%", "Occupancy", PremiumUI.BLUE),
                PremiumUI.statCard("18", "Today bookings", PremiumUI.PURPLE),
                PremiumUI.statCard("₹3.01L", "Monthly revenue", PremiumUI.GOLD),
                PremiumUI.statCard(DemoState.partnerApproved ? "Live" : "Review", "Venue status", DemoState.partnerApproved ? PremiumUI.GREEN : PremiumUI.GOLD)
        );
        return row;
    }

    private VBox verificationPanel() {
        VBox card = PremiumUI.glassCard();

        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(8);

        Label title = PremiumUI.title("Partner & Venue Verification", 22);

        String status;
        String badgeText;
        String color;

        if (DemoState.partnerApproved) {
            status = "Your venue is verified and visible to players. Booking and revenue tools are fully unlocked.";
            badgeText = "VERIFIED LIVE VENUE";
            color = PremiumUI.GREEN;
        } else if (DemoState.partnerSubmitted) {
            status = "Your venue onboarding request is submitted and waiting for Admin verification.";
            badgeText = "PENDING ADMIN REVIEW";
            color = PremiumUI.GOLD;
        } else {
            status = "Submit business, venue and pricing information before your listing can go live.";
            badgeText = "ONBOARDING REQUIRED";
            color = PremiumUI.GOLD;
        }

        text.getChildren().addAll(PremiumUI.badge(badgeText, color), title, PremiumUI.subtitle(status));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button action = DemoState.partnerApproved ? PremiumUI.ghostButton("Manage Venue") : PremiumUI.primaryButton("Start / Update Onboarding");
        action.setOnAction(e -> new PartnerOnboardingView().run());

        row.getChildren().addAll(text, spacer, action);
        card.getChildren().add(row);
        return card;
    }

    private VBox quickActionsSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Partner Tools", 20);

        Button onboarding = actionButton("Venue Onboarding", () -> new PartnerOnboardingView().run());
        Button venues = actionButton("Venue Manager", () -> new PartnerVenuesView().run());
        Button bookings = actionButton("Incoming Bookings", () -> new PartnerBookingsView().run());
        Button slots = actionButton("Slots & Availability", () -> new PartnerSlotsView().run());
        Button pricing = actionButton("Pricing Rules", () -> new PartnerPricingView().run());
        Button revenue = actionButton("Revenue & Payouts", () -> new PartnerRevenueView().run());

        card.getChildren().addAll(title, onboarding, venues, bookings, slots, pricing, revenue);
        return card;
    }

    private VBox recentBookingsSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Recent Booking Requests", "View all →", () -> new PartnerBookingsView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                bookingRow("SS-8241KD", "Aarav Sharma", "Turf Arena Baner", "7:00 PM - 8:00 PM", "₹1,125", "PAID", PremiumUI.GREEN),
                bookingRow("SS-8107PB", "Priya Nair", "SmashPoint Court 3", "6:00 AM - 7:00 AM", "₹400", "PAID", PremiumUI.GREEN),
                bookingRow("SS-7719CR", "Rahul Patil", "Greenfield Cricket Net 2", "8:00 PM - 9:00 PM", "₹1,200", "PENDING", PremiumUI.GOLD),
                bookingRow("SS-9272VK", "Kabir Joshi", "Turf Arena Baner", "9:00 PM - 10:00 PM", "₹1,125", "REQUESTED", PremiumUI.BLUE)
        );

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox slotHeatmapSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Live Slot Heatmap", "Manage slots →", () -> new PartnerSlotsView().run());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        String[][] slots = {
                {"06 AM", "OPEN", PremiumUI.GREEN},
                {"07 AM", "BOOKED", PremiumUI.BLUE},
                {"08 AM", "OPEN", PremiumUI.GREEN},
                {"05 PM", "FAST", PremiumUI.GOLD},
                {"06 PM", "BOOKED", PremiumUI.BLUE},
                {"07 PM", "BOOKED", PremiumUI.BLUE},
                {"08 PM", "FAST", PremiumUI.GOLD},
                {"09 PM", "OPEN", PremiumUI.GREEN}
        };

        for (int i = 0; i < slots.length; i++) {
            grid.add(slotCell(slots[i][0], slots[i][1], slots[i][2]), i % 4, i / 4);
        }

        card.getChildren().addAll(header, grid);
        return card;
    }

    private VBox revenueSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Revenue Insight", 20);
        Label note = PremiumUI.subtitle("Peak hour pricing has increased average booking value by 14%.");

        Label value = PremiumUI.title("₹3,01,000", 30);
        value.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        HBox split = new HBox(10);
        split.getChildren().addAll(
                miniStat("Gross", "₹3.01L"),
                miniStat("Payout", "₹2.74L"),
                miniStat("Fees", "₹27K")
        );

        Button open = PremiumUI.primaryButton("Open Revenue");
        open.setOnAction(e -> new PartnerRevenueView().run());

        card.getChildren().addAll(title, note, value, split, open);
        return card;
    }

    private VBox venueHealthSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Venue Health", 20);

        card.getChildren().addAll(
                title,
                healthRow("Listing quality", "92%", PremiumUI.GREEN),
                healthRow("Response speed", "Fast", PremiumUI.BLUE),
                healthRow("Customer rating", "4.8★", PremiumUI.GOLD),
                healthRow("Verification", DemoState.partnerApproved ? "Verified" : "Pending", DemoState.partnerApproved ? PremiumUI.GREEN : PremiumUI.GOLD)
        );

        return card;
    }

    private VBox bookingRow(String id, String player, String venue, String time, String amount, String status, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(5);
        Label title = PremiumUI.title(id + " • " + player, 16);
        Label meta = PremiumUI.small(venue + " • " + time);

        text.getChildren().addAll(title, meta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox right = new VBox(5);
        right.setAlignment(Pos.CENTER_RIGHT);

        Label amt = PremiumUI.title(amount, 18);
        amt.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        Label st = PremiumUI.badge(status, color);

        right.getChildren().addAll(amt, st);

        line.getChildren().addAll(text, spacer, right);
        row.getChildren().add(line);
        return row;
    }

    private VBox slotCell(String time, String status, String color) {
        VBox cell = new VBox(5);
        cell.setPrefWidth(160);
        cell.setPadding(new Insets(14));
        cell.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        Label t = PremiumUI.title(time, 17);
        Label s = PremiumUI.badge(status, color);

        cell.getChildren().addAll(t, s);
        return cell;
    }

    private HBox healthRow(String key, String value, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.badge(value, color);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox miniStat(String key, String value) {
        VBox box = new VBox(3);
        box.setPrefWidth(95);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 10px; -fx-border-radius: 10px;");

        Label v = PremiumUI.title(value, 15);
        Label k = PremiumUI.small(key);

        box.getChildren().addAll(v, k);
        return box;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }
}
