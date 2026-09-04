package com.sport.view.BusinessView;

import com.sport.controller.VerificationController.VerificationController;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.util.ImageUtil;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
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
 * "My Onboarding" - lets a logged-in partner review their submitted venue
 * onboarding form and propose edits. Edits are stored as a draft
 * ("PENDING_CHANGES") and only published to the live listing once an admin
 * approves them.
 */
public class PartnerProfileView extends BorderPane {

    private VerificationModel request;
    private Label statusLine;
    private final ArrayList<String> replacementPhotos = new ArrayList<>();

    public PartnerProfileView() {
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");
        request = VerificationController.findRequest("PARTNER", AppSession.getEmail());
        build();
    }

    private void build() {
        VBox content = new VBox(18);

        content.getChildren().add(PremiumUI.badge("MY ONBOARDING", PremiumUI.PURPLE));
        content.getChildren().add(PremiumUI.title("Your Venue Onboarding Form", 28));
        content.getChildren().add(PremiumUI.subtitle(
                "Review the venue details you submitted. Any change you save below goes to the admin for approval before it is published to your live listing."));

        if (request == null) {
            content.getChildren().add(PremiumUI.subtitle(
                    "No onboarding form on record for " + AppSession.getEmail() + ". Submit one from the Venue Onboarding page."));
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
        String text = "Your venue is under admin review. You'll be able to sign in once it is approved.";
        if ("APPROVED".equals(status)) {
            color = PremiumUI.GREEN;
            text = "Your venue is approved and live.";
        } else if ("PENDING_CHANGES".equals(status)) {
            color = "#58a6ff";
            text = "Your latest changes are awaiting admin approval. They are not live yet.";
        } else if ("REJECTED".equals(status)) {
            color = PremiumUI.RED;
            text = "Your venue onboarding was rejected. Contact support for next steps.";
        }
        Label line = PremiumUI.title(text, 14);
        line.setWrapText(true);
        line.setStyle("-fx-text-fill: " + color + ";");

        VBox banner = PremiumUI.glassCard();
        banner.setPadding(new Insets(14));
        banner.getChildren().addAll(PremiumUI.badge("STATUS: " + status, color), line);
        return banner;
    }

    private VBox publishedCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Published venue details", 20));

        String summary = request.getSummary() == null ? "" : request.getSummary().trim();
        addRow(card, "Venue name", request.getOrgName());
        addRow(card, "Owner / business", request.getName());
        addRow(card, "Email (doc ID)", request.getEmail());
        addRow(card, "Primary sport", request.getSport());
        addRow(card, "City", request.getCity());
        addRow(card, "Phone", request.getPhone());
        addRow(card, "Venue type", VerificationController.summaryField(summary, "Type"));
        addRow(card, "Ownership", VerificationController.summaryField(summary, "Ownership"));
        addRow(card, "Base price", VerificationController.summaryField(summary, "Base price"));
        addRow(card, "Address", VerificationController.summaryField(summary, "Address"));
        addRow(card, "Google Maps", request.getLocationUrl());
        addRow(card, "Submitted", request.getSubmittedAt());

        List<String> photos = new ArrayList<>();
        if (request.getPhotos() != null) {
            photos.addAll(request.getPhotos());
        } else if (request.getImageData() != null && request.getImageData().startsWith("data:image")) {
            photos.add(request.getImageData());
        }
        if (!photos.isEmpty()) {
            FlowPane strip = new FlowPane(10, 10);
            for (String data : photos) {
                ImageView thumb = ImageUtil.imageViewFromData(data, 140, 95);
                thumb.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 8;");
                strip.getChildren().add(thumb);
            }
            card.getChildren().add(strip);
        }
        return card;
    }

