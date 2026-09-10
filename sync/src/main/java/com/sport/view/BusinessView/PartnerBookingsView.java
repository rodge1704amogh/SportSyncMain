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

        // The pipeline is the main content of this page: it gets the full width so
        // every column has room (no more one-word-per-line cells). The secondary
        // cards sit underneath in three equal columns.
        getChildren().add(pipelineCard());

        // Live queue on this venue's sold-out hours (auto-filled on cancellation).
        com.sport.model.BusinessModel.BusinessModel biz =
                com.sport.controller.BusinessController.BusinessController.getBusinessByEmail(AppSession.getEmail());
        String venueLabel = biz != null && biz.getBusinessName() != null && !biz.getBusinessName().trim().isEmpty()
                ? biz.getBusinessName() : AppSession.getDisplayName();
        getChildren().add(com.sport.view.Shared.WaitlistDemandCard.build(venueLabel, "#d29922"));

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);
        PremiumUI.equalColumns(body, checkinsCard(), venueSplitCard(), quickActionsCard());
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
                PremiumUI.badge(PartnerStats.upcomingCount() + " UPCOMING", PremiumUI.GOLD),
                PremiumUI.badge(PartnerStats.cancelledCount() + " CANCELLED", PartnerStats.cancelledCount() > 0 ? PremiumUI.RED : PremiumUI.BLUE)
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
                continue; // cancelled (refund pending) - neither awaiting nor collected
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

    /** Column widths shared by header + rows: player | venue/slot (grows) | when | status | amount. */
    private static final double[] PIPE_COLS = {170, 0, 150, 130, 90};

    private VBox pipelineCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Booking Pipeline", "Slots \u2192", () -> new PartnerSlotsView().run());

        HBox columns = PremiumUI.tableHeader(
                new String[]{"Player", "Venue \u2022 Sport \u2022 Slot", "Booked", "Status", "Amount"}, PIPE_COLS);

        VBox list = new VBox(8);

        // Newest first (bookedAt), so the latest request is always on top.
        ArrayList<BookingModel> mine = com.sport.util.Recency.newestFirst(
                BookingController.getBookingsForCurrentPartner(), BookingModel::getBookedAt);

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small(
                    "No bookings yet for your venue(s). When a player books a slot it will appear here instantly.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (BookingModel b : mine) {
                list.getChildren().add(bookingRow(b));
            }
        }

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "\u2014" : value.trim();
    }

    /** One booking as a single-line table row (no wrapping, ellipsis + tooltip when narrow). */
    private HBox bookingRow(BookingModel b) {
        String player = b.getPlayerName() == null || b.getPlayerName().trim().isEmpty() ? "Player" : b.getPlayerName().trim();
        String when = safe(b.getBookedAt());

        String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase();
        String status = pay.contains("UNPAID") ? "PENDING PAYMENT"
                : (b.getStatus() == null || b.getStatus().trim().isEmpty() ? "CONFIRMED" : b.getStatus().toUpperCase());
        String color = pay.contains("UNPAID") ? "#d29922"
                : (status.contains("COMPLETED") ? "#58a6ff" : (status.contains("CANCEL") ? "#f85149" : "#3fb950"));

        VBox who = new VBox(2);
        Label p = PremiumUI.cell(player, 14, PremiumUI.TEXT, true);
        Label email = PremiumUI.cell(b.getPlayerEmail() == null ? "" : b.getPlayerEmail(), 11, PremiumUI.MUTED, false);
        who.getChildren().addAll(p, email);

        // Two short lines instead of one long one: venue + sport, then date/slot/players.
        VBox det = new VBox(2);
        det.setMinWidth(0);
        det.getChildren().addAll(
                PremiumUI.cell(safe(b.getVenueName()) + " \u2022 " + safe(b.getSport()), 13, PremiumUI.TEXT, true),
                PremiumUI.cell(safe(b.getBookingDate()) + ", " + safe(b.getTimeSlot())
                        + " \u2022 " + b.getPlayerCount() + " player(s)"
                        + (b.getDurationHours() > 1 ? " \u2022 " + b.getDurationHours() + " h" : ""), 11, PremiumUI.MUTED, false));
        Label w = PremiumUI.cell(when, 12, PremiumUI.MUTED, false);
        Label st = PremiumUI.badge(status, color);
        st.setMaxWidth(Double.MAX_VALUE);
        VBox stBox = new VBox(4, st);
        Button cancel = com.sport.view.Shared.WaitlistDemandCard.cancelButton(b, "PARTNER", () -> new PartnerBookingsView().run());
        if (cancel != null) {
            stBox.getChildren().add(cancel);
        }
        Label amt = PremiumUI.cell("\u20b9" + b.getAmount(), 15, "#3fb950", true);
        amt.setAlignment(Pos.CENTER_RIGHT);

        HBox row = PremiumUI.tableRow(new javafx.scene.Node[]{who, det, w, stBox, amt}, PIPE_COLS);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: " + PremiumUI.SURFACE_2 + "; -fx-background-radius: 10px;"
                + " -fx-border-color: " + PremiumUI.BORDER + "; -fx-border-radius: 10px;");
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
        t.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label d = PremiumUI.small(detail);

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
