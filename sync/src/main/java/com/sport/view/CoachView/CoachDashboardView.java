package com.sport.view.CoachView;

import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.DemoState;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachDashboardView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requireCoachAccess()) {
            return;
        }

        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        content.getChildren().add(topActions());
        content.getChildren().add(heroSection());
        content.getChildren().add(metricsSection());
        content.getChildren().add(verificationSection());

        HBox mainGrid = new HBox(20);
        mainGrid.setAlignment(Pos.TOP_LEFT);

        VBox leftColumn = new VBox(20);
        leftColumn.setPrefWidth(760);
        leftColumn.getChildren().addAll(todaySessionsSection(), studentProgressSection());

        VBox rightColumn = new VBox(20);
        rightColumn.setPrefWidth(380);
        rightColumn.getChildren().addAll(quickActionsSection(), requestsSection(), earningsSection());

        mainGrid.getChildren().addAll(leftColumn, rightColumn);
        content.getChildren().add(mainGrid);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private HBox topActions() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button logout = PremiumUI.ghostButton("← Logout / Back to Coach Login");
        logout.setOnAction(e -> {
            AppSession.logout();
            new CoachLoginView().run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label session = PremiumUI.badge("SIGNED IN • " + AppSession.getDisplayName(), PremiumUI.BLUE);

        row.getChildren().addAll(logout, spacer, session);
        return row;
    }

    private VBox heroSection() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(12);
        text.setPrefWidth(760);

        Label badge = PremiumUI.badge("COACH COMMAND CENTER", PremiumUI.BLUE);
        Label title = PremiumUI.title("Train. Track. Transform athletes.", 34);
        Label subtitle = PremiumUI.subtitle(
                "Manage coaching sessions, students, availability, KYC status and earnings from one premium SportSync coach workspace."
        );

        HBox chips = new HBox(10);
        chips.getChildren().addAll(
                PremiumUI.badge(DemoState.coachApproved ? "KYC VERIFIED" : DemoState.coachSubmitted ? "KYC PENDING" : "KYC REQUIRED", DemoState.coachApproved ? PremiumUI.GREEN : PremiumUI.GOLD),
                PremiumUI.badge("PUNE COACH NETWORK", PremiumUI.BLUE),
                PremiumUI.badge("4.8★ RATING", PremiumUI.GOLD)
        );

        text.getChildren().addAll(badge, title, subtitle, chips);

        VBox liveCard = PremiumUI.card();
        liveCard.setPrefWidth(320);

        Label liveTitle = PremiumUI.title("Today’s Focus", 20);
        Label liveSub = PremiumUI.subtitle("2 confirmed batches, 1 private session request and 3 availability gaps.");

        Button openSessions = PremiumUI.primaryButton("Open Sessions");
        openSessions.setOnAction(e -> new CoachSessionsView().run());

        liveCard.getChildren().addAll(liveTitle, liveSub, openSessions);

        row.getChildren().addAll(text, PremiumUI.spacer(), liveCard);
        hero.getChildren().add(row);
        return hero;
    }

    private HBox metricsSection() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("46", "Active students", PremiumUI.BLUE),
                PremiumUI.statCard("12", "Sessions this week", PremiumUI.GREEN),
                PremiumUI.statCard("₹31K", "Monthly earnings", PremiumUI.PURPLE),
                PremiumUI.statCard("4.8★", "Coach rating", PremiumUI.GOLD),
                PremiumUI.statCard(DemoState.coachApproved ? "Verified" : "Review", "KYC status", DemoState.coachApproved ? PremiumUI.GREEN : PremiumUI.GOLD)
        );
        return row;
    }

    private VBox verificationSection() {
        VBox card = PremiumUI.glassCard();

        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(8);

        Label title = PremiumUI.title("Professional Verification", 22);

        String statusText;
        String color;

        if (DemoState.coachApproved) {
            statusText = "Your coach profile is verified by Admin. All coaching tools are unlocked.";
            color = PremiumUI.GREEN;
        } else if (DemoState.coachSubmitted) {
            statusText = "Your KYC has been submitted and is waiting for Admin approval.";
            color = PremiumUI.GOLD;
        } else {
            statusText = "Complete coach KYC to unlock full coaching tools and public profile visibility.";
            color = PremiumUI.GOLD;
        }

        Label status = PremiumUI.subtitle(statusText);
        Label badge = PremiumUI.badge(DemoState.coachApproved ? "VERIFIED" : DemoState.coachSubmitted ? "PENDING REVIEW" : "ACTION REQUIRED", color);

        text.getChildren().addAll(title, status, badge);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button action = DemoState.coachApproved ? PremiumUI.ghostButton("View KYC Details") : PremiumUI.primaryButton("Complete / Update KYC");
        action.setOnAction(e -> new CoachKYCFormView().run());

        row.getChildren().addAll(text, spacer, action);
        card.getChildren().add(row);

        return card;
    }

    private VBox quickActionsSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button sessions = actionButton("Session Command Center", () -> new CoachSessionsView().run());
        Button students = actionButton("Student Progress", () -> new CoachStudentsView().run());
        Button availability = actionButton("Availability Calendar", () -> new CoachAvailabilityView().run());
        Button earnings = actionButton("Earnings & Payouts", () -> new CoachEarningsView().run());
        Button kyc = actionButton("KYC Form", () -> new CoachKYCFormView().run());

        card.getChildren().addAll(title, sessions, students, availability, earnings, kyc);
        return card;
    }

    private VBox todaySessionsSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Today’s Sessions", "Manage →", () -> new CoachSessionsView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                sessionRow("06:30 AM", "Badminton Footwork Batch", "SmashPoint Court 2", "8 / 10 players", PremiumUI.GREEN),
                sessionRow("05:30 PM", "Cricket Batting Technique", "Greenfield Nets", "6 / 8 players", PremiumUI.BLUE),
                sessionRow("07:30 PM", "1-on-1 Private Session", "Turf Arena Baner", "Pending confirmation", PremiumUI.GOLD)
        );

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox studentProgressSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Student Performance Snapshot", "View Students →", () -> new CoachStudentsView().run());

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);

        grid.add(progressCard("Ishita Kulkarni", "Badminton", "92%", "Excellent attendance"), 0, 0);
        grid.add(progressCard("Arjun Mehta", "Cricket", "88%", "Bowling form improving"), 1, 0);
        grid.add(progressCard("Sneha Rane", "Football", "95%", "Match fitness strong"), 0, 1);
        grid.add(progressCard("Rohan Pawar", "Fitness", "81%", "Needs consistency"), 1, 1);

        card.getChildren().addAll(header, grid);
        return card;
    }

    private VBox requestsSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("New Coaching Requests", 20);

        VBox list = new VBox(10);
        list.getChildren().addAll(
                requestRow("Aarav Sharma", "Football speed session", "₹900"),
                requestRow("Priya Nair", "Badminton smash correction", "₹700"),
                requestRow("Kabir Joshi", "Cricket net practice", "₹700")
        );

        card.getChildren().addAll(title, list);
        return card;
    }

    private VBox earningsSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Earnings Insight", 20);
        Label month = PremiumUI.subtitle("August earnings are 18% higher than last month.");
        Label value = PremiumUI.title("₹31,400", 30);
        value.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        HBox breakdown = new HBox(10);
        breakdown.getChildren().addAll(
                miniStat("Sessions", "₹22K"),
                miniStat("Private", "₹7.5K"),
                miniStat("Bonus", "₹1.9K")
        );

        Button open = PremiumUI.primaryButton("Open Earnings");
        open.setOnAction(e -> new CoachEarningsView().run());

        card.getChildren().addAll(title, month, value, breakdown, open);
        return card;
    }

    private VBox sessionRow(String time, String title, String location, String status, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        Label timeLabel = PremiumUI.badge(time, color);

        VBox text = new VBox(4);
        Label t = PremiumUI.title(title, 16);
        Label sub = PremiumUI.small(location + " • " + status);
        text.getChildren().addAll(t, sub);

        Button view = PremiumUI.ghostButton("View");
        view.setOnAction(e -> new CoachSessionsView().run());

        line.getChildren().addAll(timeLabel, text, PremiumUI.spacer(), view);
        row.getChildren().add(line);
        return row;
    }

    private VBox progressCard(String name, String sport, String score, String note) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(330);

        Label n = PremiumUI.title(name, 16);
        Label s = PremiumUI.small(sport + " • " + note);

        Label pct = PremiumUI.title(score, 26);
        pct.setStyle("-fx-text-fill: " + PremiumUI.BLUE + ";");

        card.getChildren().addAll(n, s, pct);
        return card;
    }

    private VBox requestRow(String name, String request, String amount) {
        VBox box = PremiumUI.card();
        box.setPadding(new Insets(12));

        Label n = PremiumUI.title(name, 15);
        Label r = PremiumUI.small(request + " • " + amount);

        HBox actions = new HBox(8);
        Button accept = PremiumUI.primaryButton("Accept");
        Button reject = PremiumUI.ghostButton("Reject");

        accept.setOnAction(e -> {
            accept.setText("Accepted ✓");
            accept.setDisable(true);
            reject.setDisable(true);
        });

        actions.getChildren().addAll(accept, reject);

        box.getChildren().addAll(n, r, actions);
        return box;
    }

    private VBox miniStat(String title, String value) {
        VBox box = new VBox(3);
        box.setPadding(new Insets(10));
        box.setPrefWidth(95);
        box.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 10px; -fx-border-radius: 10px;");

        Label v = PremiumUI.title(value, 16);
        Label t = PremiumUI.small(title);

        box.getChildren().addAll(v, t);
        return box;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }
}
