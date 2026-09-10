package com.sport.view.CoachView;

import com.sport.controller.CoachController.CoachStats;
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

public class CoachEarningsView extends VBox implements Runnable {

    public CoachEarningsView() {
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
        right.getChildren().addAll(payoutInfoCard(), sportSplitCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new CoachMainLayout("EARNINGS").run();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Coach Dashboard");
        back.setOnAction(e -> new CoachDashboardView().run());

        Label session = PremiumUI.badge("COACH • " + AppSession.getDisplayName().toUpperCase(), "#a371f7");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        long earnings = CoachStats.totalEarnings();

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("EARNINGS & PAYOUTS", "#a371f7"),
                PremiumUI.badge("₹" + earnings + " FROM PAID SESSIONS", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Earnings from booked sessions", 32);
        Label subtitle = PremiumUI.subtitle(
                "These figures are computed live from the sessions players have booked and paid for you.");

        HBox actions = new HBox(12);

        // Payouts are settled outside SportSync (bank transfer by the admin),
        // so there is no in-app withdrawal - no fake "requested" confirmation.
        Button sessions = PremiumUI.ghostButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());

        Label payoutNote = PremiumUI.small("ℹ️ Payouts are settled by the SportSync admin via bank transfer after each paid session.");
        payoutNote.setWrapText(true);

        actions.getChildren().addAll(sessions);

        hero.getChildren().addAll(badges, title, subtitle, actions, payoutNote);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("₹" + CoachStats.totalEarnings(), "Total session earnings", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(CoachStats.paidSessionCount()), "Paid sessions", PremiumUI.BLUE),
                PremiumUI.statCard("₹" + CoachStats.pricePerSession(), "Your rate / session", PremiumUI.GOLD),
                PremiumUI.statCard("₹" + CoachStats.avgPerSession(), "Avg earned / session", PremiumUI.PURPLE)
        );
        return row;
    }

    private VBox ledgerCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Session Credits Ledger", "Sessions →", () -> new CoachSessionsView().run());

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

        ArrayList<BookingModel> mine = CoachStats.mySessions();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small("No paid sessions yet. Your earnings and this ledger fill in as players book and pay.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (BookingModel b : mine) {
                String date = b.getBookingDate() == null || b.getBookingDate().isBlank() ? "—" : b.getBookingDate();
                String player = b.getPlayerName() == null ? "Player" : b.getPlayerName();
                String desc = "Session • " + safe(b.getSport()) + " with " + player
                        + " (" + Math.max(1, b.getPlayerCount()) + " player(s))";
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

        card.getChildren().addAll(header, columns, list);
        return card;
    }

    private String safe(String v) {
        return v == null || v.trim().isEmpty() ? "Coaching" : v;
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

        Label title = PremiumUI.title("Payouts", 20);

        card.getChildren().addAll(
                title,
                detailRow("Settlement", "Weekly • Fridays"),
                detailRow("Paid sessions", String.valueOf(CoachStats.paidSessionCount())),
                detailRow("Total credits", "₹" + CoachStats.totalEarnings()),
                detailRow("Rate / session", "₹" + CoachStats.pricePerSession())
        );

        Label note = PremiumUI.small("Link your bank/UPI details in KYC to receive weekly settlements.");
        note.setWrapText(true);

        Button kyc = PremiumUI.blueButton("Complete KYC");
        kyc.setMaxWidth(Double.MAX_VALUE);
        kyc.setOnAction(e -> new CoachKYCFormView().run());

        card.getChildren().addAll(note, kyc);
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

    private VBox sportSplitCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Earnings By Sport (live)", 20));

        LinkedHashMap<String, Long> split = CoachStats.earningsBySport();
        long total = 0;
        for (long v : split.values()) {
            total += v;
        }

        if (split.isEmpty()) {
            Label empty = PremiumUI.small("Earnings by sport appear once paid sessions exist.");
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

    private VBox splitRow(String squad, int pct, String color) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(6, 0, 6, 0));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = PremiumUI.title(squad, 14);
        Label value = PremiumUI.small(pct + "% of earnings");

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

        Button dashboard = actionButton("Coach Dashboard");
        dashboard.setOnAction(e -> new CoachDashboardView().run());
        Button sessions = actionButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button students = actionButton("Student Progress");
        students.setOnAction(e -> new CoachStudentsView().run());
        Button kyc = actionButton("KYC Verification Form");
        kyc.setOnAction(e -> new CoachKYCFormView().run());

        card.getChildren().addAll(title, dashboard, sessions, students, kyc);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
