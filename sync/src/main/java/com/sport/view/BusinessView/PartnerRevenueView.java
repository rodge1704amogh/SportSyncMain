package com.sport.view.BusinessView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class PartnerRevenueView extends VBox implements Runnable {

    public PartnerRevenueView() {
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
        left.getChildren().addAll(ledgerCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(payoutAccountCard(), venueRevenueCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new PartnerMainLayout("REVENUE").run();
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
                PremiumUI.badge("REVENUE & PAYOUTS", "#d29922"),
                PremiumUI.badge("SETTLEMENT • WEEKLY (FRI)", PremiumUI.BLUE),
                PremiumUI.badge("₹48,200 PAYABLE", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("See every rupee, settled weekly", 32);
        Label subtitle = PremiumUI.subtitle(
                "Booking payments credit your SportSync ledger in real time, with weekly auto-settlements to your linked bank account."
        );

        HBox actions = new HBox(12);

        Button withdraw = PremiumUI.primaryButton("Withdraw ₹48,200");
        withdraw.setOnAction(e -> {
            withdraw.setText("✓ Withdrawal requested • ₹48,200");
            withdraw.setDisable(true);
        });

        Button bookings = PremiumUI.ghostButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());

        actions.getChildren().addAll(withdraw, bookings);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("₹1,84,500", "Revenue this month", PremiumUI.GREEN),
                PremiumUI.statCard("₹48,200", "Payable balance", PremiumUI.GOLD),
                PremiumUI.statCard("128", "Paid bookings", PremiumUI.BLUE),
                PremiumUI.statCard("₹1,440", "Avg booking value", PremiumUI.PURPLE)
        );
        return row;
    }

    private VBox ledgerCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Credits & Settlements Ledger", "Bookings →", () -> new PartnerBookingsView().run());

        HBox columns = new HBox(10);
        columns.setAlignment(Pos.CENTER_LEFT);
        columns.setPadding(new Insets(4, 14, 4, 14));

        Label colDate = PremiumUI.small("DATE");
        colDate.setPrefWidth(110);
        Label colDesc = PremiumUI.small("ACTIVITY");
        HBox.setHgrow(colDesc, Priority.ALWAYS);
        colDesc.setMaxWidth(Double.MAX_VALUE);
        Label colAmount = PremiumUI.small("AMOUNT");
        columns.getChildren().addAll(colDate, colDesc, colAmount);

        VBox list = new VBox(10);
        list.getChildren().addAll(
                ledgerRow("28 Aug", "Booking payout • Turf Arena Baner (Football 7s)", "+ ₹900", "#3fb950", "CREDITED"),
                ledgerRow("27 Aug", "Booking payout • Greenfield Cricket Hub (nets ×3)", "+ ₹3,600", "#3fb950", "CREDITED"),
                ledgerRow("26 Aug", "Booking payout • Smash Point Kothrud (courts ×6)", "+ ₹2,400", "#3fb950", "CREDITED"),
                ledgerRow("25 Aug", "Booking payout • Corporate morning block", "+ ₹8,000", "#3fb950", "CREDITED"),
                ledgerRow("22 Aug", "Weekly settlement • HDFC ••6712", "− ₹41,300", "#d29922", "SETTLED"),
                ledgerRow("21 Aug", "Booking payout • Turf Arena Baner (Box Cricket)", "+ ₹1,250", "#3fb950", "CREDITED"),
                ledgerRow("Pending", "Payable balance • to HDFC ••6712", "₹48,200", "#8b949e", "PROCESSING")
        );

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    private VBox ledgerRow(String date, String activity, String amount, String amountColor, String status) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12, 14, 12, 14));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        Label d = PremiumUI.title(date, 14);
        d.setPrefWidth(96);

        VBox act = new VBox(3);
        Label a = PremiumUI.title(activity, 14);
        a.setWrapText(true);
        Label s = PremiumUI.small(status);
        act.getChildren().addAll(a, s);
        HBox.setHgrow(act, Priority.ALWAYS);
        act.setMaxWidth(Double.MAX_VALUE);

        Label amt = PremiumUI.title(amount, 16);
        amt.setStyle("-fx-text-fill: " + amountColor + "; -fx-font-weight: bold;");

        line.getChildren().addAll(d, act, amt);
        row.getChildren().add(line);
        return row;
    }

    private VBox payoutAccountCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Payout Account", 20);

        card.getChildren().addAll(
                title,
                detailRow("Bank", "HDFC Bank"),
                detailRow("Account", "••6712 (Primary)"),
                detailRow("UPI", "Linked ✓"),
                detailRow("Settlement", "Weekly • Fridays"),
                detailRow("Next payout", "Fri, 28 Aug")
        );

        Button withdraw = PremiumUI.primaryButton("Withdraw Payable ₹48,200");
        withdraw.setMaxWidth(Double.MAX_VALUE);
        withdraw.setOnAction(e -> {
            withdraw.setText("✓ Withdrawal requested");
            withdraw.setDisable(true);
        });

        card.getChildren().add(withdraw);
        return card;
    }

    private HBox detailRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox venueRevenueCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Revenue By Venue", 20);

        card.getChildren().addAll(
                title,
                splitRow("Turf Arena Baner", 52, "#3fb950"),
                splitRow("Greenfield Cricket Hub", 31, "#58a6ff"),
                splitRow("Smash Point Kothrud", 17, "#d29922")
        );

        return card;
    }

    private VBox splitRow(String venue, int pct, String color) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(6, 0, 6, 0));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = PremiumUI.title(venue, 14);
        Label value = PremiumUI.small(pct + "% of revenue");

        top.getChildren().addAll(name, PremiumUI.spacer(), value);

        HBox track = new HBox();
        track.setPrefHeight(8);
        track.setStyle("-fx-background-color: #21262d; -fx-background-radius: 8px;");

        Region fill = new Region();
        fill.setPrefWidth(Math.max(6, 300 * pct / 100.0));
        fill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 8px;");
        track.getChildren().add(fill);

        box.getChildren().addAll(top, track);
        return box;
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
