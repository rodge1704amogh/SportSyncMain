package com.sport.view.BusinessView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
        left.setPrefWidth(770);
        left.getChildren().addAll(rateCard(), tipsCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(weekendCard(), discountsCard(), quickActionsCard());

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
                PremiumUI.badge("6 RATE RULES", PremiumUI.BLUE),
                PremiumUI.badge("+18% WEEKEND UPLIFT", PremiumUI.GREEN)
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
                PremiumUI.statCard("₹900", "Avg base rate / hr", PremiumUI.BLUE),
                PremiumUI.statCard("+18%", "Weekend uplift", PremiumUI.GREEN),
                PremiumUI.statCard("6", "Active rate rules", PremiumUI.PURPLE),
                PremiumUI.statCard("₹1,440", "Avg booking value", PremiumUI.GOLD)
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
        list.getChildren().addAll(
                rateRow("Turf Arena • Football 7s", "₹900", "₹1,100", "+20%", "ACTIVE", "#3fb950"),
                rateRow("Turf Arena • Box Cricket", "₹1,000", "₹1,250", "+20%", "ACTIVE", "#3fb950"),
                rateRow("Smash Point • Badminton / court", "₹400", "₹500", "+10%", "ACTIVE", "#3fb950"),
                rateRow("Greenfield • Cricket Nets / lane", "₹1,200", "₹1,400", "+15%", "ACTIVE", "#3fb950"),
                rateRow("Greenfield • Box Cricket", "₹1,100", "₹1,300", "+15%", "DRAFT", "#d29922"),
                rateRow("Smash Point • Coaching bundle ×10", "₹3,500", "flat", "—", "ACTIVE", "#3fb950")
        );

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    private VBox rateRow(String surface, String base, String peak, String weekend, String status, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12, 14, 12, 14));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        Label s = PremiumUI.title(surface, 14);
        s.setPrefWidth(230);
        s.setWrapText(true);

        Label b = PremiumUI.title(base, 14);
        b.setPrefWidth(66);

        Label p = PremiumUI.title(peak, 14);
        p.setPrefWidth(66);
        p.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label w = PremiumUI.small(weekend + " vs weekday");
        HBox.setHgrow(w, Priority.ALWAYS);
        w.setMaxWidth(Double.MAX_VALUE);

        line.getChildren().addAll(s, b, p, w, PremiumUI.badge(status, color));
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

    private VBox weekendCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Weekend Multiplier", 20);
        Label desc = PremiumUI.small("Applied automatically to Sat–Sun slots.");

        HBox mults = new HBox(10);
        mults.getChildren().addAll(
                PremiumUI.badge("TURF +20%", "#3fb950"),
                PremiumUI.badge("GREENFIELD +15%", "#58a6ff"),
                PremiumUI.badge("SMASH +10%", "#d29922")
        );

        card.getChildren().addAll(title, desc, mults);
        return card;
    }

    private VBox discountsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Active Discounts", 20);

        card.getChildren().addAll(
                title,
                ruleRow("Early bird (7+ days)", "−10%"),
                ruleRow("Block of 5+", "−15%"),
                ruleRow("Off-peak noon", "−20%"),
                ruleRow("First-time player", "−10%")
        );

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
