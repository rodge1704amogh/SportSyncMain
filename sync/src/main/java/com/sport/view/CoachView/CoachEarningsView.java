package com.sport.view.CoachView;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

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
        left.setPrefWidth(770);
        left.getChildren().addAll(ledgerCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(payoutAccountCard(), squadSplitCard(), quickActionsCard());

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

        Label session = PremiumUI.badge("COACH SESSION • " + AppSession.getDisplayName().toUpperCase(), "#a371f7");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("EARNINGS & PAYOUTS", "#a371f7"),
                PremiumUI.badge("SETTLEMENT • WEEKLY (FRI)", PremiumUI.BLUE),
                PremiumUI.badge("₹2,400 READY TO WITHDRAW", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Get paid like a professional", 32);
        Label subtitle = PremiumUI.subtitle(
                "Session credits land in your SportSync wallet the moment a batch is completed, with weekly auto-settlements to your linked bank account."
        );

        HBox actions = new HBox(12);

        Button withdraw = PremiumUI.primaryButton("Withdraw ₹2,400");
        withdraw.setOnAction(e -> {
            withdraw.setText("✓ Withdrawal requested • ₹2,400");
            withdraw.setDisable(true);
        });

        Button sessions = PremiumUI.ghostButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());

        actions.getChildren().addAll(withdraw, sessions);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("₹18,500", "Lifetime earnings", PremiumUI.GREEN),
                PremiumUI.statCard("₹4,800", "This month", PremiumUI.BLUE),
                PremiumUI.statCard("₹2,400", "Pending withdrawal", PremiumUI.GOLD),
                PremiumUI.statCard("₹750", "Avg per session", PremiumUI.PURPLE)
        );
        return row;
    }

    private VBox ledgerCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Credits & Payouts Ledger", "Sessions →", () -> new CoachSessionsView().run());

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
                ledgerRow("26 Aug", "Session payment • Evening Football Drill (12 athletes)", "+ ₹1,800", "#3fb950", "CREDITED"),
                ledgerRow("25 Aug", "Session payment • Badminton Smash & Agility (6 athletes)", "+ ₹900", "#3fb950", "CREDITED"),
                ledgerRow("22 Aug", "Weekly payout • HDFC ••4821", "− ₹4,200", "#d29922", "SETTLED"),
                ledgerRow("21 Aug", "Session payment • Weekend Warrior Batch (14 athletes)", "+ ₹2,100", "#3fb950", "CREDITED"),
                ledgerRow("19 Aug", "Session payment • Speed & Agility Ladder (8 athletes)", "+ ₹1,200", "#3fb950", "CREDITED"),
                ledgerRow("15 Aug", "Weekly payout • HDFC ••4821", "− ₹3,600", "#d29922", "SETTLED"),
                ledgerRow("Pending", "Withdrawal requested • to HDFC ••4821", "₹2,400", "#8b949e", "PROCESSING")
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
                detailRow("Account", "••4821 (Primary)"),
                detailRow("UPI", "Linked ✓"),
                detailRow("Settlement", "Weekly • Fridays"),
                detailRow("Next payout", "Fri, 28 Aug")
        );

        Button withdraw = PremiumUI.primaryButton("Withdraw Pending ₹2,400");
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

    private VBox squadSplitCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Earnings By Squad", 20);

        card.getChildren().addAll(
                title,
                splitRow("Football", 45, "#3fb950"),
                splitRow("Badminton", 30, "#58a6ff"),
                splitRow("Cricket", 25, "#a371f7")
        );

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
