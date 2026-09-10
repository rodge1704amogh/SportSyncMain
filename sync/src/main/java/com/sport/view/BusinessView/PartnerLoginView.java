package com.sport.view.BusinessView;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.HomeView;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.PlayerView.PlayerLoginView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PasswordFieldBox;
import com.sport.view.Shared.ForgotPasswordDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PartnerLoginView implements Runnable {

    @Override
    public void run() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 50, 35, 50));
        page.setStyle("-fx-background-color: #0d1117;");

        Button backBtn = ghostLink("← Back to Home");
        backBtn.setOnAction(e -> new HomeView().run());

        HBox main = new HBox(26);
        main.setAlignment(Pos.TOP_CENTER);

        VBox left = heroPanel(
                "PARTNER CONSOLE",
                "Your venue. Your slots. Your revenue.",
                "Login to manage venues, availability, pricing, bookings, verification status, revenue and settlement payouts.",
                "#8957e5"
        );

        left.getChildren().addAll(
                feature("✓ Partner and venue onboarding flow"),
                feature("✓ Admin verification before venue goes live"),
                feature("✓ Slot availability and pricing controls"),
                feature("✓ Booking request tracking and revenue dashboard"),
                feature("✓ Professional venue management console")
        );

        HBox stats = new HBox(14);
        stats.getChildren().addAll(
                stat(com.sport.controller.StatsController.PlatformStats.venueLabel(), "Venues live"),
                stat(com.sport.controller.StatsController.PlatformStats.revenueLabel(), "Collected"),
                stat(com.sport.controller.StatsController.PlatformStats.occupancyPercent() + "%", "Venues booked")
        );
        left.getChildren().add(stats);

        VBox card = loginCard();

        Label title = new Label("Partner Login");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Manage your sports venue business.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        // No pre-filled demo identity: the partner types their own account.
        TextField txtEmail = input("Business Email", "");
        PasswordFieldBox txtPass = password("Password", "");
        Label msg = new Label();
        msg.setWrapText(true);

        // Partner-specific Terms & Conditions - sign-in is blocked until accepted (once per account/version).
        com.sport.view.Shared.TermsAndConditions.Gate terms = com.sport.view.Shared.TermsAndConditions.gate("PARTNER");
        txtEmail.focusedProperty().addListener((obs, was, now) -> {
            if (!now) {
                terms.syncWithAccount(txtEmail.getText());
            }
        });

        Button loginBtn = primaryButton("Access Partner Console");
        loginBtn.setOnAction(e -> {
            String email = txtEmail.getText().trim();
            String pass = txtPass.getText().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                showError(msg, "Please enter business email and password.");
                return;
            }

            if (!terms.check(email, msg)) {
                return;
            }

            BusinessModel business = BusinessController.authenticate(email, pass);

            if (business != null) {
                terms.record(business.getEmail());
                AppSession.login("PARTNER", business.getOwnerName(), business.getEmail());
                com.sport.view.Shared.WelcomeOverlay.resetForNewLogin();
                new PartnerDashboardView().run();
                com.sport.view.Shared.WelcomeOverlay.playAfterLogin("PARTNER", business.getOwnerName());
            } else {
                showError(msg, "Invalid email or password. New partner? Start venue onboarding below - your login works once the admin approves the venue.");
            }
        });

        HBox quick = new HBox(10);
        Button clearBtn = secondaryButton("Clear");
        clearBtn.setOnAction(e -> {
            txtEmail.clear();
            txtPass.clear();
            msg.setText("");
        });

        Button helpBtn = secondaryButton("Help");
        helpBtn.setOnAction(e -> info("Partner Login Help",
                "Sign in with the business email and password you chose during venue onboarding. "
                + "Your console opens once the SportSync admin has approved the venue. "
                + "Forgot the password? Use 'Forgot password?' below to reset it with a one-time code."));

        quick.getChildren().addAll(clearBtn, helpBtn);

        Button onboardBtn = outlineButton("New Partner? Start Venue Onboarding");
        onboardBtn.setOnAction(e -> new PartnerOnboardingView().run());

        VBox switchBox = switchRoleBox();

        Button forgotBtn = new Button("Forgot password?");
        forgotBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-padding: 4 0; -fx-cursor: hand;");
        forgotBtn.setOnAction(e -> ForgotPasswordDialog.open("PARTNER", txtEmail.getText(), resetEmail -> {
            txtEmail.setText(resetEmail);
            txtPass.clear();
            msg.setText("Password updated - sign in with your new password.");
            msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px; -fx-font-weight: bold;");
        }));

        card.getChildren().addAll(
                title,
                subtitle,
                fieldLabel("Email"), txtEmail,
                fieldLabel("Password"), txtPass,
                terms.node(),
                msg,
                loginBtn,
                quick,
                onboardBtn,
                forgotBtn,
                divider(),
                switchBox
        );

        main.getChildren().addAll(left, card);
        page.getChildren().addAll(backBtn, main);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private VBox switchRoleBox() {
        VBox box = new VBox(10);
        Label label = new Label("Switch Portal");
        label.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox row = new HBox(8);
        Button player = smallPill("Player", "#238636");
        player.setOnAction(e -> new PlayerLoginView().run());

        Button coach = smallPill("Coach", "#1f6feb");
        coach.setOnAction(e -> new CoachLoginView().run());

        Button admin = smallPill("Admin", "#da3633");
        admin.setOnAction(e -> new AdminLoginView().run());

        row.getChildren().addAll(player, coach, admin);
        box.getChildren().addAll(label, row);
        return box;
    }

    private VBox heroPanel(String badge, String title, String desc, String accent) {
        VBox box = new VBox(16);
        box.setPrefWidth(560);
        box.setPadding(new Insets(32));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 18px; -fx-border-radius: 18px;");

        Label b = new Label(badge);
        b.setStyle("-fx-background-color: #21262d; -fx-text-fill: " + accent + "; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 5 12; -fx-background-radius: 14px;");

        Label t = new Label(title);
        t.setWrapText(true);
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        t.setStyle("-fx-text-fill: #c9d1d9;");

        Label d = new Label(desc);
        d.setWrapText(true);
        d.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        box.getChildren().addAll(b, t, d);
        return box;
    }

    private VBox loginCard() {
        VBox card = new VBox(14);
        card.setPrefWidth(440);
        card.setPadding(new Insets(28));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 18px; -fx-border-radius: 18px;");
        return card;
    }

    private Label feature(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
        return label;
    }

    private VBox stat(String value, String label) {
        VBox box = new VBox(3);
        box.setPrefWidth(150);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");
        Label v = new Label(value);
        v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        v.setStyle("-fx-text-fill: #8957e5;");
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
        box.getChildren().addAll(v, l);
        return box;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-font-size: 13px;");
        return label;
    }

    private TextField input(String prompt, String value) {
        TextField field = new TextField(value);
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681; -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 12;");
        return field;
    }

    /** Password input with a Show / Hide eye toggle (shared component). */
    private PasswordFieldBox password(String prompt, String value) {
        PasswordFieldBox field = new PasswordFieldBox(value);
        field.setPromptText(prompt);
        return field;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #8957e5; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 18; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #21262d; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-padding: 8 12; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button outlineButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #8957e5; -fx-border-color: #8957e5; -fx-font-weight: bold; -fx-padding: 10 16; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button ghostLink(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-cursor: hand;");
        return button;
    }

    private Button smallPill(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 14px; -fx-padding: 6 12; -fx-cursor: hand;");
        return button;
    }

    private Region divider() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setStyle("-fx-background-color: #30363d;");
        return r;
    }

    private void showError(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 12px; -fx-font-weight: bold;");
    }

    private void info(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        com.sport.view.Shared.AppTheme.own(alert);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
