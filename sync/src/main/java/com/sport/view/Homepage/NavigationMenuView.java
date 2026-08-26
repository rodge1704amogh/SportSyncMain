package com.sport.view.Homepage;

import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.BusinessView.PartnerLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.PlayerView.PlayerDashboardView;
import com.sport.view.PlayerView.PlayerLoginView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class NavigationMenuView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Back to Home");
        back.setOnAction(e -> new HomeView().run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label sessionBadge;
        if (AppSession.isLoggedIn()) {
            sessionBadge = PremiumUI.badge("SIGNED IN • " + AppSession.getRole() + " • " + AppSession.getDisplayName(), PremiumUI.BLUE);
        } else {
            sessionBadge = PremiumUI.badge("GUEST MODE", PremiumUI.GOLD);
        }

        top.getChildren().addAll(back, spacer, sessionBadge);

        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        Label badge = PremiumUI.badge("SPORTSYNC NAVIGATION HUB", PremiumUI.BLUE);
        Label title = PremiumUI.title("Premium command menu", 34);
        Label subtitle = PremiumUI.subtitle(
                "Access every SportSync module from one clean dashboard-style menu instead of overcrowding the top navbar."
        );

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard("4", "User roles", PremiumUI.BLUE),
                PremiumUI.statCard("26+", "Player screens", PremiumUI.GREEN),
                PremiumUI.statCard("DAO", "Architecture", PremiumUI.PURPLE),
                PremiumUI.statCard("JavaFX", "Frontend", PremiumUI.GOLD)
        );

        hero.getChildren().addAll(badge, title, subtitle, stats);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox playerPanel = modulePanel(
                "Player Experience",
                "Discovery, booking, payment, profile and player account features.",
                PremiumUI.GREEN
        );

        playerPanel.getChildren().addAll(
                menuRow("Home", "Public landing page and platform overview.", "Public", "Open", () -> new HomeView().run(), PremiumUI.BLUE),
                menuRow("Explore Venues", "Search and filter premium sports venues.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new ExploreView().run()), PremiumUI.GREEN),
                menuRow("Sports", "Browse sports categories and available experiences.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new SportsView().run()), PremiumUI.GREEN),
                menuRow("Coaches", "Find certified coaches and training sessions.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new CoachesView().run()), PremiumUI.GREEN),
                menuRow("Tournaments", "Register teams and view upcoming leagues.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new TournamentsView().run()), PremiumUI.GREEN),
                menuRow("My Bookings", "View confirmed bookings, passes and payments.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new BookingsView().run()), PremiumUI.GREEN),
                menuRow("Notifications", "Booking alerts, reminders and coach updates.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new NotificationCenterView().run()), PremiumUI.BLUE),
                menuRow("Profile", "Manage player profile and session details.", "Player", "Open", () -> AuthGuard.requirePlayer(() -> new ProfileView().run()), PremiumUI.BLUE)
        );

        VBox rolePanel = modulePanel(
                "Role Consoles",
                "Dedicated dashboards for SportSync stakeholders.",
                PremiumUI.PURPLE
        );

        rolePanel.getChildren().addAll(
                menuRow("Player Dashboard", "Overview, active bookings and reward points.", "Player", "Open", () -> {
                    if ("PLAYER".equalsIgnoreCase(AppSession.getRole())) {
                        new PlayerDashboardView().run();
                    } else {
                        new PlayerLoginView().run();
                    }
                }, PremiumUI.GREEN),

                menuRow("Coach Console", "KYC, sessions, students, availability and earnings.", "Coach", "Open", () -> {
                    if ("COACH".equalsIgnoreCase(AppSession.getRole())) {
                        new com.sport.view.CoachView.CoachDashboardView().run();
                    } else {
                        new CoachLoginView().run();
                    }
                }, "#1f6feb"),

                menuRow("Partner Console", "Venue onboarding, bookings, slots, pricing and revenue.", "Partner", "Open", () -> {
                    if ("PARTNER".equalsIgnoreCase(AppSession.getRole())) {
                        new com.sport.view.BusinessView.PartnerDashboardView().run();
                    } else {
                        new PartnerLoginView().run();
                    }
                }, PremiumUI.PURPLE),

                menuRow("Admin Control Room", "Users, verification desk and platform operations.", "Admin", "Open", () -> {
                    if ("ADMIN".equalsIgnoreCase(AppSession.getRole())) {
                        new com.sport.view.AdminView.AdminDashboardView().run();
                    } else {
                        new AdminLoginView().run();
                    }
                }, PremiumUI.RED)
        );

        VBox demoPanel = modulePanel(
                "Presentation Demo Flow",
                "Use this during viva to show connected workflows.",
                PremiumUI.GOLD
        );

        demoPanel.getChildren().addAll(
                demoStep("1", "Player books venue", "Player Login → Explore → Book Slot → Payment → Confirmation."),
                demoStep("2", "Coach submits KYC", "Coach Login → KYC Form → Submit for Admin approval."),
                demoStep("3", "Partner submits venue", "Partner Login → Venue Onboarding → Submit."),
                demoStep("4", "Admin approves requests", "Admin Login → Verification Desk → Approve Coach/Partner."),
                demoStep("5", "Dashboards update", "Coach/Partner dashboards show verified or live status.")
        );

        body.getChildren().addAll(playerPanel, rolePanel);

        content.getChildren().addAll(top, hero, body, demoPanel);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private VBox modulePanel(String titleText, String subtitleText, String color) {
        VBox panel = PremiumUI.card();
        panel.setPrefWidth(570);

        Label badge = PremiumUI.badge(titleText.toUpperCase(), color);
        Label title = PremiumUI.title(titleText, 24);
        Label subtitle = PremiumUI.subtitle(subtitleText);

        panel.getChildren().addAll(badge, title, subtitle, tableHeader());
        return panel;
    }

    private HBox tableHeader() {
        HBox header = new HBox(12);
        header.setPadding(new Insets(10, 12, 10, 12));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 10px; -fx-border-radius: 10px;");

        header.getChildren().addAll(
                headerLabel("MODULE", 145),
                headerLabel("DESCRIPTION", 235),
                headerLabel("ACCESS", 80),
                headerLabel("ACTION", 75)
        );

        return header;
    }

    private Label headerLabel(String text, int width) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
        return label;
    }

    private HBox menuRow(String module, String description, String access, String actionText, Runnable action, String color) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(12));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #111827; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        Label moduleLabel = new Label(module);
        moduleLabel.setPrefWidth(145);
        moduleLabel.setWrapText(true);
        moduleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        moduleLabel.setStyle("-fx-text-fill: " + PremiumUI.TEXT + ";");

        Label descLabel = new Label(description);
        descLabel.setPrefWidth(235);
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: " + PremiumUI.MUTED + "; -fx-font-size: 12px;");

        Label accessLabel = PremiumUI.badge(access, color);
        accessLabel.setPrefWidth(80);

        Button actionBtn = new Button(actionText);
        actionBtn.setPrefWidth(78);
        actionBtn.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 7 10;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;"
        );
        actionBtn.setOnAction(e -> action.run());

        row.getChildren().addAll(moduleLabel, descLabel, accessLabel, actionBtn);

        row.setOnMouseEntered(e -> {
            row.setScaleX(1.01);
            row.setScaleY(1.01);
        });

        row.setOnMouseExited(e -> {
            row.setScaleX(1.0);
            row.setScaleY(1.0);
        });

        return row;
    }

    private VBox demoStep(String number, String title, String desc) {
        VBox card = PremiumUI.card();
        card.setPadding(new Insets(14));

        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);

        Label num = new Label(number);
        num.setAlignment(Pos.CENTER);
        num.setPrefSize(38, 38);
        num.setStyle(
                "-fx-background-color: " + PremiumUI.BLUE + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-background-radius: 20px;"
        );

        VBox text = new VBox(4);
        Label t = PremiumUI.title(title, 16);
        Label d = PremiumUI.small(desc);
        text.getChildren().addAll(t, d);

        row.getChildren().addAll(num, text);
        card.getChildren().add(row);

        return card;
    }
}
