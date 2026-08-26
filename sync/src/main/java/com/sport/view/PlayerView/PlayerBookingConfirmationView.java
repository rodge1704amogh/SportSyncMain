package com.sport.view.PlayerView;

import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Homepage.BookingsView;
import com.sport.view.Homepage.ExploreView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerBookingConfirmationView implements Runnable {
    private final BookingModel booking;

    public PlayerBookingConfirmationView(BookingModel booking) {
        this.booking = booking;
    }

    @Override
    public void run() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(35, 50, 40, 50));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #0d1117;");

        VBox card = new VBox(18);
        card.setMaxWidth(760);
        card.setPadding(new Insets(30));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 16px; -fx-border-radius: 16px;");

        Label successIcon = new Label("✓");
        successIcon.setAlignment(Pos.CENTER);
        successIcon.setStyle("-fx-background-color: #238636; -fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold; -fx-padding: 8 17; -fx-background-radius: 40px;");

        Label title = new Label("Booking Confirmed");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Your slot is locked. Show this booking ID at the venue counter.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        GridPane details = new GridPane();
        details.setHgap(22);
        details.setVgap(12);
        details.setPadding(new Insets(18));
        details.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        addRow(details, 0, "Booking ID", booking.getBookingId());
        addRow(details, 1, "Venue", booking.getVenueName());
        addRow(details, 2, "Sport", booking.getSport());
        addRow(details, 3, "Date", booking.getBookingDate());
        addRow(details, 4, "Time Slot", booking.getTimeSlot());
        addRow(details, 5, "Duration", booking.getDurationHours() + " hour(s)");
        addRow(details, 6, "Players", String.valueOf(booking.getPlayerCount()));
        addRow(details, 7, "Amount Paid", "₹" + booking.getAmount());
        addRow(details, 8, "Status", booking.getStatus() + " • " + booking.getPaymentStatus());

        HBox actions = new HBox(14);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button myBookings = primaryButton("View My Bookings");
        myBookings.setOnAction(e -> new BookingsView().run());

        Button bookAnother = ghostButton("Book Another Venue");
        bookAnother.setOnAction(e -> new ExploreView().run());

        Button dashboard = ghostButton("Player Dashboard");
        dashboard.setOnAction(e -> new PlayerDashboardView().run());

        actions.getChildren().addAll(myBookings, bookAnother, dashboard);

        card.getChildren().addAll(successIcon, title, subtitle, details, actions);
        content.getChildren().add(card);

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

    private void addRow(GridPane grid, int row, String key, String value) {
        Label keyLabel = new Label(key);
        keyLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-font-size: 14px;");
        valueLabel.setWrapText(true);

        grid.add(keyLabel, 0, row);
        grid.add(valueLabel, 1, row);
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 22; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button ghostButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-border-color: #30363d; -fx-font-weight: bold; -fx-padding: 10 18; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }
}
