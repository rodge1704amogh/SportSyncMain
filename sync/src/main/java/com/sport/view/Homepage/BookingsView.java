package com.sport.view.Homepage;

import com.sport.view.Shared.PlayerNavigation;


import com.sport.view.Shared.AuthGuard;
import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.PlayerView.PlayerBookingConfirmationView;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class BookingsView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(22);
        content.setPadding(new Insets(28, 50, 35, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = ghostButton(PlayerNavigation.backLabel());
        backBtn.setOnAction(e -> PlayerNavigation.goBack());
        topBar.getChildren().add(backBtn);

        Label title = new Label("My Bookings");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Track upcoming reservations, pending payments and confirmed venue passes.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        HBox stats = new HBox(16);
        ArrayList<BookingModel> bookings = BookingController.getAllBookings();

        int paidCount = 0;
        int unpaidCount = 0;
        int totalAmount = 0;

        for (BookingModel b : bookings) {
            if ("PAID".equalsIgnoreCase(b.getPaymentStatus())) {
                paidCount++;
                totalAmount += b.getAmount();
            } else {
                unpaidCount++;
            }
        }

        stats.getChildren().addAll(
                metricCard("TOTAL BOOKINGS", String.valueOf(bookings.size()), "#58a6ff"),
                metricCard("CONFIRMED", String.valueOf(paidCount), "#28a745"),
                metricCard("PENDING PAYMENT", String.valueOf(unpaidCount), "#f39c12"),
                metricCard("PAID VALUE", "₹" + totalAmount, "#8957e5")
        );

        VBox bookingList = new VBox(14);
        if (bookings.isEmpty()) {
            bookingList.getChildren().add(emptyState());
        } else {
            for (BookingModel booking : bookings) {
                bookingList.getChildren().add(bookingCard(booking));
            }
        }

        content.getChildren().addAll(topBar, title, subtitle, stats, bookingList);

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

    private VBox metricCard(String title, String value, String color) {
        VBox card = new VBox(5);
        card.setPrefWidth(220);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label v = new Label(value);
        v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        v.setStyle("-fx-text-fill: " + color + ";");

        card.getChildren().addAll(t, v);
        return card;
    }

    private VBox bookingCard(BookingModel booking) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        HBox top = new HBox(12);

        VBox info = new VBox(5);
        Label venue = new Label(booking.getVenueName());
        venue.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        venue.setStyle("-fx-text-fill: #c9d1d9;");

        Label meta = new Label(booking.getSport() + " • " + booking.getBookingDate() + " • " + booking.getTimeSlot());
        meta.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Label id = new Label("Booking ID: " + booking.getBookingId() + " • Players: " + booking.getPlayerCount());
        id.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px; -fx-font-weight: bold;");

        info.getChildren().addAll(venue, meta, id);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox right = new VBox(8);
        right.setMinWidth(190);

        Label amount = new Label("₹" + booking.getAmount());
        amount.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        amount.setStyle("-fx-text-fill: #28a745;");

        Label status = new Label(booking.getStatus() + " • " + booking.getPaymentStatus());
        status.setStyle("-fx-text-fill: " + ("PAID".equalsIgnoreCase(booking.getPaymentStatus()) ? "#28a745" : "#f39c12") + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        Button actionBtn;
        if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
            actionBtn = ghostButton("View Pass");
            actionBtn.setOnAction(e -> new PlayerBookingConfirmationView(booking).run());
        } else {
            actionBtn = primaryButton("Pay Now");
            actionBtn.setOnAction(e -> new PaymentView(booking).run());
        }

        right.getChildren().addAll(amount, status, actionBtn);

        top.getChildren().addAll(info, spacer, right);
        card.getChildren().add(top);
        return card;
    }

    private VBox emptyState() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        Label title = new Label("No bookings yet");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label desc = new Label("Explore venues and reserve your first SportSync slot.");
        desc.setStyle("-fx-text-fill: #8b949e;");

        Button explore = primaryButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());

        box.getChildren().addAll(title, desc, explore);
        return box;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button ghostButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-border-color: #30363d; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }
}
