package com.sport.view.BusinessView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class PartnerSlotsView extends VBox implements Runnable {

    public PartnerSlotsView() {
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
        left.getChildren().addAll(heatCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(peakCard(), rulesCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new PartnerMainLayout("SLOTS").run();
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
                PremiumUI.badge("SLOTS & AVAILABILITY", "#d29922"),
                PremiumUI.badge("54 SLOTS / DAY", PremiumUI.BLUE),
                PremiumUI.badge("82% PEAK UTILIZATION", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Publish hours, fill the calendar", 32);
        Label subtitle = PremiumUI.subtitle(
                "Open hours feed straight into player search — the heatmap below shows where demand is hot and where you can push promos."
        );

        HBox actions = new HBox(12);
        Button pricing = PremiumUI.primaryButton("Adjust Pricing Rules");
        pricing.setOnAction(e -> new PartnerPricingView().run());
        Button bookings = PremiumUI.ghostButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        actions.getChildren().addAll(pricing, bookings);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("54", "Slots published daily", PremiumUI.BLUE),
                PremiumUI.statCard("14", "Open slots right now", PremiumUI.GREEN),
                PremiumUI.statCard("82%", "Peak utilization", PremiumUI.PURPLE),
                PremiumUI.statCard("64%", "Overall utilization", PremiumUI.GOLD)
        );
        return row;
    }

    private VBox heatCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Today's Slot Heatmap", "Bookings →", () -> new PartnerBookingsView().run());

        HBox legend = new HBox(10);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setPadding(new Insets(2, 14, 6, 14));
        legend.getChildren().addAll(
                legendChip("FULL", "#58a6ff"),
                legendChip("HIGH", "#3fb950"),
                legendChip("MEDIUM", "#d29922"),
                legendChip("OPEN", "#8b949e")
        );

        VBox list = new VBox(12);
        list.getChildren().addAll(
                venueSlots("⚽ Turf Arena Baner",
                        slotChip("06–09", "OPEN", "#8b949e"),
                        slotChip("09–12", "MEDIUM", "#d29922"),
                        slotChip("12–15", "OPEN", "#8b949e"),
                        slotChip("15–18", "MEDIUM", "#d29922"),
                        slotChip("18–21", "FULL", "#58a6ff"),
                        slotChip("21–23", "HIGH", "#3fb950")),
                venueSlots("🏸 Smash Point Kothrud",
                        slotChip("06–08", "FULL", "#58a6ff"),
                        slotChip("08–11", "HIGH", "#3fb950"),
                        slotChip("11–16", "OPEN", "#8b949e"),
                        slotChip("16–19", "MEDIUM", "#d29922"),
                        slotChip("19–22", "HIGH", "#3fb950")),
                venueSlots("🏏 Greenfield Cricket Hub",
                        slotChip("06–09", "HIGH", "#3fb950"),
                        slotChip("09–12", "MEDIUM", "#d29922"),
                        slotChip("12–16", "OPEN", "#8b949e"),
                        slotChip("16–21", "FULL", "#58a6ff"))
        );

        card.getChildren().addAll(header, legend, list);
        return card;
    }

    private VBox venueSlots(String venue, Region... chips) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        Label name = PremiumUI.title(venue, 16);

        HBox chipRow = new HBox(8);
        chipRow.getChildren().addAll(chips);

        row.getChildren().addAll(name, chipRow);
        return row;
    }

    private Region slotChip(String hours, String level, String color) {
        HBox chip = new HBox(8);
        chip.setAlignment(Pos.CENTER);
        chip.setPadding(new Insets(9, 12, 9, 12));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: " + color + ";" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");

        VBox text = new VBox(1);
        text.setAlignment(Pos.CENTER);
        Label h = PremiumUI.title(hours, 13);
        Label l = PremiumUI.small(level);
        text.getChildren().addAll(h, l);

        chip.getChildren().addAll(dot, text);
        return chip;
    }

    private Region legendChip(String level, String color) {
        HBox chip = new HBox(6);
        chip.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
        Label l = PremiumUI.small(level);

        chip.getChildren().addAll(dot, l);
        return chip;
    }

    private VBox peakCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Peak Demand Hours", 20);
        Label desc = PremiumUI.small("Where player searches cluster this week.");

        card.getChildren().addAll(
                title, desc,
                demandRow("06:00 – 09:00 AM", "HIGH demand", "#3fb950"),
                demandRow("06:00 – 09:00 PM", "FULL most days", "#58a6ff"),
                demandRow("09:00 – 11:00 PM", "HIGH demand", "#3fb950"),
                demandRow("12:00 – 03:00 PM", "Low — promo window", "#d29922")
        );

        return card;
    }

    private HBox demandRow(String window, String demand, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label w = PremiumUI.title(window, 14);
        Label d = PremiumUI.badge(demand, color);

        row.getChildren().addAll(w, PremiumUI.spacer(), d);
        return row;
    }

    private VBox rulesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Slot Rules", 20);

        card.getChildren().addAll(
                title,
                ruleRow("Slot length", "60 / 90 minutes"),
                ruleRow("Buffer between slots", "15 minutes"),
                ruleRow("Max per player / day", "4 slots"),
                ruleRow("Maintenance blackout", "Sun 10:00 AM – 12:00 PM")
        );

        return card;
    }

    private HBox ruleRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Partner Dashboard");
        dashboard.setOnAction(e -> new PartnerDashboardView().run());
        Button venues = actionButton("Venue Manager");
        venues.setOnAction(e -> new PartnerVenuesView().run());
        Button bookings = actionButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        Button pricing = actionButton("Pricing Rules");
        pricing.setOnAction(e -> new PartnerPricingView().run());

        card.getChildren().addAll(title, dashboard, venues, bookings, pricing);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
