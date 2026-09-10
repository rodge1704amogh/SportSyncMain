package com.sport.view.PlayerView;

import com.sport.controller.PlayerController.PlayerController;
import com.sport.model.PlayerModel.PlayerModel;
import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.BusinessView.PartnerLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.HomeView;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PasswordFieldBox;
import com.sport.view.Shared.ForgotPasswordDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerLoginView implements Runnable {

    @Override
    public void run() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 50, 35, 50));
        page.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = ghostLink("← Back to Home");
        backBtn.setOnAction(e -> new HomeView().run());
        topBar.getChildren().add(backBtn);

        HBox main = new HBox(26);
        main.setAlignment(Pos.TOP_CENTER);

        VBox left = heroPanel(
                "PLAYER ACCESS",
                "Book faster. Play smarter.",
                "Login to unlock venue booking, coaching sessions, tournament registration, payment receipts and your personal sports dashboard.",
                "#238636"
        );

        left.getChildren().addAll(
                feature("✓ Protected venue booking and payment flow"),
                feature("✓ My Bookings with confirmed digital passes"),
                feature("✓ Coach marketplace and session requests"),
                feature("✓ Tournament registration and sports discovery"),
                feature("✓ Personal player dashboard with activity stats")
        );

        HBox quickStats = new HBox(14);
        quickStats.getChildren().addAll(
                stat(com.sport.controller.StatsController.PlatformStats.venueLabel(), "Venues"),
                stat(com.sport.controller.StatsController.PlatformStats.coachesLabel(), "Coaches"),
                stat(com.sport.controller.StatsController.PlatformStats.bookingsLabel(), "Bookings")
        );
        left.getChildren().add(quickStats);

        VBox card = loginCard();

        Label title = new Label("Player Login");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Access your SportSync player account.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Label msg = new Label();
        msg.setWrapText(true);
        String notice = AppSession.consumeLoginNotice();
        if (notice != null && !notice.isBlank()) {
            msg.setText(notice);
            msg.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 12px; -fx-font-weight: bold;");
        }

        // No pre-filled demo identity: the user types their own account.
        TextField txtEmail = input("Email Address", "");
        PasswordFieldBox txtPass = password("Password", "");

        // Player-specific Terms & Conditions - sign-in is blocked until accepted (once per account/version).
        com.sport.view.Shared.TermsAndConditions.Gate terms = com.sport.view.Shared.TermsAndConditions.gate("PLAYER");
        txtEmail.focusedProperty().addListener((obs, was, now) -> {
            if (!now) {
                terms.syncWithAccount(txtEmail.getText());
            }
        });

        Button loginBtn = primaryButton("Sign In as Player");
        loginBtn.setOnAction(e -> {
            String email = txtEmail.getText().trim();
            String password = txtPass.getText().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showError(msg, "Please enter email and password.");
                return;
            }

            if (!terms.check(email, msg)) {
                return;
            }

            if (PlayerController.login(email, password)) {
                PlayerModel player = PlayerController.getPlayerByEmail(email);
                String playerName = player != null ? player.getName() : "Player";
                terms.record(email);
                AppSession.login("PLAYER", playerName, email);
                com.sport.view.Shared.WelcomeOverlay.resetForNewLogin();

                Runnable pendingAction = AppSession.consumePendingPlayerAction();
                if (pendingAction != null) {
                    pendingAction.run();
                } else {
                    new PlayerDashboardView().run();
                }
                com.sport.view.Shared.WelcomeOverlay.playAfterLogin("PLAYER", playerName);
            } else {
                showError(msg, "Invalid email or password. Check your details, use 'Forgot password?' or create a new account.");
            }
        });

        HBox formActions = new HBox(10);
        Button clearBtn = secondaryButton("Clear");
        clearBtn.setOnAction(e -> {
            txtEmail.clear();
            txtPass.clear();
            msg.setText("");
        });

        formActions.getChildren().addAll(clearBtn);

        Button registerBtn = outlineButton("Create New Player Account");
        registerBtn.setOnAction(e -> new PlayerRegisterView().run());

        Button forgotBtn = textButton("Forgot password?");
        forgotBtn.setOnAction(e -> ForgotPasswordDialog.open("PLAYER", txtEmail.getText(), resetEmail -> {
            txtEmail.setText(resetEmail);
            txtPass.clear();
            msg.setText("Password updated - sign in with your new password.");
            msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px; -fx-font-weight: bold;");
        }));

        VBox switchBox = switchRoleBox();

        card.getChildren().addAll(
                title,
                subtitle,
                fieldLabel("Email"), txtEmail,
                fieldLabel("Password"), txtPass,
                terms.node(),
                msg,
                loginBtn,
                formActions,
                registerBtn,
                forgotBtn,
                divider(),
                switchBox
        );

        main.getChildren().addAll(left, card);
        page.getChildren().addAll(topBar, main);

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
        Button coach = smallPill("Coach", "#1f6feb");
        coach.setOnAction(e -> new CoachLoginView().run());

        Button partner = smallPill("Partner", "#8957e5");
        partner.setOnAction(e -> new PartnerLoginView().run());

        Button admin = smallPill("Admin", "#da3633");
        admin.setOnAction(e -> new AdminLoginView().run());

        row.getChildren().addAll(coach, partner, admin);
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
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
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
        label.setWrapText(true);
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
        button.setStyle("-fx-background-color: #238636; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 18; -fx-background-radius: 8px; -fx-cursor: hand;");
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

    private Button textButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-padding: 4 0; -fx-cursor: hand;");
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