    private VBox pendingCard() {
        VBox card = PremiumUI.card();
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #58a6ff; -fx-background-radius: 16px; -fx-border-radius: 16px;");
        card.getChildren().add(PremiumUI.title("Proposed changes (awaiting admin approval)", 18));

        if (notBlank(request.getDraftOrgName())) {
            addRow(card, "Venue name →", request.getDraftOrgName());
        }
        if (notBlank(request.getDraftSport())) {
            addRow(card, "Sport →", request.getDraftSport());
        }
        if (notBlank(request.getDraftCity())) {
            addRow(card, "City →", request.getDraftCity());
        }
        if (notBlank(request.getDraftPhone())) {
            addRow(card, "Phone →", request.getDraftPhone());
        }
        if (notBlank(request.getDraftLocationUrl())) {
            addRow(card, "Google Maps →", request.getDraftLocationUrl());
        }
        if (notBlank(request.getDraftSummary())) {
            addRow(card, "Details →", request.getDraftSummary());
        }
        if (request.getDraftPhotos() != null && !request.getDraftPhotos().isEmpty()) {
            addRow(card, "Photos →", request.getDraftPhotos().size() + " replacement image(s)");
        }
        return card;
    }

    private VBox editCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Edit your form", 20));
        card.getChildren().add(PremiumUI.subtitle(
                "Only approved (live) or already-pending venues can be edited. Changes publish only after admin approval."));

        String summary = request.getSummary() == null ? "" : request.getSummary().trim();

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(14);
        javafx.scene.layout.ColumnConstraints labelCol = new javafx.scene.layout.ColumnConstraints();
        labelCol.setMinWidth(160);
        javafx.scene.layout.ColumnConstraints fieldCol = new javafx.scene.layout.ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        TextField venue = input("Venue name");
        venue.setText(request.getOrgName() == null ? "" : request.getOrgName());
        ComboBox<String> sport = combo("Football", "Cricket", "Badminton", "Tennis", "Swimming", "Pickleball", "Gaming", "Multi-Sport");
        if (notBlank(request.getSport())) {
            sport.setValue(request.getSport().trim());
        }
        TextField city = input("City");
        city.setText(request.getCity() == null ? "" : request.getCity());
        TextField phone = input("Contact number");
        phone.setText(request.getPhone() == null ? "" : request.getPhone());
        TextField address = input("Full address");
        address.setText(VerificationController.summaryField(summary, "Address"));
        TextField price = input("Hourly base price");
        price.setText(VerificationController.summaryField(summary, "Base price").replaceAll("[^0-9]", ""));
        ComboBox<String> type = combo("Outdoor Turf", "Indoor Court", "Cricket Nets", "Swimming Pool", "Gaming Lounge", "Multi-Sport Arena");
        String typeVal = VerificationController.summaryField(summary, "Type");
        if (notBlank(typeVal)) {
            type.setValue(typeVal);
        }
        ComboBox<String> ownership = combo("Owned", "Leased", "Managed Property");
        String ownVal = VerificationController.summaryField(summary, "Ownership");
        if (notBlank(ownVal)) {
            ownership.setValue(ownVal);
        }
        TextField maps = input("Google Maps location link (https://maps.google.com/...)");
        maps.setText(request.getLocationUrl() == null ? "" : request.getLocationUrl());

        // Replacement photos (optional)
        Button choosePhotos = PremiumUI.ghostButton("📷  Upload replacement photos (optional) — .jpg / .jpeg / .png");
        Label photoStatus = PremiumUI.small("Keep existing photos, or attach new ones to replace them.");
        photoStatus.setWrapText(true);
        choosePhotos.setOnAction(ev -> pickPhotos(photoStatus));
        VBox photoCell = new VBox(8, choosePhotos, photoStatus);

        form.add(label("Venue Name *"), 0, 0);
        form.add(venue, 1, 0);
        form.add(label("Primary Sport *"), 0, 1);
        form.add(sport, 1, 1);
        form.add(label("City *"), 0, 2);
        form.add(city, 1, 2);
        form.add(label("Phone *"), 0, 3);
        form.add(phone, 1, 3);
        form.add(label("Address"), 0, 4);
        form.add(address, 1, 4);
        form.add(label("Hourly Price *"), 0, 5);
        form.add(price, 1, 5);
        form.add(label("Venue Type"), 0, 6);
        form.add(type, 1, 6);
        form.add(label("Ownership"), 0, 7);
        form.add(ownership, 1, 7);
        form.add(label("Google Maps *"), 0, 8);
        form.add(maps, 1, 8);
        form.add(label("Photos"), 0, 9);
        form.add(photoCell, 1, 9);

