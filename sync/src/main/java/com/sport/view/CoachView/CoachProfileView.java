package com.sport.view.CoachView;

import com.sport.controller.VerificationController.VerificationController;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.util.ImageUtil;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * "My KYC Form" - lets a logged-in coach review the form they submitted and
 * propose edits. Edits are stored as a draft ("PENDING_CHANGES") and only
 * published to the live profile once an admin approves them.
 */
public class CoachProfileView extends BorderPane {

    private VerificationModel request;
    private Label statusLine;
    private final ArrayList<String> replacementCerts = new ArrayList<>();

    public CoachProfileView() {
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");
        request = VerificationController.findRequest("COACH", AppSession.getEmail());
        build();
    }

    private void build() {
        VBox content = new VBox(18);

        content.getChildren().add(PremiumUI.badge("MY KYC FORM", PremiumUI.PURPLE));
        content.getChildren().add(PremiumUI.title("Coach KYC & Professional Profile", 28));
        content.getChildren().add(PremiumUI.subtitle(
                "Review the form you submitted. Any change you save below goes to the admin for approval before it is published to your live profile."));

        if (request == null) {
            content.getChildren().add(PremiumUI.subtitle(
                    "No KYC form on record for " + AppSession.getEmail() + ". Submit one from the KYC Verification page."));
            setCenter(PremiumUI.scroll(content));
            return;
        }

        content.getChildren().add(statusBanner());
        content.getChildren().add(publishedCard());
        if (isPendingChanges()) {
            content.getChildren().add(pendingCard());
        }
        content.getChildren().add(editCard());

        setCenter(PremiumUI.scroll(content));
    }

    private boolean isPendingChanges() {
        return request != null && "PENDING_CHANGES".equalsIgnoreCase(request.getStatus());
    }

    private VBox statusBanner() {
        String status = request.getStatus() == null ? "PENDING" : request.getStatus().toUpperCase();
        String color = PremiumUI.GOLD;
        String text = "Your KYC form is under admin review. You'll be able to sign in and use the console once approved.";
        if ("APPROVED".equals(status)) {
            color = PremiumUI.GREEN;
            text = "Your KYC form is approved and live.";
        } else if ("PENDING_CHANGES".equals(status)) {
            color = "#58a6ff";
            text = "Your latest changes are awaiting admin approval. They are not live yet.";
        } else if ("REJECTED".equals(status)) {
            color = PremiumUI.RED;
            text = "Your KYC form was rejected. Contact support for next steps.";
        }
        Label line = PremiumUI.title(text, 14);
        line.setWrapText(true);
        line.setStyle("-fx-text-fill: " + color + ";");

        VBox banner = PremiumUI.glassCard();
        banner.setPadding(new Insets(14));
        banner.getChildren().addAll(
                PremiumUI.badge("STATUS: " + status, color),
                line);
        return banner;
    }

    private VBox publishedCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Published profile", 20));

