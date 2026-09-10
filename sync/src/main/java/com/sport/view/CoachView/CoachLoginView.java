package com.sport.view.CoachView;

import com.sport.controller.CoachController.CoachController;
import com.sport.model.CoachModel.CoachModel;
import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.BusinessView.PartnerLoginView;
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

public class CoachLoginView implements Runnable {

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
                "COACH PORTAL",
                "Train athletes. Manage sessions. Grow earnings.",
                "Login to manage your coaching profile, KYC verification, availability calendar, session requests, students and earnings.",
                "#1f6feb"
        );

        left.getChildren().addAll(
                feature("✓ Coach KYC and verification workflow"),
                feature("✓ Availability and session management"),
                feature("✓ Student list and performance tracking"),
                feature("✓ Earnings, payouts and coaching statistics"),
                feature("✓ Admin approval flow for professional trust")
        );

        HBox stats = new HBox(14);
        stats.getChildren().addAll(
                stat(com.sport.controller.StatsController.PlatformStats.bookingsLabel(), "Sessions booked"),
                stat(com.sport.controller.StatsController.PlatformStats.coachesLabel(), "Coaches"),
                stat(com.sport.controller.StatsController.PlatformStats.ratingLabel() + "★", "Avg rating")
        );
        left.getChildren().add(stats);

        VBox card = loginCard();

        Label title = new Label("Coach Login");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Access your professional coaching console.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        // No pre-filled demo identity: the coach types their own account.
        TextField txtEmail = input("Coach Email", "");
        PasswordFieldBox txtPass = password("Password", "");
        Label msg = new Label();
        msg.setWrapText(true);

        // Coach-specific Terms & Conditions - sign-in is blocked until accepted (once per account/version).
        com.sport.view.Shared.TermsAndConditions.Gate terms = com.sport.view.Shared.TermsAndConditions.gate("COACH");
        txtEmail.focusedProperty().addListener((obs, was, now) -> {
            if (!now) {
                terms.syncWithAccount(txtEmail.getText());
            }
        });

        Button loginBtn = primaryButton("Access Coach Console");
        loginBtn.setOnAction(e -> {
            String email = txtEmail.getText().trim();
            String pass = txtPass.getText().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                showError(msg, "Please enter coach email and password.");
                return;
            }

            if (!terms.check(email, msg)) {
                return;
            }

            CoachModel coach = CoachController.authenticate(email, pass);

            if (coach != null) {
                terms.record(coach.getEmail());
                AppSession.login("COACH", coach.getName(), coach.getEmail());
                com.sport.view.Shared.WelcomeOverlay.resetForNewLogin();
                new CoachDashboardView().run();
                com.sport.view.Shared.WelcomeOverlay.playAfterLogin("COACH", coach.getName());
            } else {
                showError(msg, "Invalid email or password. New coach? Submit the KYC application below - your login works once the admin approves it.");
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
        helpBtn.setOnAction(e -> info("Coach Login Help",
                "Sign in with the email and password you chose on your KYC application. "
                + "Your console opens once the SportSync admin has approved the application. "
                + "Forgot the password? Use 'Forgot password?' below to reset it with a one-time code."));

        quick.getChildren().addAll(clearBtn, helpBtn);

        Button kycBtn = outlineButton("New Coach? Fill KYC Application");
        kycBtn.setOnAction(e -> new CoachKYCFormView().run());

        VBox switchBox = switchRoleBox();

        Button forgotBtn = new Button("Forgot password?");
        forgotBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-padding: 4 0; -fx-cursor: hand;");
        forgotBtn.setOnAction(e -> ForgotPasswordDialog.open("COACH", txtEmail.getText(), resetEmail -> {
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
                kycBtn,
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

        Button partner = smallPill("Partner", "#8957e5");
        partner.setOnAction(e -> new PartnerLoginView().run());

        Button admin = smallPill("Admin", "#da3633");
        admin.setOnAction(e -> new AdminLoginView().run());

        row.getChildren().addAll(player, partner, admin);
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
        v.setStyle("-fx-text-fill: #58a6ff;");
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
        button.setStyle("-fx-background-color: #1f6feb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 18; -fx-background-radius: 8px; -fx-cursor: hand;");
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
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-border-color: #58a6ff; -fx-font-weight: bold; -fx-padding: 10 16; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-cursor: hand;");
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
