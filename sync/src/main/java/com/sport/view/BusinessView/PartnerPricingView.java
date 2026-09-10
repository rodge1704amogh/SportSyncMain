package com.sport.view.BusinessView;

import com.sport.controller.BusinessController.PartnerStats;
import com.sport.controller.VenueController.VenueController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;

import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

public class PartnerPricingView extends VBox implements Runnable {

    public PartnerPricingView() {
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
        left.getChildren().addAll(rateCard(), tipsCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(weekendCard(), discountsCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new PartnerMainLayout("PRICING").run();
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
                PremiumUI.badge("PRICING RULES", "#d29922"),
                PremiumUI.badge(PartnerStats.venueCount() + " VENUE(S)", PremiumUI.BLUE),
                PremiumUI.badge("₹" + PartnerStats.revenue() + " COLLECTED", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Price by demand, not guesswork", 32);
        Label subtitle = PremiumUI.subtitle(
                "Base, peak and weekend rates for every surface — changes go live to players instantly with full price transparency."
        );

        HBox actions = new HBox(12);
        Button slots = PremiumUI.primaryButton("Slot Inventory");
        slots.setOnAction(e -> new PartnerSlotsView().run());
        Button revenue = PremiumUI.ghostButton("Revenue & Payouts");
        revenue.setOnAction(e -> new PartnerRevenueView().run());
        actions.getChildren().addAll(slots, revenue);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(PartnerStats.venueCount()), "Venues priced", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(PartnerStats.bookingCount()), "Bookings", PremiumUI.GREEN),
                PremiumUI.statCard("₹" + PartnerStats.avgBookingValue(), "Avg booking value", PremiumUI.PURPLE),
                PremiumUI.statCard("₹" + PartnerStats.revenue(), "Collected revenue", PremiumUI.GOLD)
        );
        return row;
    }

    private VBox rateCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Rate Rules", "Venues →", () -> new PartnerVenuesView().run());

        HBox columns = new HBox(10);
        columns.setAlignment(Pos.CENTER_LEFT);
        columns.setPadding(new Insets(4, 14, 4, 14));

        Label colSurface = PremiumUI.small("SURFACE");
        colSurface.setPrefWidth(240);
        Label colBase = PremiumUI.small("BASE");
        colBase.setPrefWidth(70);
        Label colPeak = PremiumUI.small("PEAK");
        colPeak.setPrefWidth(70);
        Label colWeekend = PremiumUI.small("WEEKEND");
        HBox.setHgrow(colWeekend, Priority.ALWAYS);
        colWeekend.setMaxWidth(Double.MAX_VALUE);
        Label colStatus = PremiumUI.small("STATUS");
        columns.getChildren().addAll(colSurface, colBase, colPeak, colWeekend, colStatus);

        VBox list = new VBox(10);

        java.util.ArrayList<BusinessModel> businesses = PartnerStats.myBusinesses();
        if (businesses.isEmpty()) {
            Label empty = PremiumUI.small("No venues yet. Onboard a venue to set its hourly rate.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (BusinessModel bz : businesses) {
                String name = bz.getBusinessName() == null ? "Venue" : bz.getBusinessName();
                list.getChildren().add(editableRateRow(name));
            }
        }

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    /**
     * One editable price row per owned venue: partner types the new hourly rate
     * and clicks Save -> persisted to the venue (local + Firestore), so it goes
     * live to players and the admin console immediately.
     */
    private VBox editableRateRow(String venueName) {
        int current = VenueController.priceOf(venueName);

        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12, 14, 12, 14));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        Label s = PremiumUI.title(venueName, 14);
        s.setPrefWidth(210);
        s.setWrapText(true);

        Label cur = PremiumUI.title(current > 0 ? ("₹" + current + "/hr") : "not set", 14);
        cur.setPrefWidth(110);
        cur.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        TextField input = new TextField(current > 0 ? String.valueOf(current) : "");
        input.setPromptText("₹ / hr");
        input.setPrefWidth(90);
        input.setStyle(
                "-fx-background-color: " + PremiumUI.SURFACE_2 + ";" +
                "-fx-text-fill: " + PremiumUI.TEXT + ";" +
                "-fx-border-color: " + PremiumUI.BORDER + ";" +
                "-fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 6 8;");

        Button save = PremiumUI.primaryButton("Save");
        Label feedback = PremiumUI.small("");

