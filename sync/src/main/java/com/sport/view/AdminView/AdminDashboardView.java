package com.sport.view.AdminView;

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
import javafx.scene.layout.*;

public class AdminDashboardView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requireAdminAccess()) {
            return;
        }

        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        content.getChildren().add(topActions());
        content.getChildren().add(heroSection());
        content.getChildren().add(metricsSection());

        HBox body = new HBox(20);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(760);
        left.getChildren().addAll(verificationQueueSection(), platformActivitySection());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(adminToolsSection(), systemHealthSection(), trustSafetySection());

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private HBox topActions() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button logout = PremiumUI.ghostButton("← Logout / Back to Admin Login");
        logout.setOnAction(e -> {
            AppSession.logout();
            new AdminLoginView().run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label session = PremiumUI.badge("ADMIN SESSION • " + AppSession.getDisplayName(), PremiumUI.RED);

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

        Label badge = PremiumUI.badge("ADMIN CONTROL ROOM", PremiumUI.RED);
        Label title = PremiumUI.title("Platform operations and trust center.", 34);
        Label subtitle = PremiumUI.subtitle(
                "Monitor users, bookings, venues, coaches, verification requests, reports and system health from one premium admin dashboard."
        );

        HBox chips = new HBox(10);
        chips.getChildren().addAll(
                PremiumUI.badge("SECURE ACCESS", PremiumUI.RED),
                PremiumUI.badge("LIVE VERIFICATION DESK", PremiumUI.GOLD),
                PremiumUI.badge("PLATFORM HEALTH 99.9%", PremiumUI.GREEN)
        );

        text.getChildren().addAll(badge, title, subtitle, chips);

        VBox panel = PremiumUI.card();
        panel.setPrefWidth(330);

        Label panelTitle = PremiumUI.title("Admin Priority", 20);
        Label panelSub = PremiumUI.subtitle("Review pending KYC and venue onboarding requests before demo presentation.");

        Button openDesk = PremiumUI.primaryButton("Open Verification Desk");
        openDesk.setOnAction(e -> new VerificationDeskView().run());

        panel.getChildren().addAll(panelTitle, panelSub, openDesk);

        row.getChildren().addAll(text, PremiumUI.spacer(), panel);
        hero.getChildren().add(row);

        return hero;
    }

    private HBox metricsSection() {
        int pending = 0;
        if (DemoState.coachSubmitted && !DemoState.coachApproved) {
            pending++;
        }
        if (DemoState.partnerSubmitted && !DemoState.partnerApproved) {
            pending++;
        }

        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("1,420", "Players", PremiumUI.BLUE),
                PremiumUI.statCard("120", "Coaches", PremiumUI.GREEN),
                PremiumUI.statCard("230", "Partners", PremiumUI.PURPLE),
                PremiumUI.statCard("₹48L", "Platform GMV", PremiumUI.GOLD),
                PremiumUI.statCard(String.valueOf(pending), "Pending reviews", pending == 0 ? PremiumUI.GREEN : PremiumUI.RED)
        );
        return row;
    }

    private VBox adminToolsSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Admin Tools", 20);

        Button verification = actionButton("Verification Desk", () -> new VerificationDeskView().run());
        Button users = actionButton("User Management", () -> new UserManagementView().run());

        Button refresh = PremiumUI.ghostButton("Refresh Dashboard");
        refresh.setMaxWidth(Double.MAX_VALUE);
        refresh.setOnAction(e -> run());

        card.getChildren().addAll(title, verification, users, refresh);
        return card;
    }

    private VBox verificationQueueSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Verification Queue", "Open desk →", () -> new VerificationDeskView().run());

        VBox list = new VBox(12);
        list.getChildren().addAll(
                verificationRow(
                        "Coach KYC",
                        DemoState.coachSubmitted,
                        DemoState.coachApproved,
                        "Professional coach identity, certificate and sport expertise review.",
                        () -> {
                            DemoState.approve("COACH");
                            run();
                        }
                ),
                verificationRow(
                        "Partner + Venue",
                        DemoState.partnerSubmitted,
                        DemoState.partnerApproved,
                        "Business owner, venue details, pricing and listing verification.",
                        () -> {
                            DemoState.approve("PARTNER");
                            run();
                        }
                )
        );

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox platformActivitySection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Recent Platform Activity", 20);

        VBox list = new VBox(12);
        list.getChildren().addAll(
                activityRow("Booking created", "Aarav Sharma booked Turf Arena Baner for ₹1,125.", "2 minutes ago", PremiumUI.GREEN),
                activityRow("Partner onboarding", DemoState.partnerSubmitted ? "Partner application submitted for Admin review." : "No partner request submitted yet.", "Today", DemoState.partnerSubmitted ? PremiumUI.GOLD : PremiumUI.BLUE),
                activityRow("Coach KYC", DemoState.coachSubmitted ? "Coach KYC request is available in queue." : "No coach KYC request submitted yet.", "Today", DemoState.coachSubmitted ? PremiumUI.GOLD : PremiumUI.BLUE),
                activityRow("Payment success", "Demo checkout completed through secure payment flow.", "Today", PremiumUI.GREEN),
                activityRow("Player login", "Player portal access verified through protected route.", "Today", PremiumUI.BLUE)
        );

        card.getChildren().addAll(title, list);
        return card;
    }

    private VBox systemHealthSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("System Health", 20);

        card.getChildren().addAll(
                title,
                healthRow("JavaFX UI", "Running", PremiumUI.GREEN),
                healthRow("Maven build", "Success", PremiumUI.GREEN),
                healthRow("DAO layer", "Active demo", PremiumUI.BLUE),
                healthRow("Firestore", "Planned", PremiumUI.GOLD),
                healthRow("Stage rule", "Single Stage", PremiumUI.GREEN)
        );

        return card;
    }

    private VBox trustSafetySection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Trust & Safety", 20);
        Label sub = PremiumUI.subtitle("Monitor reports, complaints, venue quality, user access and suspicious activity.");

        Button review = PremiumUI.primaryButton("Review Reports");
        review.setOnAction(e -> {
            review.setText("No critical reports ✓");
            review.setDisable(true);
        });

        card.getChildren().addAll(
                title,
                sub,
                safetyStat("Open complaints", "3"),
                safetyStat("Venue flags", "1"),
                safetyStat("User reports", "2"),
                review
        );

        return card;
    }

    private VBox verificationRow(String type, boolean submitted, boolean approved, String desc, Runnable approveAction) {
        VBox box = PremiumUI.card();
        box.setPadding(new Insets(16));

        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(6);

        String statusText;
        String color;

        if (approved) {
            statusText = "VERIFIED";
            color = PremiumUI.GREEN;
        } else if (submitted) {
            statusText = "PENDING REVIEW";
            color = PremiumUI.GOLD;
        } else {
            statusText = "NO REQUEST";
            color = PremiumUI.BLUE;
        }

        Label badge = PremiumUI.badge(statusText, color);
        Label title = PremiumUI.title(type, 18);
        Label d = PremiumUI.subtitle(desc);

        text.getChildren().addAll(badge, title, d);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button approve = approved ? PremiumUI.ghostButton("Approved ✓") : submitted ? PremiumUI.primaryButton("Approve Request") : PremiumUI.ghostButton("Waiting");
        approve.setDisable(approved || !submitted);
        approve.setOnAction(e -> approveAction.run());

        row.getChildren().addAll(text, spacer, approve);
        box.getChildren().add(row);
        return box;
    }

    private VBox activityRow(String title, String desc, String time, String color) {
        VBox box = PremiumUI.card();
        box.setPadding(new Insets(14));

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 20px;");

        VBox text = new VBox(4);
        Label t = PremiumUI.title(title, 16);
        Label d = PremiumUI.small(desc);
        Label tm = PremiumUI.small(time);

        text.getChildren().addAll(t, d, tm);

        row.getChildren().addAll(dot, text);
        box.getChildren().add(row);
        return box;
    }

    private HBox healthRow(String key, String value, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.badge(value, color);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private HBox safetyStat(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 18);
        v.setStyle("-fx-text-fill: " + PremiumUI.RED + ";");

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }
}
