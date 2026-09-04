package com.sport.view.BusinessView;

import com.sport.util.ImageUtil;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.DemoState;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;

public class PartnerOnboardingView implements Runnable {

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
                PremiumUI.badge("PARTNER ONBOARDING", PremiumUI.PURPLE),
                PremiumUI.title("List your sports venue on SportSync", 32),
                PremiumUI.subtitle("Submit accurate business, venue, sport and pricing details. Admin approval is required before the venue goes live.")
        );

        VBox formCard = PremiumUI.card();
        formCard.setPadding(new Insets(26));

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(16);

        // Use the full screen width: label column stays compact, the input
        // column grows to fill the remaining space (no empty right half).
        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(160);
        labelCol.setHgrow(Priority.NEVER);
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setMinWidth(260);
        fieldCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        TextField owner = input("Owner / business name");
        TextField venue = input("Venue name");
        TextField email = input("Login email (used to sign in after approval)");
        PasswordField password = new PasswordField();
        password.setPromptText("Create a password (min 4 characters)");
        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm password");
        styleControl(password);
        styleControl(confirmPassword);
        if (com.sport.view.Shared.AppSession.isLoggedIn()
                && !com.sport.view.Shared.AppSession.getEmail().trim().isEmpty()) {
            email.setText(com.sport.view.Shared.AppSession.getEmail().trim().toLowerCase());
        }
        TextField address = input("Full address");
        TextField city = input("City");
        TextField phone = input("Contact number");
        TextField price = input("Hourly base price");

        ComboBox<String> sport = new ComboBox<>();
        sport.getItems().addAll("Football", "Cricket", "Badminton", "Tennis", "Swimming", "Pickleball", "Gaming", "Multi-Sport");
        sport.setPromptText("Select primary sport");
        styleControl(sport);

        ComboBox<String> venueType = new ComboBox<>();
        venueType.getItems().addAll("Outdoor Turf", "Indoor Court", "Cricket Nets", "Swimming Pool", "Gaming Lounge", "Multi-Sport Arena");
        venueType.setPromptText("Select venue type");
        styleControl(venueType);

        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("Owned", "Leased", "Managed Property");
        status.setPromptText("Ownership status");
        styleControl(status);

        TextArea amenities = new TextArea();
        amenities.setPromptText("Example: floodlights, parking, drinking water, changing rooms, equipment rental...");
        amenities.setWrapText(true);
        amenities.setPrefRowCount(3);
        amenities.setStyle(
                "-fx-control-inner-background: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-prompt-text-fill: #6e7681;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        TextField mapsUrl = input("Paste your Google Maps location link (https://maps.google.com/...)");

        // ---- Multiple venue photos (only .jpg / .jpeg / .png accepted) ----
        final int MAX_PHOTOS = 5;
        final java.util.ArrayList<String> uploadedPhotos = new java.util.ArrayList<>();

        Button chooseImage = PremiumUI.ghostButton("📷  Add venue photos (.jpg / .jpeg / .png) — up to " + MAX_PHOTOS);
        Label imageName = PremiumUI.small("No photos selected yet. Players will see these after approval.");
        imageName.setWrapText(true);

        FlowPane thumbStrip = new FlowPane(10, 10);
        thumbStrip.setAlignment(Pos.CENTER_LEFT);
        thumbStrip.setVisible(false);
        thumbStrip.setManaged(false);

        javafx.scene.control.Label[] imageNameRef = {imageName};
        javafx.scene.layout.FlowPane[] thumbRef = {thumbStrip};

        chooseImage.setOnAction(ev -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose venue photos");
            chooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Images (JPG / JPEG / PNG)", "*.jpg", "*.jpeg", "*.png"),
                    new FileChooser.ExtensionFilter("All files", "*.*"));
            java.util.List<File> picked = chooser.showOpenMultipleDialog(Homepage.mystage);
            if (picked == null || picked.isEmpty()) {
                return;
            }

            StringBuilder rejected = new StringBuilder();
            for (File file : picked) {
                if (uploadedPhotos.size() >= MAX_PHOTOS) {
                    rejected.append(" • max ").append(MAX_PHOTOS).append(" photos");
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
                uploadedPhotos.add(data);
            }

            refreshThumbs(thumbRef[0], imageNameRef[0], uploadedPhotos, MAX_PHOTOS, rejected.toString());
        });

        VBox imageCell = new VBox(8, chooseImage, imageName, thumbStrip);

        form.add(label("Owner / Business"), 0, 0);
        form.add(owner, 1, 0);

        form.add(label("Venue Name"), 0, 1);
        form.add(venue, 1, 1);

        form.add(label("Login Email *"), 0, 2);
        form.add(email, 1, 2);

        form.add(label("Password *"), 0, 3);
        form.add(password, 1, 3);

        form.add(label("Confirm Password *"), 0, 4);
        form.add(confirmPassword, 1, 4);

        form.add(label("Venue Type"), 0, 5);
        form.add(venueType, 1, 5);

        form.add(label("Primary Sport"), 0, 6);
        form.add(sport, 1, 6);

        form.add(label("Address"), 0, 7);
        form.add(address, 1, 7);

        form.add(label("City"), 0, 8);
        form.add(city, 1, 8);

        form.add(label("Phone"), 0, 9);
        form.add(phone, 1, 9);

        form.add(label("Ownership"), 0, 10);
        form.add(status, 1, 10);

        form.add(label("Hourly Price"), 0, 11);
        form.add(price, 1, 11);

        form.add(label("Amenities"), 0, 12);
        form.add(amenities, 1, 12);

        form.add(label("Google Maps Link"), 0, 13);
        form.add(mapsUrl, 1, 13);

        form.add(label("Venue Photo"), 0, 14);
        form.add(imageCell, 1, 14);

        // Stretch every input in column 1 so the form fills the full width.
        for (javafx.scene.Node n : form.getChildren()) {
            Integer col = GridPane.getColumnIndex(n);
            if (col != null && col == 1 && n instanceof Region) {
                GridPane.setHgrow(n, Priority.ALWAYS);
                ((Region) n).setMaxWidth(Double.MAX_VALUE);
            }
        }

        Label msg = new Label();
        msg.setWrapText(true);

        Button submit = PremiumUI.primaryButton("Submit Venue for Admin Verification");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            msg.setText("");

            String partnerEmail = email.getText().trim().toLowerCase();
            String partnerPassword = password.getText();

            String mapsLink = mapsUrl.getText() == null ? "" : mapsUrl.getText().trim();

            if (owner.getText().trim().isEmpty()
                    || venue.getText().trim().isEmpty()
                    || partnerEmail.isEmpty()
                    || partnerPassword.isEmpty()
                    || confirmPassword.getText().isEmpty()
                    || venueType.getValue() == null
                    || sport.getValue() == null
                    || address.getText().trim().isEmpty()
                    || city.getText().trim().isEmpty()
                    || phone.getText().trim().isEmpty()
                    || status.getValue() == null
                    || price.getText().trim().isEmpty()
                    || mapsLink.isEmpty()) {
                showError(msg, "Please complete all required fields, including the Google Maps location link.");
                return;
            }

            if (!mapsLink.toLowerCase().contains("google.") && !mapsLink.toLowerCase().contains("maps.")) {
                showError(msg, "Please paste a valid Google Maps link for the venue location.");
                return;
            }

            if (!partnerEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                showError(msg, "Please enter a valid login email address.");
                return;
            }

            if (partnerPassword.length() < 4) {
                showError(msg, "Password must be at least 4 characters.");
                return;
            }

            if (!partnerPassword.equals(confirmPassword.getText())) {
                showError(msg, "Passwords do not match.");
                return;
            }

            String digitsOnly = phone.getText().replaceAll("[^0-9]", "");
            if (digitsOnly.length() < 10) {
                showError(msg, "Please enter a valid 10-digit contact number.");
                return;
            }

            int hourlyPrice;
            try {
                hourlyPrice = Integer.parseInt(price.getText().trim());
                if (hourlyPrice <= 0) {
                    showError(msg, "Hourly price must be greater than zero.");
                    return;
                }
            } catch (NumberFormatException ex) {
                showError(msg, "Hourly price must be a valid number.");
                return;
            }

            DemoState.partnerSubmit(owner.getText().trim());
            DemoState.venueName = venue.getText().trim();
            DemoState.venueAdded = true;
            String mapsLinkNormalized = mapsLink;
            if (!mapsLinkNormalized.startsWith("http://") && !mapsLinkNormalized.startsWith("https://")) {
                mapsLinkNormalized = "https://" + mapsLinkNormalized;
            }

            com.sport.controller.VerificationController.VerificationController.submitFull(
                    "PARTNER",
                    owner.getText().trim(),
                    partnerEmail,
                    partnerPassword,
                    sport.getValue(),
                    city.getText().trim(),
                    phone.getText().trim(),
                    venue.getText().trim(),
                    mapsLinkNormalized,
                    uploadedPhotos.isEmpty() ? null : uploadedPhotos.get(0),
                    uploadedPhotos,
                    "Venue: " + venue.getText().trim()
                            + " | Type: " + venueType.getValue()
                            + " | Ownership: " + status.getValue()
                            + " | Base price: Rs." + hourlyPrice + "/hr"
                            + " | Address: " + address.getText().trim());

            msg.setText("✓ Venue submitted. Status: PENDING ADMIN VERIFICATION.\n"
                    + "Once approved, sign in with " + partnerEmail + " and the password you set.");
            msg.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            submit.setDisable(true);
        });

        formCard.getChildren().addAll(
                PremiumUI.title("Venue Onboarding Form", 24),
                PremiumUI.subtitle("These details are used for Admin verification and venue listing."),
                form,
                msg,
                submit
        );

        content.getChildren().addAll(back, hero, formCard);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private void goBack() {
        if ("PARTNER".equalsIgnoreCase(AppSession.getRole())) {
            new PartnerDashboardView().run();
        } else {
            new PartnerLoginView().run();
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
                "-fx-control-inner-background: #1c2333;" +
                "-fx-text-base-color: #c9d1d9;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 4;"
        );
    }

    /** Re-renders the uploaded-photo thumbnails with per-photo remove buttons. */
    private void refreshThumbs(FlowPane strip, Label status, java.util.ArrayList<String> photos,
                               int max, String rejected) {
        strip.getChildren().clear();

        for (int i = 0; i < photos.size(); i++) {
            final int idx = i;
            ImageView thumb = ImageUtil.imageViewFromData(photos.get(i), 110, 80);
            thumb.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 8;");

            Button remove = new Button("✕");
            remove.setStyle(
                    "-fx-background-color: #f85149; -fx-text-fill: white; -fx-font-weight: bold;" +
                    "-fx-background-radius: 999; -fx-padding: 2 7; -fx-cursor: hand;");
            remove.setOnAction(e -> {
                photos.remove(idx);
                refreshThumbs(strip, status, photos, max, "");
            });

            StackPane cell = new StackPane();
            cell.setPrefSize(110, 84);
            cell.getChildren().add(thumb);
            StackPane.setAlignment(remove, Pos.TOP_RIGHT);
            StackPane.setMargin(remove, new Insets(4));
            cell.getChildren().add(remove);
            strip.getChildren().add(cell);
        }

        boolean has = !photos.isEmpty();
        strip.setVisible(has);
        strip.setManaged(has);

        if (rejected != null && !rejected.isEmpty()) {
            status.setText("✓ Added " + photos.size() + " photo(s). Skipped:" + rejected);
            status.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
        } else if (has) {
            status.setText("✓ " + photos.size() + " / " + max + " photo(s) attached. Players see these after approval.");
            status.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
        } else {
            status.setText("No photos selected yet. Players will see these after approval.");
            status.setStyle("");
        }
    }

    private void showError(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 12px; -fx-font-weight: bold;");
    }
}