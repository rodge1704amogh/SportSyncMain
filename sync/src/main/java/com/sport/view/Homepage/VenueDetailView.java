package com.sport.view.Homepage;

import com.sport.view.Shared.PlayerNavigation;


import com.sport.view.Shared.AuthGuard;
import com.sport.view.PlayerView.PlayerBookingFormView;

import com.sport.controller.BusinessController.BusinessController;

import com.sport.model.BusinessModel.BusinessModel;

/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class VenueDetailView implements Runnable {
    private int businessId;

    public VenueDetailView(int id) {
        this.businessId = id;
    }

    public VenueDetailView() {
        this(1);
    }

    @Override
    public void run() {
        // Fetch the business – may be null
        BusinessModel fetched = BusinessController.getBusinessById(businessId);
        
        // Make a final variable to hold the actual model (with fallback)
        final BusinessModel business;
        if (fetched == null) {
            business = new BusinessModel(0, "Unknown Venue", "Unknown", "unknown@example.com", "0000000000", 0);
        } else {
            business = fetched;
        }

        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label name = new Label(business.getBusinessName());
        name.setFont(Font.font("Arial", 28));
        name.setStyle("-fx-font-weight: bold;");

        Label owner = new Label("Owned by: " + business.getOwnerName());
        owner.setFont(Font.font("Arial", 16));
        owner.setStyle("-fx-text-fill: #555;");

        Label contact = new Label("📞 " + business.getPhone() + "  |  ✉️ " + business.getEmail());
        contact.setFont(Font.font("Arial", 14));
        contact.setStyle("-fx-text-fill: #444;");

        Label rating = new Label("4.8 ⭐ (120 reviews)");
        rating.setFont(Font.font("Arial", 14));
        rating.setStyle("-fx-text-fill: #f39c12;");

        Label desc = new Label("Premium venue with multiple sports facilities. Number of venues: " + business.getVenueCount());
        desc.setWrapText(true);

        Label slotsTitle = new Label("Available Slots");
        slotsTitle.setFont(Font.font("Arial", 18));
        slotsTitle.setStyle("-fx-font-weight: bold;");

        HBox slotButtons = new HBox(10);
        slotButtons.setAlignment(Pos.CENTER_LEFT);
        String[] slots = {"6:00 PM", "7:00 PM", "8:00 PM", "9:00 PM"};
        for (String slot : slots) {
            Button slotBtn = new Button(slot);
            slotBtn.setStyle("-fx-background-color: #e9ecef; -fx-padding: 8 16; -fx-border-radius: 5; -fx-background-radius: 5;");
            slotBtn.setOnAction(e -> System.out.println("Selected slot: " + slot + " for " + business.getBusinessName()));
            slotButtons.getChildren().add(slotBtn);
        }

        Button bookBtn = new Button("Book Now");
        bookBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30;");
        bookBtn.setOnAction(e -> System.out.println("Booking venue: " + business.getBusinessName()));

        content.getChildren().addAll(name, owner, contact, rating, desc, slotsTitle, slotButtons, bookBtn);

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
}*/

/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class VenueDetailView implements Runnable {
    private int businessId;

    public VenueDetailView(int businessId) {
        this.businessId = businessId;
    }

    @Override
    public void run() {
        final BusinessModel business = BusinessController.getBusinessById(businessId) != null
                ? BusinessController.getBusinessById(businessId)
                : new BusinessModel(0, "Unknown Venue", "Unknown", "unknown@example.com", "0000000000", 0);

        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label name = new Label(business.getBusinessName());
        name.setFont(Font.font("System", FontWeight.BOLD, 28));
        name.setStyle("-fx-text-fill: #1a1a2e;");

        Label owner = new Label("Owned & Managed by: " + business.getOwnerName());
        owner.setFont(Font.font("System", 16));
        owner.setStyle("-fx-text-fill: #555555;");

        Label contact = new Label("Contact: " + business.getPhone() + " | Email: " + business.getEmail());
        contact.setStyle("-fx-text-fill: #888888;");

        Label rating = new Label("⭐ 4.8 Rating • Verified Turf & Indoor Courts");
        rating.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Label desc = new Label("Top-tier multi-sport ground with FIFA-grade artificial turf, floodlights, changing rooms, and parking facilities.");
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #555555;");

        Label slotsTitle = new Label("Select Available Slot");
        slotsTitle.setFont(Font.font("System", FontWeight.BOLD, 20));

        HBox slotsBox = new HBox(10);
        String[] slots = {"6:00 PM", "7:00 PM", "8:00 PM", "9:00 PM"};
        for (String slot : slots) {
            Button slotBtn = new Button(slot);
            slotBtn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #2d5a4a; -fx-text-fill: #1a1a2e; -fx-cursor: hand; -fx-background-radius: 4; -fx-padding: 8 16 8 16;");
            slotBtn.setOnAction(e -> slotBtn.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-background-radius: 4; -fx-padding: 8 16 8 16;"));
            slotsBox.getChildren().add(slotBtn);
        }

        Button bookNowBtn = new Button("Book Now");
        bookNowBtn.setFont(Font.font("System", FontWeight.BOLD, 15));
        bookNowBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 10 30 10 30; -fx-cursor: hand; -fx-background-radius: 6;");
        bookNowBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(name, owner, contact, rating, desc, slotsTitle, slotsBox, bookNowBtn);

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
}*/


/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class VenueDetailView implements Runnable {
    private int businessId;

    // Default constructor
    public VenueDetailView() {
        this.businessId = 1;
    }

    // 1-Argument constructor
    public VenueDetailView(int businessId) {
        this.businessId = businessId;
    }

    @Override
    public void run() {
        final BusinessModel business = BusinessController.getBusinessById(businessId) != null
                ? BusinessController.getBusinessById(businessId)
                : new BusinessModel(0, "Unknown Venue", "Unknown", "unknown@example.com", "0000000000", 0);

        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label name = new Label(business.getBusinessName());
        name.setFont(Font.font("System", FontWeight.BOLD, 28));
        name.setStyle("-fx-text-fill: #1a1a2e;");

        Label owner = new Label("Owned & Managed by: " + business.getOwnerName());
        owner.setFont(Font.font("System", 16));
        owner.setStyle("-fx-text-fill: #555555;");

        Label contact = new Label("Contact: " + business.getPhone() + " | Email: " + business.getEmail());
        contact.setStyle("-fx-text-fill: #888888;");

        Label rating = new Label("⭐ 4.8 Rating • Verified Turf & Indoor Courts");
        rating.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Label desc = new Label("Top-tier multi-sport ground with FIFA-grade artificial turf, floodlights, changing rooms, and parking facilities.");
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #555555;");

        Label slotsTitle = new Label("Select Available Slot");
        slotsTitle.setFont(Font.font("System", FontWeight.BOLD, 20));

        HBox slotsBox = new HBox(10);
        String[] slots = {"6:00 PM", "7:00 PM", "8:00 PM", "9:00 PM"};
        for (String slot : slots) {
            Button slotBtn = new Button(slot);
            slotBtn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #2d5a4a; -fx-text-fill: #1a1a2e; -fx-cursor: hand; -fx-background-radius: 4; -fx-padding: 8 16 8 16;");
            slotBtn.setOnAction(e -> slotBtn.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-background-radius: 4; -fx-padding: 8 16 8 16;"));
            slotsBox.getChildren().add(slotBtn);
        }

        Button bookNowBtn = new Button("Book Now");
        bookNowBtn.setFont(Font.font("System", FontWeight.BOLD, 15));
        bookNowBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 10 30 10 30; -fx-cursor: hand; -fx-background-radius: 6;");
        bookNowBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(name, owner, contact, rating, desc, slotsTitle, slotsBox, bookNowBtn);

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
}*/


import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class VenueDetailView implements Runnable {
    private int businessId = 1;

    public VenueDetailView() {}
    public VenueDetailView(int businessId) { this.businessId = businessId; }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        final BusinessModel business = BusinessController.getBusinessById(businessId) != null
                ? BusinessController.getBusinessById(businessId)
                : new BusinessModel(1, "Turf Arena Baner", "Rajesh Patil", "rajesh@turfarena.com", "9876543210", 2, "password123");

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        VBox header = new VBox(8);
        Label nameLabel = new Label(business.getBusinessName());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        nameLabel.setStyle("-fx-text-fill: #c9d1d9;");

        Label ratingLoc = new Label("⭐ 4.8 (412 reviews) • 📍 Baner, Pune • FIFA-Grade Artificial Turf");
        ratingLoc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        header.getChildren().addAll(nameLabel, ratingLoc);

        Label slotTitle = new Label("Select Time Slot");
        slotTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        slotTitle.setStyle("-fx-text-fill: #c9d1d9;");

        HBox slotsGrid = new HBox(12);
        final Label selectionSummary = new Label("No slot selected");
        selectionSummary.setStyle("-fx-font-weight: bold; -fx-text-fill: #58a6ff; -fx-font-size: 14px;");

        String[] times = {"6:00 AM\n₹900", "7:00 AM\n₹900", "5:00 PM\n₹1,125", "6:00 PM\n₹1,125", "7:00 PM\n₹1,125"};
        for (String t : times) {
            Button slotBtn = new Button(t);
            slotBtn.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-padding: 10 14; -fx-cursor: hand;");
            slotBtn.setOnAction(e -> selectionSummary.setText("Selected Slot: " + t.replace("\n", " — ")));
            slotsGrid.getChildren().add(slotBtn);
        }

        VBox checkoutBox = new VBox(12);
        checkoutBox.setPadding(new Insets(20));
        checkoutBox.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px;");

        Button btnBookNow = new Button("Confirm & Book Slot Now");
        btnBookNow.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnBookNow.setOnAction(e -> new PlayerBookingFormView(
                business.getId(),
                business.getBusinessName(),
                "Football / Box Cricket",
                "Baner, Pune",
                900
        ).run());

        checkoutBox.getChildren().addAll(selectionSummary, btnBookNow);
        content.getChildren().addAll(header, slotTitle, slotsGrid, checkoutBox);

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
}