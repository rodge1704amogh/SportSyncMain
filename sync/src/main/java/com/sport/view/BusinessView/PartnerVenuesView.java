package com.sport.view.BusinessView;

import com.sport.controller.BusinessController.PartnerStats;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;

import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PartnerVenuesView extends VBox implements Runnable {

    public PartnerVenuesView() {
        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(venuesCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(addVenueCard(), venueHealthCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new PartnerMainLayout("VENUES").run();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Partner Dashboard");
        back.setOnAction(e -> new PartnerDashboardView().run());

        Label session = PremiumUI.badge("PARTNER SESSION • " + AppSession.getDisplayName().toUpperCase(), "#d29922");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("VENUE MANAGER", "#d29922"),
                PremiumUI.badge(PartnerStats.venueCount() + (PartnerStats.venueCount() == 1 ? " VENUE" : " VENUES")
                        + " \u2022 " + PartnerStats.mySlots().size() + " PUBLISHED HOURS", PremiumUI.BLUE),
                PremiumUI.badge(PartnerStats.venueCount() > 0 ? "ALL LISTINGS LIVE" : "NO LISTING YET",
                        PartnerStats.venueCount() > 0 ? PremiumUI.GREEN : PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Your venues, studio-grade control", 32);
        Label subtitle = PremiumUI.subtitle(
                "Hours, surfaces, pricing status and player demand for every property — the same listings players discover on SportSync."
        );

        HBox actions = new HBox(12);
        Button bookings = PremiumUI.primaryButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        Button slots = PremiumUI.blueButton("Manage Slots");
        slots.setOnAction(e -> new PartnerSlotsView().run());
        actions.getChildren().addAll(bookings, slots);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(PartnerStats.venueCount()), "Live venues", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(PartnerStats.bookingCount()), "Total bookings", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(PartnerStats.openSlotCount()), "Open slots", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(PartnerStats.totalPlayers()), "Players hosted", PremiumUI.GOLD)
        );
        return row;
    }

    private VBox venuesCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Your Listings", "Bookings →", () -> new PartnerBookingsView().run());

        VBox list = new VBox(12);

        ArrayList<BusinessModel> businesses = PartnerStats.myBusinesses();
        if (businesses.isEmpty()) {
            Label empty = PremiumUI.small("No venues live yet. Onboard a venue below - admin verification takes it live.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (BusinessModel bz : businesses) {
                String name = bz.getBusinessName() == null ? "Venue" : bz.getBusinessName();
                int bookings = bookingsFor(name);
                list.getChildren().add(venueRow("📍", name,
                        bz.getVenueCount() + " listing(s) • owner " + safe(bz.getOwnerName()),
                        bookings + " booking(s)",
                        safe(bz.getPhone()),
                        bookings + " BOOKINGS", "LIVE"));
            }
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private int bookingsFor(String venueName) {
        int n = 0;
        for (BookingModel b : PartnerStats.myBookings()) {
            if (b.getVenueName() != null && b.getVenueName().equalsIgnoreCase(venueName.trim())) {
                n++;
            }
        }
        return n;
    }

    private static String safe(String v) {
        return v == null || v.trim().isEmpty() ? "—" : v;
    }

    private VBox venueRow(String icon, String name, String sports, String price, String hours, String util, String status) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setPrefSize(48, 48);
        iconLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        iconLabel.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 14px;"
        );

        VBox info = new VBox(5);
        Label title = PremiumUI.title(name, 17);
        Label meta = PremiumUI.small(sports + " • " + hours);
        Label priceLabel = PremiumUI.small("Rate card: " + price);
        info.getChildren().addAll(title, meta, priceLabel);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);

        right.getChildren().addAll(
                PremiumUI.badge(status, "#3fb950"),
                PremiumUI.badge(util, "#8b949e")
        );

        HBox actions = new HBox(8);
        Button manageSlots = PremiumUI.ghostButton("Slots");
        manageSlots.setOnAction(e -> new PartnerSlotsView().run());
        Button managePricing = PremiumUI.ghostButton("Pricing");
        managePricing.setOnAction(e -> new PartnerPricingView().run());
        actions.getChildren().addAll(manageSlots, managePricing);

        right.getChildren().add(actions);

        line.getChildren().addAll(iconLabel, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox addVenueCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Add A New Venue", 20);
        Label desc = PremiumUI.subtitle(
                "Turf, court or nets — submit the listing once and SportSync admin verifies it before it goes live to players."
        );

        Button open = PremiumUI.primaryButton("Start Venue Onboarding");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new PartnerOnboardingView().run());

        card.getChildren().addAll(title, desc, open);
        return card;
    }

    private VBox venueHealthCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Venue Snapshot", 20);

        card.getChildren().addAll(
                title,
                healthRow("Venues live", String.valueOf(PartnerStats.venueCount()), "#3fb950"),
                healthRow("Total bookings", String.valueOf(PartnerStats.bookingCount()), "#3fb950"),
                healthRow("Collected revenue", "₹" + PartnerStats.revenue(), "#3fb950"),
                healthRow("Open slots", String.valueOf(PartnerStats.openSlotCount()), "#d29922")
        );

        return card;
    }

    private HBox healthRow(String key, String value, String color) {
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

        VBox info = new VBox(3);
        info.getChildren().addAll(PremiumUI.title(key, 14), PremiumUI.small(value));

        row.getChildren().addAll(dot, info);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Partner Dashboard");
        dashboard.setOnAction(e -> new PartnerDashboardView().run());
        Button bookings = actionButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        Button slots = actionButton("Slots & Availability");
        slots.setOnAction(e -> new PartnerSlotsView().run());
        Button revenue = actionButton("Revenue & Payouts");
        revenue.setOnAction(e -> new PartnerRevenueView().run());

        card.getChildren().addAll(title, dashboard, bookings, slots, revenue);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
