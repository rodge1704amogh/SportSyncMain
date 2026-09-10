package com.sport.view.CoachView;

import com.sport.util.ImageUtil;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.DemoState;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;

public class CoachKYCFormView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 40, 45, 40));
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

        GridPane form = PremiumUI.formGrid();   // two equal halves of the card width

        TextField name = input("Full legal name");
        TextField email = input("Login email (used to sign in after approval)");
        PasswordField password = new PasswordField();
        password.setPromptText("Create a password (min 4 characters)");
        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm password");
        styleControl(password);
        styleControl(confirmPassword);
        // Existing logged-in coaches already have an account.
        if (AppSession.isLoggedIn() && !AppSession.getEmail().trim().isEmpty()) {
            email.setText(AppSession.getEmail().trim().toLowerCase());
        }
        TextField phone = input("Mobile number");
        TextField city = input("City");
        TextField experience = input("Years of coaching experience");
        TextField sessionFee = input("Fee per 1-on-1 session in rupees, e.g. 700");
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

        // ---- ID proof upload (single image, .jpg/.jpeg/.png) ----
        final String[] idProofData = {null};
        Button chooseId = PremiumUI.ghostButton("🪪  Upload ID proof (Aadhaar / PAN) — .jpg / .jpeg / .png");
        Label idStatus = PremiumUI.small("No ID proof uploaded.");
        idStatus.setWrapText(true);
        StackPane idThumbBox = new StackPane();
        idThumbBox.setVisible(false);
        idThumbBox.setManaged(false);
        chooseId.setOnAction(ev -> pickSingleImage(Homepage.mystage, idStatus, idThumbBox, data -> idProofData[0] = data,
                "ID proof"));
        VBox idCell = new VBox(8, chooseId, idStatus, idThumbBox);

        // ---- Certificate upload (multiple images, up to 5) ----
        final int MAX_CERTS = 5;
        final java.util.ArrayList<String> certData = new java.util.ArrayList<>();
        Button chooseCerts = PremiumUI.ghostButton("🎓  Upload certifications (up to " + MAX_CERTS + ") — .jpg / .jpeg / .png");
        Label certStatus = PremiumUI.small("No certificates uploaded yet.");
        certStatus.setWrapText(true);
        FlowPane certStrip = new FlowPane(10, 10);
        certStrip.setAlignment(Pos.CENTER_LEFT);
        certStrip.setVisible(false);
        certStrip.setManaged(false);
        chooseCerts.setOnAction(ev -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose certificate images");
            chooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Images (JPG / JPEG / PNG)", "*.jpg", "*.jpeg", "*.png"),
                    new FileChooser.ExtensionFilter("All files", "*.*"));
            java.util.List<File> picked = chooser.showOpenMultipleDialog(Homepage.mystage);
            if (picked == null || picked.isEmpty()) {
                return;
            }
            StringBuilder rejected = new StringBuilder();
            for (File file : picked) {
                if (certData.size() >= MAX_CERTS) {
                    rejected.append(" • max ").append(MAX_CERTS).append(" images");
                    break;
                }
                if (!ImageUtil.hasAllowedExtension(file.getName())) {
                    rejected.append(" • ").append(file.getName()).append(" (not jpg/png)");
                    continue;
                }
                String data = ImageUtil.encode(file);
                if (data == null) {
                    rejected.append(" • ").append(file.getName()).append(" (").append(ImageUtil.getLastError()).append(")");
                    continue;
                }
                certData.add(data);
            }
            rebuildCertStrip(certStrip, certStatus, certData, MAX_CERTS, rejected.toString());
        });
        VBox certCell = new VBox(8, chooseCerts, certStatus, certStrip);

        // Text fields split equally over the two halves; wide items (bio, uploads) span both.
        PremiumUI.fillTwoColumns(form,
                PremiumUI.formField("Full Name *", name),
                PremiumUI.formField("Login Email *", email),
                PremiumUI.formField("Password *", password),
                PremiumUI.formField("Confirm Password *", confirmPassword),
                PremiumUI.formField("Phone *", phone),
                PremiumUI.formField("City *", city),
                PremiumUI.formField("Primary Sport *", sport),
                PremiumUI.formField("Coaching Level *", coachingLevel),
                PremiumUI.formField("Experience (years) *", experience),
                PremiumUI.formField("Session fee (₹) *", sessionFee),
                PremiumUI.formField("ID Proof (Aadhaar / PAN last 4) *", idProof),
                PremiumUI.formField("Certificate / Federation proof *", certificate));
        PremiumUI.addFullRow(form, PremiumUI.formField("Bio", bio));
        PremiumUI.fillTwoColumns(form,
                PremiumUI.formField("ID Proof Photo *", idCell),
                PremiumUI.formField("Certificates *", certCell));

        Label msg = new Label();
        msg.setWrapText(true);

        Button submit = PremiumUI.primaryButton("Submit Coach KYC for Admin Review");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            msg.setText("");

            String coachEmail = email.getText().trim().toLowerCase();
            String coachPassword = password.getText();

            if (name.getText().trim().isEmpty()
                    || coachEmail.isEmpty()
                    || coachPassword.isEmpty()
                    || confirmPassword.getText().isEmpty()
                    || phone.getText().trim().isEmpty()
                    || city.getText().trim().isEmpty()
                    || sport.getValue() == null
                    || coachingLevel.getValue() == null
                    || experience.getText().trim().isEmpty()
                    || sessionFee.getText().trim().isEmpty()
                    || idProof.getText().trim().isEmpty()
                    || certificate.getText().trim().isEmpty()) {
                showError(msg, "Please complete all required KYC fields, including your login email and password.");
                return;
            }

            if (idProofData[0] == null) {
                showError(msg, "Please upload your ID proof image (.jpg / .jpeg / .png).");
                return;
            }
            if (certData.isEmpty()) {
                showError(msg, "Please upload at least one certificate image (.jpg / .jpeg / .png).");
                return;
            }

            if (!coachEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                showError(msg, "Please enter a valid login email address.");
                return;
            }

            if (coachPassword.length() < 4) {
                showError(msg, "Password must be at least 4 characters.");
                return;
            }

            if (!coachPassword.equals(confirmPassword.getText())) {
                showError(msg, "Passwords do not match.");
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

            int feeValue;
            try {
                feeValue = Integer.parseInt(sessionFee.getText().replaceAll("[^0-9]", ""));
                if (feeValue < 50 || feeValue > 50000) {
                    showError(msg, "Session fee must be between ₹50 and ₹50,000.");
                    return;
                }
            } catch (NumberFormatException ex) {
                showError(msg, "Please enter your fee per session (numbers only).");
                return;
            }

            DemoState.coachSubmit(name.getText().trim());
            com.sport.controller.VerificationController.VerificationController.submitCoachKyc(
                    name.getText().trim(),
                    coachEmail,
                    coachPassword,
                    sport.getValue(),
                    city.getText().trim(),
                    phone.getText().trim(),
                    "Level: " + coachingLevel.getValue()
                            + " | Phone: " + phone.getText().trim()
                            + " | City: " + city.getText().trim()
                            + " | Experience: " + experience.getText().trim() + " yrs"
                            + " | Session fee: Rs." + feeValue
                            + " | ID proof: " + idProof.getText().trim()
                            + " | Certificate: " + certificate.getText().trim()
                            + (bio.getText() == null || bio.getText().trim().isEmpty()
                                ? "" : " | Bio: " + bio.getText().trim().replace("|", "/").replace("\n", " ")),
                    idProofData[0],
                    certData);

            msg.setText("✓ Coach KYC submitted. Status: PENDING ADMIN VERIFICATION.\n"
                    + "Once the admin approves, sign in with " + coachEmail + " and the password you set.");
            msg.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            submit.setDisable(true);
        });

        // ---- Clear: resets every field, dropdown, bio and both uploads ----
        Button clear = PremiumUI.ghostButton("Clear form");
        clear.setOnAction(ev -> {
            PremiumUI.clearInputs(form);
            idProofData[0] = null;
            idThumbBox.getChildren().clear();
            idThumbBox.setVisible(false);
            idThumbBox.setManaged(false);
            idStatus.setText("No ID proof uploaded.");
            certData.clear();
            certStrip.getChildren().clear();
            certStrip.setVisible(false);
            certStrip.setManaged(false);
            certStatus.setText("No certificates uploaded yet.");
            msg.setText("");
            submit.setDisable(false);
            name.requestFocus();
        });

        HBox actions = new HBox(12, submit, clear);
        actions.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(submit, Priority.ALWAYS);

        formCard.getChildren().addAll(
                PremiumUI.title("KYC Form", 24),
                PremiumUI.subtitle("Fields marked * are required for verification."),
                form,
                msg,
                actions
        );

        content.getChildren().addAll(back, hero, formCard);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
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
        control.setMaxWidth(Double.MAX_VALUE);
        // Same height as the text inputs: password boxes get the 10/12 padding, combos keep 4.
        String pad = (control instanceof TextInputControl) ? "10 12" : "4";
        control.setStyle(
                "-fx-background-color: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: " + pad + ";"
        );
    }

    /** Opens a single-image picker, validates jpg/png and shows a thumbnail. */
    private void pickSingleImage(javafx.stage.Stage stage, Label status, StackPane thumbBox,
                                 java.util.function.Consumer<String> onReady, String labelText) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose " + labelText + " image");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images (JPG / JPEG / PNG)", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("All files", "*.*"));
        File picked = chooser.showOpenDialog(stage);
        if (picked == null) {
            return;
        }
        if (!ImageUtil.hasAllowedExtension(picked.getName())) {
            status.setText("✗ Only .jpeg, .jpg or .png files are accepted.");
            status.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            onReady.accept(null);
            thumbBox.setVisible(false);
            thumbBox.setManaged(false);
            return;
        }
        String data = ImageUtil.encode(picked);
        if (data == null) {
            status.setText("✗ " + ImageUtil.getLastError());
            status.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            onReady.accept(null);
            thumbBox.setVisible(false);
            thumbBox.setManaged(false);
            return;
        }
        onReady.accept(data);
        status.setText("✓ " + labelText + " attached: " + picked.getName());
        status.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");

        thumbBox.getChildren().clear();
        ImageView img = ImageUtil.imageViewFromData(data, 200, 130);
        img.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 8;");
        thumbBox.getChildren().add(img);
        thumbBox.setVisible(true);
        thumbBox.setManaged(true);
    }

    /** Re-renders the certificate thumbnail strip with remove buttons. */
    private void rebuildCertStrip(FlowPane strip, Label status, java.util.ArrayList<String> certs,
                                  int max, String rejected) {
        strip.getChildren().clear();
        for (int i = 0; i < certs.size(); i++) {
            final int idx = i;
            ImageView thumb = ImageUtil.imageViewFromData(certs.get(i), 130, 90);
            thumb.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 8;");

            Button remove = new Button("✕");
            remove.setStyle(
                    "-fx-background-color: #f85149; -fx-text-fill: white; -fx-font-weight: bold;" +
                    "-fx-background-radius: 999; -fx-padding: 2 7; -fx-cursor: hand;");
            remove.setOnAction(e -> {
                certs.remove(idx);
                rebuildCertStrip(strip, status, certs, max, "");
            });

            StackPane cell = new StackPane();
            cell.setPrefSize(130, 94);
            cell.getChildren().add(thumb);
            StackPane.setAlignment(remove, Pos.TOP_RIGHT);
            StackPane.setMargin(remove, new Insets(4));
            cell.getChildren().add(remove);
            strip.getChildren().add(cell);
        }

        boolean has = !certs.isEmpty();
        strip.setVisible(has);
        strip.setManaged(has);
        if (rejected != null && !rejected.isEmpty()) {
            status.setText("✓ Added " + certs.size() + " certificate(s). Skipped:" + rejected);
            status.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
        } else if (has) {
            status.setText("✓ " + certs.size() + " / " + max + " certificate(s) attached. Admin reviews these.");
            status.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
        } else {
            status.setText("No certificates uploaded yet.");
            status.setStyle("");
        }
    }

    private void showError(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 12px; -fx-font-weight: bold;");
    }
}