        String summary = request.getSummary() == null ? "" : request.getSummary().trim();
        addRow(card, "Full name", request.getName());
        addRow(card, "Email (doc ID)", request.getEmail());
        addRow(card, "Primary sport", request.getSport());
        addRow(card, "City", request.getCity());
        addRow(card, "Phone", request.getPhone());
        addRow(card, "Coaching level", VerificationController.summaryField(summary, "Level"));
        addRow(card, "Experience", VerificationController.summaryField(summary, "Experience"));
        addRow(card, "ID proof", VerificationController.summaryField(summary, "ID proof"));
        addRow(card, "Certificate", VerificationController.summaryField(summary, "Certificate"));
        addRow(card, "Submitted", request.getSubmittedAt());
        return card;
    }

    private VBox pendingCard() {
        VBox card = PremiumUI.card();
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #58a6ff; -fx-background-radius: 16px; -fx-border-radius: 16px;");
        card.getChildren().add(PremiumUI.title("Proposed changes (awaiting admin approval)", 18));

        if (notBlank(request.getDraftSport())) {
            addRow(card, "Sport →", request.getDraftSport());
        }
        if (notBlank(request.getDraftCity())) {
            addRow(card, "City →", request.getDraftCity());
        }
        if (notBlank(request.getDraftPhone())) {
            addRow(card, "Phone →", request.getDraftPhone());
        }
        if (notBlank(request.getDraftSummary())) {
            addRow(card, "Details →", request.getDraftSummary());
        }
        if (request.getDraftCertificates() != null && !request.getDraftCertificates().isEmpty()) {
            addRow(card, "Certificates →", request.getDraftCertificates().size() + " replacement image(s)");
        }
        return card;
    }

    private VBox editCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Edit your form", 20));
        card.getChildren().add(PremiumUI.subtitle(
                "Only approved (live) or already-pending profiles can be edited. Changes publish only after admin approval."));

        String summary = request.getSummary() == null ? "" : request.getSummary().trim();

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(14);
        javafx.scene.layout.ColumnConstraints labelCol = new javafx.scene.layout.ColumnConstraints();
        labelCol.setMinWidth(160);
        javafx.scene.layout.ColumnConstraints fieldCol = new javafx.scene.layout.ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        ComboBox<String> sport = combo("Football", "Cricket", "Badminton", "Tennis", "Swimming", "Fitness", "Basketball");
        if (notBlank(request.getSport())) {
            sport.setValue(request.getSport().trim());
        }
        TextField city = input("City");
        city.setText(request.getCity() == null ? "" : request.getCity());
        TextField phone = input("Mobile number");
        phone.setText(request.getPhone() == null ? "" : request.getPhone());
        TextField experience = input("Years of coaching experience");
        experience.setText(VerificationController.summaryField(summary, "Experience").replaceAll("[^0-9]", ""));
        ComboBox<String> level = combo("Beginner", "Intermediate", "Advanced", "Competitive", "All Levels");
        String lvl = VerificationController.summaryField(summary, "Level");
        if (notBlank(lvl)) {
            level.setValue(lvl);
        }

        // Replacement certificates (optional)
        Button chooseCerts = PremiumUI.ghostButton("🎓  Upload replacement certificates (optional) — .jpg / .jpeg / .png");
        Label certStatus = PremiumUI.small("Keep existing certificates, or attach new ones to replace them.");
        certStatus.setWrapText(true);
        chooseCerts.setOnAction(ev -> pickCertificates(certStatus));
        VBox certCell = new VBox(8, chooseCerts, certStatus);

        form.add(label("Primary Sport *"), 0, 0);
        form.add(sport, 1, 0);
        form.add(label("City *"), 0, 1);
        form.add(city, 1, 1);
        form.add(label("Phone *"), 0, 2);
        form.add(phone, 1, 2);
        form.add(label("Coaching Level"), 0, 3);
        form.add(level, 1, 3);
        form.add(label("Experience (years)"), 0, 4);
        form.add(experience, 1, 4);
        form.add(label("Certificates"), 0, 5);
        form.add(certCell, 1, 5);

        stretchFields(form);

        statusLine = PremiumUI.small("");
        statusLine.setWrapText(true);

        Button submit = PremiumUI.primaryButton("Submit changes for admin approval");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(e -> {
            statusLine.setText("");
            String phoneDigits = phone.getText().replaceAll("[^0-9]", "");
            if (sport.getValue() == null || city.getText().trim().isEmpty() || phoneDigits.length() < 10) {
                showError("Please choose a sport, city and a valid 10-digit mobile number.");
                return;
            }
            String exp = experience.getText().trim();
            if (!exp.isEmpty()) {
                try {
                    int years = Integer.parseInt(exp);
                    if (years < 0 || years > 60) {
                        showError("Experience must be between 0 and 60 years.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    showError("Experience must be a valid number.");
                    return;
                }
            }

            String newSummary = "Level: " + (level.getValue() == null ? lvl : level.getValue())
                    + " | Phone: " + phone.getText().trim()
                    + " | City: " + city.getText().trim()
                    + " | Experience: " + (exp.isEmpty() ? "0" : exp) + " yrs"
                    + " | ID proof: " + VerificationController.summaryField(summary, "ID proof")
                    + " | Certificate: " + VerificationController.summaryField(summary, "Certificate");

            boolean ok = VerificationController.submitCoachEdits(
                    AppSession.getEmail(),
                    sport.getValue(),
                    city.getText().trim(),
                    phone.getText().trim(),
                    newSummary,
                    replacementCerts.isEmpty() ? null : replacementCerts);

            if (ok) {
                statusLine.setText("✓ Changes submitted for admin approval. They will go live once approved.");
                statusLine.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");
                request = VerificationController.findRequest("COACH", AppSession.getEmail());
                replacementCerts.clear();
                build();
            } else {
                showError("Could not submit changes - no KYC form on record for this account.");
            }
        });

        card.getChildren().addAll(form, statusLine, submit);

        boolean editable = "APPROVED".equalsIgnoreCase(request.getStatus())
                || "PENDING_CHANGES".equalsIgnoreCase(request.getStatus());
        if (!editable) {
            submit.setDisable(true);
            card.getChildren().add(PremiumUI.small(
                    "Editing is enabled after your form is approved."));
        }
        return card;
    }

    private void pickCertificates(Label status) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose replacement certificate images");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images (JPG / JPEG / PNG)", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("All files", "*.*"));
        List<File> picked = chooser.showOpenMultipleDialog(Homepage.mystage);
        if (picked == null || picked.isEmpty()) {
            return;
        }
        replacementCerts.clear();
        for (File file : picked) {
            if (replacementCerts.size() >= 5) {
                break;
            }
            if (!ImageUtil.hasAllowedExtension(file.getName())) {
                continue;
            }
            String data = ImageUtil.encode(file);
            if (data != null) {
                replacementCerts.add(data);
            }
        }
        status.setText(replacementCerts.isEmpty()
                ? "No valid images selected."
                : "✓ " + replacementCerts.size() + " replacement certificate(s) ready to submit.");
        status.setStyle("-fx-text-fill: " + (replacementCerts.isEmpty() ? "#f85149" : "#3fb950") + ";");
    }

    private void addRow(VBox card, String caption, String value) {
        HBox row = new HBox(10);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-padding: 8 12 8 12;");
        Label cap = PremiumUI.small(caption.toUpperCase());
        cap.setMinWidth(160);
        Label val = new Label(value == null || value.trim().isEmpty() ? "-" : value);
        val.setWrapText(true);
        val.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
        row.getChildren().addAll(cap, val);
        card.getChildren().add(row);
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
                "-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681;"
                        + " -fx-border-color: #30363d; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 10 12;");
        return field;
    }

    private ComboBox<String> combo(String... items) {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().addAll(items);
        box.setPromptText("Select");
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /** Makes every field in the input column stretch to the full available width. */
    private void stretchFields(GridPane form) {
        for (javafx.scene.Node n : form.getChildren()) {
            Integer col = GridPane.getColumnIndex(n);
            if (col != null && col == 1 && n instanceof Region) {
                GridPane.setHgrow(n, Priority.ALWAYS);
                ((Region) n).setMaxWidth(Double.MAX_VALUE);
            }
        }
    }

    private void showError(String message) {
        statusLine.setText("✗ " + message);
        statusLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px; -fx-font-weight: bold;");
    }

    private boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
