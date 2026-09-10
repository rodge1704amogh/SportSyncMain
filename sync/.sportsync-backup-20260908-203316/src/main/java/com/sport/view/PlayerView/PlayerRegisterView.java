package com.sport.view.PlayerView;

import com.sport.controller.PlayerController.PlayerController;
import com.sport.model.PlayerModel.PlayerModel;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PasswordFieldBox;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerRegisterView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton("← Back to Player Login");
        back.setOnAction(e -> new PlayerLoginView().run());

        HBox body = new HBox(26);
        body.setAlignment(Pos.TOP_CENTER);

        VBox left = PremiumUI.glassCard();
        left.setPrefWidth(560);
        left.setPadding(new Insets(30));

        Label badge = PremiumUI.badge("PLAYER REGISTRATION", PremiumUI.GREEN);
        Label title = PremiumUI.title("Create your SportSync player account", 34);
        Label subtitle = PremiumUI.subtitle(
                "Your preferred sport is now selected by you and stored correctly in the PlayerModel and Firestore players collection."
        );

        left.getChildren().addAll(
                badge,
                title,
                subtitle,
                feature("✓ Book premium sports venues"),
                feature("✓ Track your booking history"),
                feature("✓ Register for tournaments"),
                feature("✓ Book coach sessions"),
                feature("✓ Build your sports profile")
        );

        VBox card = PremiumUI.card();
        card.setPrefWidth(460);
        card.setPadding(new Insets(28));

        Label formTitle = PremiumUI.title("Player Details", 26);
        Label formSub = PremiumUI.subtitle("Fill all details to create a demo player account.");

        TextField txtName = input("Full Name");
        TextField txtEmail = input("Email Address");
        TextField txtPhone = input("Phone Number");

        ComboBox<String> sportCombo = new ComboBox<>();
        sportCombo.getItems().addAll(
                "Football",
                "Cricket",
                "Badminton",
                "Tennis",
                "Swimming",
                "Basketball",
                "Pickleball",
                "Fitness",
                "Gaming"
        );
        sportCombo.setPromptText("Select Preferred Sport");
        styleControl(sportCombo);

        PasswordFieldBox txtPass = password("Password");
        PasswordFieldBox txtConfirm = password("Confirm Password");

        Label msg = new Label();
        msg.setWrapText(true);

        // Same player Terms & Conditions as the login screen - creating an account signs you in.
        com.sport.view.Shared.TermsAndConditions.Gate terms = com.sport.view.Shared.TermsAndConditions.gate("PLAYER");

        Button submit = PremiumUI.primaryButton("Create Player Account");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim().toLowerCase();
            String phone = txtPhone.getText().trim();
            String sport = sportCombo.getValue();
            String password = txtPass.getText().trim();
            String confirm = txtConfirm.getText().trim();

            msg.setText("");

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || sport == null || sport.isBlank()
                    || password.isEmpty() || confirm.isEmpty()) {
                showError(msg, "Please complete all fields including preferred sport.");
                return;
            }

            if (!email.contains("@") || !email.contains(".")) {
                showError(msg, "Please enter a valid email address.");
                return;
            }

            String digitsOnly = phone.replaceAll("[^0-9]", "");
            if (digitsOnly.length() < 10) {
                showError(msg, "Please enter a valid phone number with at least 10 digits.");
                return;
            }

            if (password.length() < 6) {
                showError(msg, "Password must be at least 6 characters.");
                return;
            }

            if (!password.equals(confirm)) {
                showError(msg, "Password and confirm password do not match.");
                return;
            }

            if (PlayerController.getPlayerByEmail(email) != null) {
                showError(msg, "This email is already registered. Please login instead.");
                return;
            }

            if (!terms.check(email, msg)) {
                return;
            }

            int id = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);

            PlayerModel newPlayer = new PlayerModel(
                    id,
                    name,
                    email,
                    phone,
                    sport,
                    password
            );

            PlayerController.addPlayer(newPlayer);
            terms.record(newPlayer.getEmail());
            com.sport.controller.NotificationController.Notify.welcomePlayer(newPlayer.getName(), newPlayer.getEmail());
            AppSession.login("PLAYER", newPlayer.getName(), newPlayer.getEmail());
            com.sport.view.Shared.WelcomeOverlay.resetForNewLogin();

            Runnable pendingAction = AppSession.consumePendingPlayerAction();
            if (pendingAction != null) {
                pendingAction.run();
            } else {
                new PlayerDashboardView().run();
            }
            com.sport.view.Shared.WelcomeOverlay.playAfterLogin("PLAYER", newPlayer.getName());
        });

        Button login = PremiumUI.ghostButton("Already have an account? Login");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(e -> new PlayerLoginView().run());

        card.getChildren().addAll(
                formTitle,
                formSub,
                fieldLabel("Full Name"),
                txtName,
                fieldLabel("Email Address"),
                txtEmail,
                fieldLabel("Phone Number"),
                txtPhone,
                fieldLabel("Preferred Sport"),
                sportCombo,
                fieldLabel("Password"),
                txtPass,
                fieldLabel("Confirm Password"),
                txtConfirm,
                terms.node(),
                msg,
                submit,
                login
        );

        body.getChildren().addAll(left, card);
        content.getChildren().addAll(back, body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private Label feature(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 14px;");
        return label;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private TextField input(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(
                "-fx-background-color: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-prompt-text-fill: #6e7681;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 10 12;"
        );
        return field;
    }

    /** Password input with a Show / Hide eye toggle (shared component). */
    private PasswordFieldBox password(String prompt) {
        PasswordFieldBox field = new PasswordFieldBox();
        field.setPromptText(prompt);
        return field;
    }

    private void styleControl(Control control) {
        control.setMaxWidth(Double.MAX_VALUE);
        control.setStyle(
                "-fx-background-color: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 4;"
        );
    }

    private void showError(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 12px; -fx-font-weight: bold;");
    }
}
