package com.sport.view.CoachView;

import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.DemoState;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CoachKYCFormView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton("← Back");
        back.setOnAction(e -> goBack());

        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        hero.getChildren().addAll(
                PremiumUI.badge("COACH VERIFICATION", PremiumUI.BLUE),
                PremiumUI.title("Coach KYC & Professional Profile", 32),
                PremiumUI.subtitle("Submit accurate coaching details. Admin approval unlocks the complete coach console.")
        );

        VBox formCard = PremiumUI.card();
        formCard.setPadding(new Insets(26));

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(16);

        TextField name = input("Full legal name");
        TextField phone = input("Mobile number");
        TextField city = input("City");
        TextField experience = input("Years of coaching experience");
        TextField idProof = input("Aadhaar / PAN last 4 digits");
        TextField certificate = input("Certificate / federation proof");

        ComboBox<String> sport = new ComboBox<>();
        sport.getItems().addAll("Football", "Cricket", "Badminton", "Tennis", "Swimming", "Fitness", "Basketball");
        sport.setPromptText("Select primary sport");
        styleControl(sport);

        ComboBox<String> coachingLevel = new ComboBox<>();
        coachingLevel.getItems().addAll("Beginner", "Intermediate", "Advanced", "Competitive", "All Levels");
        coachingLevel.setPromptText("Select coaching level");
        styleControl(coachingLevel);

        TextArea bio = new TextArea();
        bio.setPromptText("Brief coaching bio and specialization...");
        bio.setWrapText(true);
        bio.setPrefRowCount(3);
        bio.setStyle(
                "-fx-control-inner-background: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-prompt-text-fill: #6e7681;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        form.add(label("Full Name"), 0, 0);
        form.add(name, 1, 0);

        form.add(label("Phone"), 0, 1);
        form.add(phone, 1, 1);

        form.add(label("City"), 0, 2);
        form.add(city, 1, 2);

        form.add(label("Primary Sport"), 0, 3);
        form.add(sport, 1, 3);

        form.add(label("Coaching Level"), 0, 4);
        form.add(coachingLevel, 1, 4);

        form.add(label("Experience"), 0, 5);
        form.add(experience, 1, 5);

        form.add(label("ID Proof"), 0, 6);
        form.add(idProof, 1, 6);

        form.add(label("Certificate"), 0, 7);
        form.add(certificate, 1, 7);

        form.add(label("Bio"), 0, 8);
        form.add(bio, 1, 8);

        Label msg = new Label();
        msg.setWrapText(true);

        Button submit = PremiumUI.primaryButton("Submit Coach KYC for Admin Review");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            msg.setText("");

            if (name.getText().trim().isEmpty()
                    || phone.getText().trim().isEmpty()
                    || city.getText().trim().isEmpty()
                    || sport.getValue() == null
                    || coachingLevel.getValue() == null
                    || experience.getText().trim().isEmpty()
                    || idProof.getText().trim().isEmpty()
                    || certificate.getText().trim().isEmpty()) {
                showError(msg, "Please complete all required KYC fields.");
                return;
            }

            String digitsOnly = phone.getText().replaceAll("[^0-9]", "");
            if (digitsOnly.length() < 10) {
                showError(msg, "Please enter a valid 10-digit mobile number.");
                return;
            }

            try {
                int exp = Integer.parseInt(experience.getText().trim());
                if (exp < 0 || exp > 60) {
                    showError(msg, "Experience must be between 0 and 60 years.");
                    return;
                }
            } catch (NumberFormatException ex) {
                showError(msg, "Experience must be a valid number.");
                return;
            }

            DemoState.coachSubmit(name.getText().trim());
            com.sport.controller.VerificationController.VerificationController.submit(
                    "COACH",
                    name.getText().trim(),
                    com.sport.view.Shared.AppSession.isLoggedIn() && !com.sport.view.Shared.AppSession.getEmail().trim().isEmpty()
                            ? com.sport.view.Shared.AppSession.getEmail().trim().toLowerCase()
                            : "coach." + digitsOnly + "@kyc.sportsync",
                    "Phone: " + phone.getText().trim()
                            + " | City: " + city.getText().trim()
                            + " | Experience: " + experience.getText().trim() + " yrs"
                            + " | ID proof: " + idProof.getText().trim()
                            + " | Certificate: " + certificate.getText().trim());

            msg.setText("✓ Coach KYC submitted successfully. Status: PENDING ADMIN VERIFICATION");
            msg.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            submit.setDisable(true);
        });

        formCard.getChildren().addAll(
                PremiumUI.title("KYC Form", 24),
                PremiumUI.subtitle("All fields are required for verification."),
                form,
                msg,
                submit
        );

        content.getChildren().addAll(back, hero, formCard);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private void goBack() {
        if ("COACH".equalsIgnoreCase(AppSession.getRole())) {
            new CoachDashboardView().run();
        } else {
            new CoachLoginView().run();
        }
    }

    private Label label(String text) {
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

    private void styleControl(Control control) {
        control.setPrefWidth(320);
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