        save.setOnAction(e -> {
            String raw = input.getText() == null ? "" : input.getText().trim().replaceAll("[^0-9]", "");
            if (raw.isEmpty()) {
                feedback.setText("Enter a price.");
                feedback.setStyle("-fx-text-fill: #f85149;");
                return;
            }
            int price;
            try {
                price = Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                price = -1;
            }
            if (price <= 0) {
                feedback.setText("Enter a valid amount.");
                feedback.setStyle("-fx-text-fill: #f85149;");
                return;
            }
            boolean ok = VenueController.updatePriceByName(venueName, price);
            if (ok) {
                cur.setText("₹" + price + "/hr");
                feedback.setText("✓ Live to players & admin.");
                feedback.setStyle("-fx-text-fill: #3fb950;");
            } else {
                feedback.setText("Venue not found in catalog.");
                feedback.setStyle("-fx-text-fill: #f85149;");
            }
        });

        HBox.setHgrow(feedback, Priority.ALWAYS);
        feedback.setMaxWidth(Double.MAX_VALUE);

        line.getChildren().addAll(s, cur, input, save, feedback, PremiumUI.badge("LIVE", "#3fb950"));
        row.getChildren().add(line);
        return row;
    }

    private VBox tipsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Smart Pricing Signals", 20);

        card.getChildren().addAll(
                title,
                tipRow("Evenings 6–9 PM sell out first", "Peak rate is safe here — demand supports it.", "#3fb950"),
                tipRow("Noon slots underperform", "Try a 20% off-peak discount before paid promos.", "#d29922"),
                tipRow("Corporate blocks are sticky", "5+ block bookings renew at full rate — keep flat pricing.", "#58a6ff")
        );

        return card;
    }

    private VBox tipRow(String title, String desc, String color) {
        VBox row = new VBox(3);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label t = PremiumUI.title(title, 14);
        t.setStyle("-fx-text-fill: " + color + ";");
        row.getChildren().addAll(t, PremiumUI.small(desc));
        return row;
    }

    /**
     * Real price summary: shows each owned venue's actual hourly rate (the price
     * players pay at booking). There are no hidden weekend surges, so we state the
     * flat-rate policy honestly instead of fabricated multipliers.
     */
    private VBox weekendCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Your Venue Rates", 20);
        Label desc = PremiumUI.small("These are the live hourly rates players see — the same rate applies every day, including weekends.");
        card.getChildren().addAll(title, desc);

        ArrayList<BusinessModel> businesses = PartnerStats.myBusinesses();
        if (businesses.isEmpty()) {
            Label empty = PremiumUI.small("No venues yet. Onboard a venue to set its rate.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
        } else {
            VBox rows = new VBox(8);
            for (BusinessModel bz : businesses) {
                String name = bz.getBusinessName() == null ? "Venue" : bz.getBusinessName();
                int price = VenueController.priceOf(name);
                HBox line = new HBox(10);
                line.setAlignment(Pos.CENTER_LEFT);
                Label n = PremiumUI.title(name, 14);
                HBox.setHgrow(n, Priority.ALWAYS);
                n.setMaxWidth(Double.MAX_VALUE);
                Label p = PremiumUI.title(price > 0 ? ("₹" + price + "/hr") : "not set", 14);
                p.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");
                line.getChildren().addAll(n, p);
                rows.getChildren().add(line);
            }
            card.getChildren().add(rows);
        }
        return card;
    }

    /**
     * Honest discount status: the app applies no automatic discounts, so we do not
     * list invented early-bird/block/off-peak discounts. The rate-card edit row is
     * the real pricing control.
     */
    private VBox discountsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Discounts", 20);

        Label none = PremiumUI.subtitle("No automatic discounts or weekend surcharges are applied. "
                + "Players are charged the hourly rate you set in Rate Rules. To run a promotion, "
                + "lower a venue's rate there — it goes live to players instantly.");
        none.setWrapText(true);

        card.getChildren().addAll(title, none);
        return card;
    }

    private HBox ruleRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);
        v.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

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
        Button slots = actionButton("Slots & Availability");
        slots.setOnAction(e -> new PartnerSlotsView().run());
        Button revenue = actionButton("Revenue & Payouts");
        revenue.setOnAction(e -> new PartnerRevenueView().run());

        card.getChildren().addAll(title, dashboard, venues, slots, revenue);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