        stretchFields(form);

        statusLine = PremiumUI.small("");
        statusLine.setWrapText(true);

        Button submit = PremiumUI.primaryButton("Submit changes for admin approval");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(e -> {
            statusLine.setText("");
            String mapsLink = maps.getText() == null ? "" : maps.getText().trim();
            String phoneDigits = phone.getText().replaceAll("[^0-9]", "");
            if (venue.getText().trim().isEmpty() || sport.getValue() == null
                    || city.getText().trim().isEmpty() || phoneDigits.length() < 10
                    || price.getText().trim().isEmpty() || mapsLink.isEmpty()) {
                showError("Please complete venue name, sport, city, a valid 10-digit phone, hourly price and the Google Maps link.");
                return;
            }
            if (!mapsLink.toLowerCase().contains("google.") && !mapsLink.toLowerCase().contains("maps.")) {
                showError("Please paste a valid Google Maps link.");
                return;
            }
            int hourlyPrice;
            try {
                hourlyPrice = Integer.parseInt(price.getText().trim());
                if (hourlyPrice <= 0) {
                    showError("Hourly price must be greater than zero.");
                    return;
                }
            } catch (NumberFormatException ex) {
                showError("Hourly price must be a valid number.");
                return;
            }
            if (!mapsLink.startsWith("http://") && !mapsLink.startsWith("https://")) {
                mapsLink = "https://" + mapsLink;
            }

            String newSummary = "Venue: " + venue.getText().trim()
                    + " | Type: " + (type.getValue() == null ? typeVal : type.getValue())
                    + " | Ownership: " + (ownership.getValue() == null ? ownVal : ownership.getValue())
                    + " | Base price: Rs." + hourlyPrice + "/hr"
                    + " | Address: " + address.getText().trim();

            boolean ok = VerificationController.submitPartnerEdits(
                    AppSession.getEmail(),
                    venue.getText().trim(),
                    sport.getValue(),
                    city.getText().trim(),
                    phone.getText().trim(),
                    mapsLink,
                    newSummary,
                    replacementPhotos.isEmpty() ? null : replacementPhotos);

            if (ok) {
                statusLine.setText("✓ Changes submitted for admin approval. They will go live once approved.");
                statusLine.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");
                request = VerificationController.findRequest("PARTNER", AppSession.getEmail());
                replacementPhotos.clear();
                build();
            } else {
                showError("Could not submit changes - no onboarding form on record for this account.");
            }
        });

        card.getChildren().addAll(form, statusLine, submit);

        boolean editable = "APPROVED".equalsIgnoreCase(request.getStatus())
                || "PENDING_CHANGES".equalsIgnoreCase(request.getStatus());
        if (!editable) {
            submit.setDisable(true);
            card.getChildren().add(PremiumUI.small("Editing is enabled after your venue is approved."));
        }
        return card;
    }

    private void pickPhotos(Label status) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose replacement venue photos");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images (JPG / JPEG / PNG)", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("All files", "*.*"));
        List<File> picked = chooser.showOpenMultipleDialog(Homepage.mystage);
        if (picked == null || picked.isEmpty()) {
            return;
        }
        replacementPhotos.clear();
        for (File file : picked) {
            if (replacementPhotos.size() >= 5) {
                break;
            }
            if (!ImageUtil.hasAllowedExtension(file.getName())) {
                continue;
            }
            String data = ImageUtil.encode(file);
            if (data != null) {
                replacementPhotos.add(data);
            }
        }
        status.setText(replacementPhotos.isEmpty()
                ? "No valid images selected."
                : "✓ " + replacementPhotos.size() + " replacement photo(s) ready to submit.");
        status.setStyle("-fx-text-fill: " + (replacementPhotos.isEmpty() ? "#f85149" : "#3fb950") + ";");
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
