package com.sport.view.PlayerView;

import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Homepage.PaymentView;
import com.sport.view.Homepage.VenueDetailView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PlayerBookingFormView implements Runnable {
    private final int venueId;
    private final String venueName;
    private final String sport;
    private final String location;
    private final int baseHourlyRate;

    public PlayerBookingFormView(int venueId, String venueName, String sport, String location, int baseHourlyRate) {
        this.venueId = venueId;
        this.venueName = venueName;
        this.sport = sport;
        this.location = location;
        this.baseHourlyRate = baseHourlyRate;
    }

    @Override
    public void run() {
        VBox content = new VBox(22);
        content.setPadding(new Insets(28, 50, 35, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = ghostButton("← Back to Venue Details");
        backBtn.setOnAction(e -> new VenueDetailView(venueId).run());
        topBar.getChildren().add(backBtn);

        VBox heroCard = new VBox(8);
        heroCard.setPadding(new Insets(22));
        heroCard.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 14px; -fx-border-radius: 14px;");

        Label badge = new Label("PLAYER BOOKING");
        badge.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12px; -fx-font-size: 11px;");

        Label title = new Label("Confirm Your Slot");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label venue = new Label(venueName + " • " + sport + " • " + location);
        venue.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        heroCard.getChildren().addAll(badge, title, venue);

        GridPane formGrid = new GridPane();
        formGrid.setHgap(20);
        formGrid.setVgap(16);
        formGrid.setPadding(new Insets(20));
        formGrid.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 14px; -fx-border-radius: 14px;");

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        styleInput(datePicker);

        ComboBox<String> slotCombo = new ComboBox<>();
        slotCombo.setPromptText("Choose a time slot");
        slotCombo.getItems().addAll(
                "06:00 AM - 07:00 AM • Morning • ₹" + baseHourlyRate + "/hr",
                "07:00 AM - 08:00 AM • Morning • ₹" + baseHourlyRate + "/hr",
                "05:00 PM - 06:00 PM • Peak • ₹" + getPeakRate() + "/hr",
                "06:00 PM - 07:00 PM • Peak • ₹" + getPeakRate() + "/hr",
                "07:00 PM - 08:00 PM • Peak • ₹" + getPeakRate() + "/hr",
                "08:00 PM - 09:00 PM • Peak • ₹" + getPeakRate() + "/hr"
        );
        styleInput(slotCombo);

        ComboBox<Integer> durationCombo = new ComboBox<>();
        durationCombo.setPromptText("Duration");
        durationCombo.getItems().addAll(1, 2, 3, 4);
        durationCombo.setValue(1);
        styleInput(durationCombo);

        Spinner<Integer> playerSpinner = new Spinner<>(1, 30, 10);
        playerSpinner.setEditable(true);
        playerSpinner.setPrefWidth(220);
        playerSpinner.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9;");

        TextArea notes = new TextArea();
        notes.setPromptText("Any special request? Example: Need bibs, football, extra water bottles...");
        notes.setPrefRowCount(3);
        notes.setWrapText(true);
        notes.setStyle("-fx-control-inner-background: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681; -fx-border-color: #30363d;");

        formGrid.add(label("Booking Date"), 0, 0);
        formGrid.add(datePicker, 1, 0);
        formGrid.add(label("Time Slot"), 0, 1);
        formGrid.add(slotCombo, 1, 1);
        formGrid.add(label("Duration"), 0, 2);
        formGrid.add(durationCombo, 1, 2);
        formGrid.add(label("Number of Players"), 0, 3);
        formGrid.add(playerSpinner, 1, 3);
        formGrid.add(label("Special Request"), 0, 4);
        formGrid.add(notes, 1, 4);

        VBox summaryCard = new VBox(12);
        summaryCard.setPadding(new Insets(20));
        summaryCard.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 14px; -fx-border-radius: 14px;");

        Label summaryTitle = new Label("Booking Summary");
        summaryTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        summaryTitle.setStyle("-fx-text-fill: #c9d1d9;");

        Label summary = new Label("Choose a date and slot to calculate your booking.");
        summary.setWrapText(true);
        summary.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Label amount = new Label("Total: ₹0");
        amount.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        amount.setStyle("-fx-text-fill: #28a745;");

        Label message = new Label();
        message.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 13px;");

        Button continueBtn = primaryButton("Continue to Secure Payment");

        summaryCard.getChildren().addAll(summaryTitle, summary, amount, message, continueBtn);

        Runnable refresh = () -> updateSummary(summary, amount, datePicker, slotCombo, durationCombo, playerSpinner);
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        slotCombo.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        durationCombo.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        playerSpinner.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());

        continueBtn.setOnAction(e -> {
            message.setText("");

            LocalDate selectedDate = datePicker.getValue();
            String selectedSlot = slotCombo.getValue();
            Integer duration = durationCombo.getValue();
            Integer players = playerSpinner.getValue();

            if (selectedDate == null) {
                message.setText("Please select a booking date.");
                return;
            }

            if (selectedDate.isBefore(LocalDate.now())) {
                message.setText("Booking date cannot be in the past.");
                return;
            }

            if (selectedSlot == null || selectedSlot.trim().isEmpty()) {
                message.setText("Please select a time slot.");
                return;
            }

            if (duration == null || duration <= 0) {
                message.setText("Please select a valid duration.");
                return;
            }

            if (players == null || players <= 0) {
                message.setText("Please enter a valid number of players.");
                return;
            }

            int totalAmount = calculateAmount(selectedSlot, duration);
            String formattedDate = selectedDate.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
            String cleanSlot = cleanSlot(selectedSlot);

            new PaymentView(
                    venueName,
                    sport,
                    formattedDate,
                    cleanSlot,
                    duration,
                    players,
                    totalAmount,
                    "BOOKING_FORM"
            ).run();
        });

        content.getChildren().addAll(topBar, heroCard, formGrid, summaryCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }

    private void updateSummary(Label summary, Label amount, DatePicker datePicker,
                               ComboBox<String> slotCombo, ComboBox<Integer> durationCombo,
                               Spinner<Integer> playerSpinner) {
        LocalDate selectedDate = datePicker.getValue();
        String selectedSlot = slotCombo.getValue();
        Integer duration = durationCombo.getValue();
        Integer players = playerSpinner.getValue();

        if (selectedDate == null || selectedSlot == null || duration == null || players == null) {
            summary.setText("Choose a date and slot to calculate your booking.");
            amount.setText("Total: ₹0");
            return;
        }

        int totalAmount = calculateAmount(selectedSlot, duration);
        String formattedDate = selectedDate.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));

        summary.setText(
                "Venue: " + venueName +
                "\nSport: " + sport +
                "\nDate: " + formattedDate +
                "\nSlot: " + cleanSlot(selectedSlot) +
                "\nDuration: " + duration + " hour(s)" +
                "\nPlayers: " + players
        );
        amount.setText("Total: ₹" + totalAmount);
    }

    private int calculateAmount(String selectedSlot, int duration) {
        return getSlotRate(selectedSlot) * duration;
    }

    private int getSlotRate(String selectedSlot) {
        if (selectedSlot == null) {
            return baseHourlyRate;
        }

        if (selectedSlot.contains(String.valueOf(getPeakRate()))) {
            return getPeakRate();
        }

        return baseHourlyRate;
    }

    private int getPeakRate() {
        return (int) Math.round(baseHourlyRate * 1.25);
    }

    private String cleanSlot(String selectedSlot) {
        if (selectedSlot == null) {
            return "";
        }

        String[] parts = selectedSlot.split("•");
        return parts[0].trim();
    }

    private Label label(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-font-size: 13px;");
        return label;
    }

    private void styleInput(Control control) {
        control.setPrefWidth(320);
        control.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px;");
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 11 24; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button ghostButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        return button;
    }
}
