package com.sport.view.CoachView;

import com.sport.controller.VerificationController.VerificationController;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.model.VerificationModel.VerificationStatus;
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
            Button open = PremiumUI.primaryButton("Open KYC Verification form");
            open.setOnAction(e -> new CoachKYCFormView().run());
            content.getChildren().add(open);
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
        return request != null && request.hasPendingChanges();
    }

    private VBox statusBanner() {
        VerificationStatus st = request.statusEnum();
        String status = st.name();
        String color;
        String text;
        switch (st) {
            case APPROVED:
                color = PremiumUI.GREEN;
                text = "Your KYC form is approved and live.";
                break;
            case PENDING_CHANGES:
                color = PremiumUI.BLUE;
                text = "Your latest changes are awaiting admin approval. They are not live yet.";
                break;
            case REJECTED:
                color = PremiumUI.RED;
                text = "Your KYC form was rejected. Contact support for next steps.";
                break;
            case PENDING:
            default:
                color = PremiumUI.GOLD;
                text = "Your KYC form is under admin review. You'll be able to sign in and use the console once approved.";
                break;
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
        addRow(card, "Session fee", VerificationController.summaryField(summary, "Session fee"));
        addRow(card, "Bio", VerificationController.summaryField(summary, "Bio"));
        addRow(card, "ID proof", VerificationController.summaryField(summary, "ID proof"));
        addRow(card, "Certificate", VerificationController.summaryField(summary, "Certificate"));
        addRow(card, "Submitted", request.getSubmittedAt());
        return card;
    }

    private VBox pendingCard() {
        VBox card = PremiumUI.card();
        card.setStyle("-fx-background-color: " + PremiumUI.SURFACE + "; -fx-border-color: " + PremiumUI.BLUE + "; -fx-background-radius: 16px; -fx-border-radius: 16px;");
        card.getChildren().add(PremiumUI.title("Proposed changes (awaiting admin approval)", 18));

        // The model decides which fields are editable; this view just renders them.
        for (VerificationModel.FieldChange change : request.changedFields()) {
            addRow(card, change.getLabel() + " \u2192", change.getProposed());
        }
        if (!request.draftImages().isEmpty()) {
            addRow(card, "Certificates \u2192", request.draftImages().size() + " replacement image(s)");
        }
        return card;
    }

    private VBox editCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Edit your form", 20));
        card.getChildren().add(PremiumUI.subtitle(
                "Only approved (live) or already-pending profiles can be edited. Changes publish only after admin approval."));

        String summary = request.getSummary() == null ? "" : request.getSummary().trim();

        GridPane form = PremiumUI.formGrid();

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
        TextField sessionFee = input("Fee per 1-on-1 session (₹)");
        sessionFee.setText(VerificationController.summaryField(summary, "Session fee").replaceAll("[^0-9]", ""));
        TextField bioField = input("Short bio shown to players");
        bioField.setText(VerificationController.summaryField(summary, "Bio"));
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

        PremiumUI.fillTwoColumns(form,
                PremiumUI.formField("Primary Sport *", sport),
                PremiumUI.formField("City *", city),
                PremiumUI.formField("Phone *", phone),
                PremiumUI.formField("Coaching Level", level),
                PremiumUI.formField("Experience (years)", experience),
                PremiumUI.formField("Session fee (₹)", sessionFee));
        PremiumUI.addFullRow(form, PremiumUI.formField("Bio (shown to players)", bioField));
        PremiumUI.addFullRow(form, PremiumUI.formField("Certificates", certCell));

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
                    + (sessionFee.getText().replaceAll("[^0-9]", "").isEmpty() ? ""
                        : " | Session fee: Rs." + sessionFee.getText().replaceAll("[^0-9]", ""))
                    + " | ID proof: " + VerificationController.summaryField(summary, "ID proof")
                    + " | Certificate: " + VerificationController.summaryField(summary, "Certificate")
                    + (bioField.getText().trim().isEmpty() ? "" : " | Bio: " + bioField.getText().trim().replace("|", "/"));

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

        HBox.setHgrow(submit, Priority.ALWAYS);
        Button reset = PremiumUI.ghostButton("Reset to published values");
        reset.setOnAction(e -> {
            replacementCerts.clear();
            build(); // re-reads the live request, discarding unsaved typing
        });
        HBox actions = new HBox(12, submit, reset);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(form, statusLine, actions);

        boolean editable = request.isEditable();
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

    private void showError(String message) {
        statusLine.setText("✗ " + message);
        statusLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px; -fx-font-weight: bold;");
    }

    private boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
