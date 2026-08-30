package com.sport.view.BusinessView;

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

        TextField owner = input("Owner / business name");
        TextField venue = input("Venue name");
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

        form.add(label("Owner / Business"), 0, 0);
        form.add(owner, 1, 0);

        form.add(label("Venue Name"), 0, 1);
        form.add(venue, 1, 1);

        form.add(label("Venue Type"), 0, 2);
        form.add(venueType, 1, 2);

        form.add(label("Primary Sport"), 0, 3);
        form.add(sport, 1, 3);

        form.add(label("Address"), 0, 4);
        form.add(address, 1, 4);

        form.add(label("City"), 0, 5);
        form.add(city, 1, 5);

        form.add(label("Phone"), 0, 6);
        form.add(phone, 1, 6);

        form.add(label("Ownership"), 0, 7);
        form.add(status, 1, 7);

        form.add(label("Hourly Price"), 0, 8);
        form.add(price, 1, 8);

        form.add(label("Amenities"), 0, 9);
        form.add(amenities, 1, 9);

        Label msg = new Label();
        msg.setWrapText(true);

        Button submit = PremiumUI.primaryButton("Submit Venue for Admin Verification");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            msg.setText("");

            if (owner.getText().trim().isEmpty()
                    || venue.getText().trim().isEmpty()
                    || venueType.getValue() == null
                    || sport.getValue() == null
                    || address.getText().trim().isEmpty()
                    || city.getText().trim().isEmpty()
                    || phone.getText().trim().isEmpty()
                    || status.getValue() == null
                    || price.getText().trim().isEmpty()) {
                showError(msg, "Please complete all required partner and venue fields.");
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
            com.sport.controller.VerificationController.VerificationController.submit(
                    "PARTNER",
                    owner.getText().trim(),
                    com.sport.view.Shared.AppSession.isLoggedIn() && !com.sport.view.Shared.AppSession.getEmail().trim().isEmpty()
                            ? com.sport.view.Shared.AppSession.getEmail().trim().toLowerCase()
                            : "partner." + venue.getText().trim().toLowerCase().replaceAll("[^a-z0-9]", "") + "@kyc.sportsync",
                    "Owner: " + owner.getText().trim()
                            + " | Venue: " + venue.getText().trim());

            msg.setText("✓ Venue submitted successfully. Status: PENDING ADMIN VERIFICATION");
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

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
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
