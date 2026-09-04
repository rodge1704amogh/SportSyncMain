package com.sport.view.BusinessView;

import com.sport.controller.BusinessController.PartnerStats;
import com.sport.controller.PlayerController.BookingController;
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
        ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentPartner();

        int total = mine.size();
        int awaiting = 0;
        long collected = 0;
        for (BookingModel b : mine) {
            String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase();
            String status = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
            if (status.contains("CANCEL")) {
                continue; // refunded - neither awaiting nor collected revenue
            }
            if (pay.contains("UNPAID") || status.contains("PENDING")) {
                awaiting++;
            } else {
                collected += b.getAmount();
            }
        }

        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(total), "Bookings for your venue(s)", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(awaiting), "Awaiting payment", PremiumUI.GOLD),
                PremiumUI.statCard("\u20b9" + collected, "Collected revenue", PremiumUI.GREEN),
                PremiumUI.statCard(total == 0 ? "0" : String.valueOf(Math.round(awaiting * 100.0 / total)) + "%",
                        "Unpaid share", PremiumUI.PURPLE)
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

        ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentPartner();

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small(
                    "No bookings yet for your venue(s). When a player books a slot it will appear here instantly.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            // Most recent first
            mine.sort((a, b) -> {
                String da = a.getBookedAt() == null ? "" : a.getBookedAt();
                String db = b.getBookedAt() == null ? "" : b.getBookedAt();
                return db.compareTo(da);
            });

            for (BookingModel b : mine) {
                String player = b.getPlayerName() == null ? "Player" : b.getPlayerName();
                String detail = safe(b.getVenueName()) + " • " + safe(b.getSport())
                        + " • " + safe(b.getBookingDate()) + ", " + safe(b.getTimeSlot())
                        + " • " + b.getPlayerCount() + " player(s)";
                String amount = "\u20b9" + b.getAmount();

                String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase();
                boolean cancelled = b.getStatus() != null && b.getStatus().toUpperCase().contains("CANCEL");
                String status = cancelled ? "CANCELLED"
                        : (pay.contains("UNPAID") ? "PENDING PAYMENT"
                        : (b.getStatus() == null ? "CONFIRMED" : b.getStatus().toUpperCase()));
                String color = cancelled ? "#8b949e"
                        : (pay.contains("UNPAID") ? "#d29922"
                        : (status.contains("COMPLETED") ? "#58a6ff" : "#3fb950"));

                list.getChildren().add(bookingRow(player, detail, amount, status, color, b));
            }
        }

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private VBox bookingRow(String player, String detail, String amount, String status, String color, BookingModel b) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12, 14, 12, 14));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        Label p = PremiumUI.title(player, 14);
        p.setPrefWidth(190);
        p.setMinWidth(190);
        p.setWrapText(true);

        VBox det = new VBox(3);
        Label d = PremiumUI.title(detail, 13);
        d.setWrapText(true);
        Label s = PremiumUI.small(status);
        det.getChildren().addAll(d, s);
        HBox.setHgrow(det, Priority.ALWAYS);
        det.setMaxWidth(Double.MAX_VALUE);

        Label amt = PremiumUI.title(amount, 16);
        amt.setWrapText(false);
        amt.setMinWidth(Region.USE_PREF_SIZE);
        amt.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-weight: bold;");

        line.getChildren().addAll(p, det, amt);

        boolean cancelled = b != null && b.getStatus() != null
                && b.getStatus().toUpperCase().contains("CANCEL");
        if (!cancelled) {
            Button cancel = PremiumUI.ghostButton("Cancel");
            cancel.setStyle(cancel.getStyle() + "; -fx-text-fill: #f85149; -fx-border-color: #f85149;");
            cancel.setOnAction(e -> {
                BookingController.cancelBooking(b.getBookingId());
                com.sport.controller.WaitlistController.WaitlistController.process();
                new PartnerBookingsView().run();
            });
            line.getChildren().add(cancel);
        }

        row.getChildren().add(line);
        return row;
    }

    private VBox checkinsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Recent Bookings", 20);
        card.getChildren().add(title);

        ArrayList<BookingModel> mine = PartnerStats.myBookings();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small("No check-ins yet. New bookings appear here as they come in.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        int shown = 0;
        for (BookingModel b : mine) {
            if (shown >= 5) break;
            String who = (b.getPlayerName() == null ? "Player" : b.getPlayerName())
                    + " • " + (b.getVenueName() == null ? "Venue" : b.getVenueName());
            card.getChildren().add(checkinRow(safe(b.getTimeSlot()), who));
            shown++;
        }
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
        t.setWrapText(false);
        t.setMinWidth(Region.USE_PREF_SIZE);
        t.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label d = PremiumUI.small(detail);
        HBox.setHgrow(d, Priority.ALWAYS);
        d.setMaxWidth(Double.MAX_VALUE);

        row.getChildren().addAll(t, d);
        return row;
    }

    private VBox venueSplitCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Bookings By Venue", 20));

        LinkedHashMap<String, Integer> share = PartnerStats.shareByVenue();
        if (share.isEmpty()) {
            Label empty = PremiumUI.small("Booking split by venue appears once bookings exist.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        String[] colors = {"#3fb950", "#58a6ff", "#a371f7", "#d29922"};
        int i = 0;
        for (var e : share.entrySet()) {
            card.getChildren().add(splitRow(e.getKey(), e.getValue(), colors[i % colors.length]));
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