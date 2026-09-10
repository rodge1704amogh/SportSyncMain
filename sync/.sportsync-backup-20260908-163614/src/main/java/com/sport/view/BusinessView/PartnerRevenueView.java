package com.sport.view.BusinessView;

import com.sport.controller.BusinessController.PartnerStats;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;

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
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(ledgerCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(payoutInfoCard(), venueSplitCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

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

        Label session = PremiumUI.badge("PARTNER • " + AppSession.getDisplayName().toUpperCase(), "#d29922");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        long revenue = PartnerStats.revenue();

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("REVENUE & PAYOUTS", "#d29922"),
                PremiumUI.badge("SETTLEMENT • WEEKLY (FRI)", PremiumUI.BLUE),
                PremiumUI.badge("₹" + revenue + " COLLECTED", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Live venue revenue", 32);
        Label subtitle = PremiumUI.subtitle(
                "These figures are computed from the bookings players have actually made and paid for at your venue(s). SportSync settles partner credits weekly.");

        HBox actions = new HBox(12);
        Button bookings = PremiumUI.primaryButton("View Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        Button slots = PremiumUI.ghostButton("Slots & Availability");
        slots.setOnAction(e -> new PartnerSlotsView().run());
        actions.getChildren().addAll(bookings, slots);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("₹" + PartnerStats.revenue(), "Collected revenue", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(PartnerStats.paidCount()), "Paid bookings", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(PartnerStats.pendingCount()), "Awaiting payment", PremiumUI.GOLD),
                PremiumUI.statCard("₹" + PartnerStats.avgBookingValue(), "Avg booking value", PremiumUI.PURPLE)
        );
        return row;
    }

    private VBox ledgerCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.sectionHeader("Booking Payouts Ledger", "Bookings →",
                () -> new PartnerBookingsView().run()));

        ArrayList<BookingModel> mine = PartnerStats.myBookings();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        VBox list = new VBox(10);
        if (mine.isEmpty()) {
            Label empty = PremiumUI.small("No bookings yet. Revenue and this ledger fill in as players book and pay at your venue(s).");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (BookingModel b : mine) {
                String date = b.getBookingDate() == null || b.getBookingDate().isBlank() ? "—" : b.getBookingDate();
                String desc = safe(b.getSport()) + " • " + safe(b.getPlayerName())
                        + " • " + safe(b.getTimeSlot());
                boolean cancelled = b.getStatus() != null && b.getStatus().toUpperCase().contains("CANCEL");
                boolean paid = !cancelled && (b.getPaymentStatus() == null
                        || !b.getPaymentStatus().toLowerCase().contains("unpaid"));
                if (cancelled) {
                    desc = desc + " \u2022 CANCELLED" + ("REFUND_PENDING".equalsIgnoreCase(b.getPaymentStatus()) ? " (refund pending)" : "");
                }
                list.getChildren().add(ledgerRow(date, desc,
                        (paid ? "+ ₹" : cancelled ? "− ₹" : "₹") + b.getAmount(),
                        paid ? "#3fb950" : cancelled ? "#f85149" : "#d29922",
                        paid ? "CREDITED" : cancelled ? "REFUNDED" : "PAYMENT PENDING"));
            }
        }

        card.getChildren().add(list);
        return card;
    }

    private String safe(String v) {
        return v == null || v.trim().isEmpty() ? "—" : v;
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

    private VBox payoutInfoCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Payouts", 20));

        card.getChildren().addAll(
                detailRow("Settlement", "Weekly • Fridays"),
                detailRow("Paid bookings", String.valueOf(PartnerStats.paidCount())),
                detailRow("Collected", "₹" + PartnerStats.revenue()),
                detailRow("Venues", String.valueOf(PartnerStats.venueCount()))
        );

        Label note = PremiumUI.small("Link your bank/UPI details in venue onboarding / KYC to receive weekly settlements.");
        note.setWrapText(true);
        card.getChildren().add(note);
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

    private VBox venueSplitCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Revenue By Venue (live)", 20));

        LinkedHashMap<String, Long> split = PartnerStats.revenueByVenue();
        long total = 0;
        for (long v : split.values()) {
            total += v;
        }

        if (split.isEmpty()) {
            Label empty = PremiumUI.small("Revenue by venue appears once paid bookings exist.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        String[] colors = {"#3fb950", "#58a6ff", "#a371f7", "#d29922"};
        int i = 0;
        for (var e : split.entrySet()) {
            int pct = total > 0 ? (int) Math.round(e.getValue() * 100.0 / total) : 0;
            card.getChildren().add(splitRow(e.getKey(), pct, colors[i % colors.length]));
            i++;
        }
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
        card.getChildren().add(PremiumUI.title("Quick Actions", 20));

        Button bookings = actionButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        Button slots = actionButton("Slots & Availability");
        slots.setOnAction(e -> new PartnerSlotsView().run());
        Button venues = actionButton("Venue Manager");
        venues.setOnAction(e -> new PartnerVenuesView().run());
        Button onboard = actionButton("Venue Onboarding");
        onboard.setOnAction(e -> new PartnerOnboardingView().run());

        card.getChildren().addAll(bookings, slots, venues, onboard);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
