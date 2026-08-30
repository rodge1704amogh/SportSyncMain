package com.sport.view.BusinessView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class PartnerBookingsView extends VBox implements Runnable {

    public PartnerBookingsView() {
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
        left.getChildren().addAll(pipelineCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(checkinsCard(), venueSplitCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new PartnerMainLayout("BOOKINGS").run();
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
                PremiumUI.badge("INCOMING BOOKINGS", "#d29922"),
                PremiumUI.badge("9 AWAITING CONFIRMATION", PremiumUI.GOLD),
                PremiumUI.badge("128 THIS MONTH", PremiumUI.BLUE)
        );

        Label title = PremiumUI.title("Every request, one pipeline", 32);
        Label subtitle = PremiumUI.subtitle(
                "Player requests arrive in real time — confirm slots, track payments and watch each booking become revenue."
        );

        HBox actions = new HBox(12);
        Button slots = PremiumUI.primaryButton("Check Slot Inventory");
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
                PremiumUI.statCard("128", "Bookings this month", PremiumUI.BLUE),
                PremiumUI.statCard("9", "Awaiting confirmation", PremiumUI.GOLD),
                PremiumUI.statCard("₹1,84,500", "Collected this month", PremiumUI.GREEN),
                PremiumUI.statCard("2%", "Cancellation rate", PremiumUI.PURPLE)
        );
        return row;
    }

    private VBox pipelineCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Booking Pipeline", "Slots →", () -> new PartnerSlotsView().run());

        HBox columns = new HBox(10);
        columns.setAlignment(Pos.CENTER_LEFT);
        columns.setPadding(new Insets(4, 14, 4, 14));

        Label colPlayer = PremiumUI.small("PLAYER / BLOCK");
        colPlayer.setPrefWidth(200);
        Label colDetail = PremiumUI.small("VENUE • SLOT");
        HBox.setHgrow(colDetail, Priority.ALWAYS);
        colDetail.setMaxWidth(Double.MAX_VALUE);
        Label colAmount = PremiumUI.small("AMOUNT");
        columns.getChildren().addAll(colPlayer, colDetail, colAmount);

        VBox list = new VBox(10);
        list.getChildren().addAll(
                bookingRow("Aarav Patil", "Turf Arena Baner • Box Cricket • Sat 29 Aug, 07:00 PM", "₹1,350", "PENDING", "#d29922"),
                bookingRow("Kunal Shah", "Greenfield Cricket Hub • Cricket Nets • Sun 30 Aug, 08:00 AM", "₹1,200", "PENDING", "#d29922"),
                bookingRow("Sneha Rane", "Smash Point Kothrud • Court 3 • Fri 28 Aug, 07:30 PM", "₹400", "CONFIRMED", "#3fb950"),
                bookingRow("Rohan Deshpande", "Turf Arena Baner • Football 7s • Fri 28 Aug, 09:00 PM", "₹900", "CONFIRMED", "#3fb950"),
                bookingRow("Corporate morning block", "Smash Point Kothrud • Courts 1–2 • Mon–Fri 07:00 AM", "₹8,000", "CONFIRMED", "#3fb950"),
                bookingRow("Ishita Kulkarni", "Smash Point Kothrud • Court 1 • Thu 27 Aug, 06:00 AM", "₹400", "COMPLETED", "#58a6ff"),
                bookingRow("Arjun Mehta", "Greenfield Cricket Hub • Cricket Nets • Thu 27 Aug, 05:00 PM", "₹1,200", "COMPLETED", "#58a6ff"),
                bookingRow("Aditya Naik", "Turf Arena Baner • Football 7s • Wed 26 Aug, 08:00 PM", "₹900", "COMPLETED", "#58a6ff")
        );

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    private VBox bookingRow(String player, String detail, String amount, String status, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12, 14, 12, 14));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        Label p = PremiumUI.title(player, 14);
        p.setPrefWidth(190);
        p.setWrapText(true);

        VBox det = new VBox(3);
        Label d = PremiumUI.title(detail, 13);
        d.setWrapText(true);
        Label s = PremiumUI.small(status);
        det.getChildren().addAll(d, s);
        HBox.setHgrow(det, Priority.ALWAYS);
        det.setMaxWidth(Double.MAX_VALUE);

        Label amt = PremiumUI.title(amount, 16);
        amt.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-weight: bold;");

        line.getChildren().addAll(p, det, amt);
        row.getChildren().add(line);
        return row;
    }

    private VBox checkinsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Today's Check-ins", 20);

        card.getChildren().addAll(
                title,
                checkinRow("06:45 AM", "Ishita Kulkarni • Smash Point C1"),
                checkinRow("05:15 PM", "Arjun Mehta • Greenfield Nets"),
                checkinRow("08:45 PM", "Aditya Naik • Turf Arena")
        );

        return card;
    }

    private HBox checkinRow(String time, String detail) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label t = PremiumUI.title(time, 14);
        t.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label d = PremiumUI.small(detail);

        row.getChildren().addAll(t, d);
        return row;
    }

    private VBox venueSplitCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Bookings By Venue", 20);

        card.getChildren().addAll(
                title,
                splitRow("Turf Arena Baner", 46, "#3fb950"),
                splitRow("Greenfield Cricket Hub", 33, "#58a6ff"),
                splitRow("Smash Point Kothrud", 21, "#d29922")
        );

        return card;
    }

    private VBox splitRow(String venue, int pct, String color) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(6, 0, 6, 0));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = PremiumUI.title(venue, 14);
        Label value = PremiumUI.small(pct + "% of bookings");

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
