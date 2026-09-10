package com.sport.view.Homepage;
/*
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class PartnerDashboardView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Partner Dashboard");
        title.setFont(Font.font("Arial", 28));
        title.setStyle("-fx-font-weight: bold;");

        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER_LEFT);
        stats.getChildren().addAll(
            createStatCard("Total Bookings", "142"),
            createStatCard("Venues", "3"),
            createStatCard("Revenue", "₹42,300")
        );

        Label recentLabel = new Label("Recent Bookings");
        recentLabel.setFont(Font.font("Arial", 18));
        recentLabel.setStyle("-fx-font-weight: bold;");

        VBox bookings = new VBox(10);
        bookings.getChildren().addAll(
            createBookingItem("SS-8241KD", "Turf Arena", "Today, 6:00 PM", "Confirmed"),
            createBookingItem("SS-8107PB", "Smash Point", "Yesterday, 8:00 AM", "Completed")
        );

        content.getChildren().addAll(title, stats, recentLabel, bookings);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }

    private VBox createStatCard(String label, String value) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15, 25, 15, 25));
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        card.setAlignment(Pos.CENTER);
        Label valLabel = new Label(value);
        valLabel.setFont(Font.font("Arial", 22));
        valLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #007bff;");
        Label lblLabel = new Label(label);
        lblLabel.setStyle("-fx-text-fill: #555;");
        card.getChildren().addAll(valLabel, lblLabel);
        return card;
    }

    private VBox createBookingItem(String id, String venue, String time, String status) {
        VBox item = new VBox(2);
        item.setPadding(new Insets(10, 15, 10, 15));
        item.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-background-radius: 5;");
        Label idLabel = new Label(id);
        idLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label detailLabel = new Label(venue + " • " + time);
        detailLabel.setStyle("-fx-text-fill: #555;");
        Label statusLabel = new Label(status);
        statusLabel.setStyle("-fx-text-fill: #007bff; -fx-font-weight: bold;");
        if (status.equals("Completed")) statusLabel.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
        item.getChildren().addAll(idLabel, detailLabel, statusLabel);
        return item;
    }
}
*/



import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PartnerDashboardView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label("Partner Dashboard");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        HBox statsBox = new HBox(20);
        statsBox.getChildren().addAll(
                createStatCard("Total Bookings", "1,284"),
                createStatCard("Listed Venues", "3"),
                createStatCard("Total Revenue", "₹3,01,000")
        );

        Label recentTitle = new Label("Recent Bookings");
        recentTitle.setFont(Font.font("System", FontWeight.BOLD, 20));

        VBox bookingList = new VBox(10);
        bookingList.getChildren().addAll(
                createBookingItem("SS-8241KD", "Turf Arena Baner", "Aarav Deshpande", "₹1,125"),
                createBookingItem("SS-8107PB", "SmashPoint Kothrud", "Priya K.", "₹400"),
                createBookingItem("SS-7719CR", "Greenfield Hinjawadi", "Rahul Patil", "₹2,400"),
                createBookingItem("SS-7602PS", "LevelUp Lounge", "Tanvi B.", "₹250")
        );

        content.getChildren().addAll(title, statsBox, recentTitle, bookingList);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }

    private VBox createStatCard(String header, String val) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(20, 20, 20, 20));
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label h = new Label(header);
        h.setStyle("-fx-text-fill: #555555;");
        Label v = new Label(val);
        v.setFont(Font.font("System", FontWeight.BOLD, 22));
        v.setStyle("-fx-text-fill: #1a3a2e;");

        card.getChildren().addAll(h, v);
        HomeView.applyHoverEffect(card);
        return card;
    }

    private HBox createBookingItem(String id, String venue, String customer, String amt) {
        HBox item = new HBox(15);
        item.setPadding(new Insets(12, 15, 12, 15));
        item.setAlignment(Pos.CENTER_LEFT);
        item.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox left = new VBox(2);
        Label idLbl = new Label("ID: " + id + " • " + venue);
        idLbl.setFont(Font.font("System", FontWeight.BOLD, 14));
        Label custLbl = new Label("Customer: " + customer);
        custLbl.setStyle("-fx-text-fill: #555555;");
        left.getChildren().addAll(idLbl, custLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label amtLbl = new Label(amt);
        amtLbl.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");

        item.getChildren().addAll(left, spacer, amtLbl);
        return item;
    }
}