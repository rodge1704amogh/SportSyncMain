package com.sport.view.AdminView;

import com.sportsync.controller.admin.AdminDashboardController;
import com.sportsync.model.admin.AdminDashboardModel;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminDashboardView extends BorderPane {
    
    private final AdminDashboardController controller;
    private AdminDashboardModel model;
    
    // UI Components
    private GridPane kpiGrid;
    private TableView<VenueApproval> approvalTable;
    private ListView<ActivityItem> activityList;
    private TableView<Booking> bookingsTable;
    private VBox needsAttentionBox;
    private Label gmvLabel, commissionLabel, usersLabel, venuesLabel;
    private Label gmvChange, commissionChange, usersChange, venuesChange;
    
    public AdminDashboardView() {
        controller = new AdminDashboardController(this);
        model = new AdminDashboardModel();
        
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f4f6f9;");
        
        buildUI();
        loadData();
    }
    
    private void buildUI() {
        // Main Layout
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(0));
        
        // 1. Header Section
        mainLayout.getChildren().add(createHeader());
        
        // 2. Control Room Title
        mainLayout.getChildren().add(createTitleSection());
        
        // 3. KPI Cards
        mainLayout.getChildren().add(createKPIGrid());
        
        // 4. Main Content (Approval Queue + Bookings)
        mainLayout.getChildren().add(createMainContent());
        
        // 5. Footer
        mainLayout.getChildren().add(createFooter());
        
        setCenter(mainLayout);
    }
    
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(0, 0, 15, 0));
        header.setStyle("-fx-border-color: #dee2e6; -fx-border-width: 0 0 1 0;");
        
        HBox headerContent = new HBox(20);
        headerContent.setAlignment(Pos.CENTER_LEFT);
        
        // Logo and Title
        Label logo = new Label("🏏 SportSync");
        logo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label adminLabel = new Label("ADMIN CONSOLE");
        adminLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d; -fx-font-weight: bold;");
        adminLabel.setPadding(new Insets(0, 0, 0, 10));
        adminLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d; -fx-font-weight: bold; -fx-border-color: #dee2e6; -fx-border-width: 0 0 0 1; -fx-padding: 0 0 0 10;");
        
        // Search Bar
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_RIGHT);
        searchBox.setPrefWidth(300);
        
        TextField searchField = new TextField();
        searchField.setPromptText("Search users, venues, booking IDs...");
        searchField.setPrefWidth(250);
        searchField.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 8 15;");
        
        Button searchBtn = new Button("🔍");
        searchBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 8 15;");
        
        // Admin Profile
        HBox profileBox = new HBox(10);
        profileBox.setAlignment(Pos.CENTER_RIGHT);
        
        Label profileLabel = new Label("MK");
        profileLabel.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 5 10; -fx-background-radius: 20;");
        
        Label profileName = new Label("Meera Kulkarni");
        profileName.setStyle("-fx-font-size: 14px; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        
        Label profileRole = new Label("Super admin");
        profileRole.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        
        VBox profileInfo = new VBox(2);
        profileInfo.getChildren().addAll(profileName, profileRole);
        
        searchBox.getChildren().addAll(searchField, searchBtn);
        headerContent.getChildren().addAll(logo, adminLabel, new Region(), searchBox, profileLabel, profileInfo);
        HBox.setHgrow(new Region(), Priority.ALWAYS);
        
        // Platform Health
        HBox healthBox = new HBox(10);
        healthBox.setAlignment(Pos.CENTER_RIGHT);
        
        Label healthLabel = new Label("PLATFORM HEALTH");
        healthLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d; -fx-font-weight: bold;");
        
        Label healthValue = new Label("98.4%");
        healthValue.setStyle("-fx-font-size: 14px; -fx-text-fill: #28a745; -fx-font-weight: bold;");
        
        Label healthStatus = new Label("✓ Slot sync uptime, last 30 days");
        healthStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c757d;");
        
        healthBox.getChildren().addAll(healthLabel, healthValue, healthStatus);
        
        header.getChildren().addAll(headerContent, healthBox);
        return header;
    }
    
    private VBox createTitleSection() {
        VBox titleBox = new VBox(5);
        titleBox.setPadding(new Insets(10, 0, 10, 0));
        
        Label title = new Label("📊 CONTROL ROOM");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitle = new Label("Platform overview — Everything happening across SportSync right now — players, venue partners, coaches, money movement and moderation.");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");
        subtitle.setWrapText(true);
        
        // Export Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button exportBtn = new Button("📥 Export report");
        exportBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5;");
        
        Button payoutBtn = new Button("💰 Run payout batch");
        payoutBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5;");
        
        buttonBox.getChildren().addAll(exportBtn, payoutBtn);
        
        titleBox.getChildren().addAll(title, subtitle, buttonBox);
        return titleBox;
    }
    
    private GridPane createKPIGrid() {
        kpiGrid = new GridPane();
        kpiGrid.setHgap(20);
        kpiGrid.setVgap(15);
        kpiGrid.setPadding(new Insets(10, 0, 10, 0));
        
        // Create 4 KPI Cards
        gmvLabel = createKPIValue("₹39,20,000");
        gmvChange = createKPIChange("+16.0% vs July", true);
        
        commissionLabel = createKPIValue("₹5,88,000");
        commissionChange = createKPIChange("15% take rate net of refunds", true);
        
        usersLabel = createKPIValue("48,210");
        usersChange = createKPIChange("+2,140 new in 30 days", true);
        
        venuesLabel = createKPIValue("230");
        venuesChange = createKPIChange("9 pending approval queue", false);
        
        addKPICard(kpiGrid, 0, 0, "💵", "GMV THIS MONTH", gmvLabel, gmvChange);
        addKPICard(kpiGrid, 1, 0, "💰", "COMMISSION EARNED", commissionLabel, commissionChange);
        addKPICard(kpiGrid, 2, 0, "👥", "ACTIVE USERS", usersLabel, usersChange);
        addKPICard(kpiGrid, 3, 0, "📍", "LIVE VENUES", venuesLabel, venuesChange);
        
        return kpiGrid;
    }
    
    private Label createKPIValue(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        return label;
    }
    
    private Label createKPIChange(String text, boolean positive) {
        Label label = new Label(text);
        String color = positive ? "#28a745" : "#dc3545";
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: " + color + ";");
        return label;
    }
    
    private void addKPICard(GridPane grid, int col, int row, String icon, String title, Label value, Label change) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        
        HBox iconBox = new HBox(10);
        iconBox.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 20px;");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d; -fx-font-weight: bold;");
        
        iconBox.getChildren().addAll(iconLabel, titleLabel);
        
        card.getChildren().addAll(iconBox, value, change);
        
        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5);");
        });
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        });
        
        // Animate number on load
        animateKPIValue(value);
        
        grid.add(card, col, row);
    }
    
    private void animateKPIValue(Label label) {
        String text = label.getText();
        if (text.startsWith("₹")) {
            // Animate for currency values
            String numStr = text.replace("₹", "").replace(",", "");
            try {
                int target = Integer.parseInt(numStr);
                Timeline timeline = new Timeline();
                for (int i = 0; i <= 20; i++) {
                    int progress = (int) (target * (i / 20.0));
                    String formatted = String.format("₹%,d", progress);
                    KeyFrame keyFrame = new KeyFrame(
                        Duration.millis(i * 30),
                        e -> label.setText(formatted)
                    );
                    timeline.getKeyFrames().add(keyFrame);
                }
                timeline.play();
            } catch (NumberFormatException e) {
                // Skip animation
            }
        }
    }
    
    private HBox createMainContent() {
        HBox mainContent = new HBox(20);
        mainContent.setPrefHeight(700);
        
        // Left Section (60% width)
        VBox leftSection = new VBox(20);
        leftSection.setPrefWidth(850);
        leftSection.getChildren().addAll(
            createApprovalSection(),
            createActivitySection()
        );
        
        // Right Section (40% width)
        VBox rightSection = new VBox(20);
        rightSection.setPrefWidth(500);
        rightSection.getChildren().addAll(
            createBookingsSection(),
            createNeedsAttention()
        );
        
        mainContent.getChildren().addAll(leftSection, rightSection);
        return mainContent;
    }
    
    private VBox createApprovalSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        
        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("✅ Approval queue");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitle = new Label("Venue listings waiting on documents, safety checks or moderation review");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button downloadBtn = new Button("📥 Download queue");
        downloadBtn.setStyle("-fx-background-color: #f8f9fa; -fx-text-fill: #2c3e50; -fx-padding: 6 15; -fx-background-radius: 5; -fx-border-color: #dee2e6; -fx-border-radius: 5;");
        
        Button approveAllBtn = new Button("✓ Bulk approve verified");
        approveAllBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 6 15; -fx-background-radius: 5;");
        
        header.getChildren().addAll(title, subtitle, spacer, downloadBtn, approveAllBtn);
        
        // Table
        approvalTable = createApprovalTable();
        
        section.getChildren().addAll(header, approvalTable);
        return section;
    }
    
    private TableView<VenueApproval> createApprovalTable() {
        approvalTable = new TableView<>();
        approvalTable.setPrefHeight(250);
        
        // Columns
        TableColumn<VenueApproval, String> venueCol = new TableColumn<>("VENUE");
        venueCol.setPrefWidth(250);
        venueCol.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        
        TableColumn<VenueApproval, String> partnerCol = new TableColumn<>("PARTNER");
        partnerCol.setPrefWidth(180);
        partnerCol.setCellValueFactory(cellData -> cellData.getValue().partnerProperty());
        
        TableColumn<VenueApproval, String> sportCol = new TableColumn<>("SPORTS");
        sportCol.setPrefWidth(150);
        sportCol.setCellValueFactory(cellData -> cellData.getValue().sportProperty());
        
        TableColumn<VenueApproval, String> statusCol = new TableColumn<>("STATUS");
        statusCol.setPrefWidth(120);
        statusCol.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        statusCol.setCellFactory(col -> new TableCell<VenueApproval, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    String style = "-fx-padding: 2 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;";
                    if (item.equals("Pending")) {
                        badge.setStyle(style + "-fx-background-color: #ffc107; -fx-text-fill: black;");
                    } else if (item.equals("Flagged")) {
                        badge.setStyle(style + "-fx-background-color: #fd7e14; -fx-text-fill: white;");
                    } else if (item.equals("Approved")) {
                        badge.setStyle(style + "-fx-background-color: #28a745; -fx-text-fill: white;");
                    } else {
                        badge.setStyle(style + "-fx-background-color: #dc3545; -fx-text-fill: white;");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });
        
        TableColumn<VenueApproval, Void> actionCol = new TableColumn<>("ACTION");
        actionCol.setPrefWidth(180);
        actionCol.setCellFactory(col -> new TableCell<VenueApproval, Void>() {
            private final Button approveBtn = new Button("✓ Approve");
            private final Button rejectBtn = new Button("✗ Reject");
            private final HBox buttons = new HBox(5);
            
            {
                approveBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 2 10; -fx-background-radius: 3; -fx-font-size: 11px;");
                rejectBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 2 10; -fx-background-radius: 3; -fx-font-size: 11px;");
                buttons.getChildren().addAll(approveBtn, rejectBtn);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    VenueApproval approval = getTableView().getItems().get(getIndex());
                    approveBtn.setOnAction(e -> controller.approveVenue(approval));
                    rejectBtn.setOnAction(e -> controller.rejectVenue(approval));
                    setGraphic(buttons);
                }
            }
        });
        
        approvalTable.getColumns().addAll(venueCol, partnerCol, sportCol, statusCol, actionCol);
        
        // Add sample data
        approvalTable.getItems().addAll(
            new VenueApproval("LevelUp Gaming Wakad", "Wakad • 6 courts • ₹250/hr", 
                "LevelUp Sports LLP", "PS5, 8 Ball Pool", "Pending"),
            new VenueApproval("The Pitch NIBM", "NIBM • 3 courts • ₹1,100/hr", 
                "Pitch Ventures", "Football, Cricket", "Pending"),
            new VenueApproval("AquaOne Kalyani Nagar", "Kalyani Nagar • 2 courts • ₹600/hr", 
                "AquaOne Clubs", "Swimming", "Flagged")
        );
        
        return approvalTable;
    }
    
    private VBox createActivitySection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        
        Label title = new Label("📋 Live activity");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitle = new Label("Last 2 hours");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        
        activityList = new ListView<>();
        activityList.setPrefHeight(180);
        activityList.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        
        // Add sample activities
        activityList.getItems().addAll(
            new ActivityItem("09:42", "LevelUp Gaming Wakad submitted 6 new PS5 slots for approval", "Listing"),
            new ActivityItem("09:18", "Refund of ₹2,400 processed for booking SS-7719CR", "Payments"),
            new ActivityItem("08:55", "Coach Aisha Khan uploaded certification documents", "Users"),
            new ActivityItem("08:31", "AquaOne Kalyani Nagar flagged after 3rd hygiene complaint", "Moderation"),
            new ActivityItem("07:50", "Weekly partner payout batch PO-2202 moved to processing", "Payments")
        );
        
        activityList.setCellFactory(listView -> new ListCell<ActivityItem>() {
            @Override
            protected void updateItem(ActivityItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cell = new HBox(15);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    cell.setPadding(new Insets(8, 0, 8, 0));
                    
                    Label time = new Label(item.getTime());
                    time.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #6c757d; -fx-min-width: 50;");
                    
                    Label event = new Label(item.getEvent());
                    event.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
                    
                    Label type = new Label(item.getType());
                    type.setStyle("-fx-background-color: #e9ecef; -fx-padding: 2 10; -fx-background-radius: 10; -fx-font-size: 10px; -fx-text-fill: #6c757d;");
                    
                    cell.getChildren().addAll(time, event, new Region(), type);
                    HBox.setHgrow(new Region(), Priority.ALWAYS);
                    
                    setGraphic(cell);
                    setText(null);
                }
            }
        });
        
        section.getChildren().addAll(title, subtitle, activityList);
        return section;
    }
    
    private VBox createBookingsSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("📅 Latest bookings");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitle = new Label("Payments captured across all venues");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button viewAllBtn = new Button("View all →");
        viewAllBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-font-weight: bold; -fx-cursor: hand;");
        
        header.getChildren().addAll(title, subtitle, spacer, viewAllBtn);
        
        bookingsTable = createBookingsTable();
        
        section.getChildren().addAll(header, bookingsTable);
        return section;
    }
    
    private TableView<Booking> createBookingsTable() {
        bookingsTable = new TableView<>();
        bookingsTable.setPrefHeight(250);
        
        TableColumn<Booking, String> idCol = new TableColumn<>("BOOKING");
        idCol.setPrefWidth(100);
        idCol.setCellValueFactory(cellData -> cellData.getValue().bookingIdProperty());
        
        TableColumn<Booking, String> playerCol = new TableColumn<>("PLAYER");
        playerCol.setPrefWidth(120);
        playerCol.setCellValueFactory(cellData -> cellData.getValue().playerProperty());
        
        TableColumn<Booking, String> venueCol = new TableColumn<>("VENUE");
        venueCol.setPrefWidth(150);
        venueCol.setCellValueFactory(cellData -> cellData.getValue().venueProperty());
        
        TableColumn<Booking, String> slotCol = new TableColumn<>("SLOT");
        slotCol.setPrefWidth(120);
        slotCol.setCellValueFactory(cellData -> cellData.getValue().slotProperty());
        
        TableColumn<Booking, Integer> amountCol = new TableColumn<>("AMOUNT");
        amountCol.setPrefWidth(100);
        amountCol.setCellValueFactory(cellData -> cellData.getValue().amountProperty().asObject());
        amountCol.setCellFactory(col -> new TableCell<Booking, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("₹" + item);
                }
            }
        });
        
        TableColumn<Booking, String> statusCol = new TableColumn<>("STATUS");
        statusCol.setPrefWidth(100);
        statusCol.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        statusCol.setCellFactory(col -> new TableCell<Booking, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    String style = "-fx-padding: 2 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;";
                    switch (item) {
                        case "Paid":
                            badge.setStyle(style + "-fx-background-color: #28a745; -fx-text-fill: white;");
                            break;
                        case "Refunded":
                            badge.setStyle(style + "-fx-background-color: #6c757d; -fx-text-fill: white;");
                            break;
                        case "Disputed":
                            badge.setStyle(style + "-fx-background-color: #dc3545; -fx-text-fill: white;");
                            break;
                        default:
                            badge.setStyle(style + "-fx-background-color: #ffc107; -fx-text-fill: black;");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });
        
        bookingsTable.getColumns().addAll(idCol, playerCol, venueCol, slotCol, amountCol, statusCol);
        
        // Add sample bookings
        bookingsTable.getItems().addAll(
            new Booking("SS-8241KD", "Aarav Shinde", "Turf Arena Baner", "14 Aug, 7:00 PM", 1800, "Paid"),
            new Booking("SS-8107PB", "Priya Nair", "SmashPoint Badminton", "14 Aug, 6:00 AM", 800, "Paid"),
            new Booking("SS-7719CR", "Siddharth Rao", "Greenfield Cricket Hub", "13 Aug, 8:00 PM", 2400, "Refunded"),
            new Booking("SS-7602PS", "Kabir Sheth", "LevelUp Gaming Wakad", "13 Aug, 10:00 PM", 500, "Disputed"),
            new Booking("SS-7588TN", "Ishita Bose", "Rooftop Rally Courts", "12 Aug, 5:30 PM", 1400, "Paid")
        );
        
        return bookingsTable;
    }
    
    private VBox createNeedsAttention() {
        needsAttentionBox = new VBox(15);
        needsAttentionBox.setPadding(new Insets(20));
        needsAttentionBox.setStyle("-fx-background-color: #fff3cd; -fx-border-radius: 10; -fx-background-radius: 10; -fx-border-color: #ffeeba; -fx-border-width: 1;");
        
        Label title = new Label("⚠️ Needs attention");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #856404;");
        
        VBox issues = new VBox(12);
        issues.setPadding(new Insets(5, 0, 0, 0));
        
        VBox issue1 = new VBox(3);
        issue1.setPadding(new Insets(10));
        issue1.setStyle("-fx-background-color: rgba(220, 53, 69, 0.1); -fx-background-radius: 5; -fx-border-color: #f5c6cb; -fx-border-radius: 5; -fx-border-width: 1;");
        
        Label issue1Title = new Label("🔴 3 hygiene complaints — AquaOne");
        issue1Title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #dc3545;");
        Label issue1Desc = new Label("Auto-flagged listing, awaiting inspection call");
        issue1Desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        issue1.getChildren().addAll(issue1Title, issue1Desc);
        
        VBox issue2 = new VBox(3);
        issue2.setPadding(new Insets(10));
        issue2.setStyle("-fx-background-color: rgba(255, 193, 7, 0.1); -fx-background-radius: 5; -fx-border-color: #ffc107; -fx-border-radius: 5; -fx-border-width: 1;");
        
        Label issue2Title = new Label("🟡 Dispute on SS-7602PS");
        issue2Title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #856404;");
        Label issue2Desc = new Label("₹500 wallet charge contested by player");
        issue2Desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        issue2.getChildren().addAll(issue2Title, issue2Desc);
        
        VBox issue3 = new VBox(3);
        issue3.setPadding(new Insets(10));
        issue3.setStyle("-fx-background-color: rgba(23, 162, 184, 0.1); -fx-background-radius: 5; -fx-border-color: #17a2b8; -fx-border-radius: 5; -fx-border-width: 1;");
        
        Label issue3Title = new Label("🟠 2 coach verifications overdue");
        issue3Title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0c5460;");
        Label issue3Desc = new Label("Certification documents older than 72 hours");
        issue3Desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        issue3.getChildren().addAll(issue3Title, issue3Desc);
        
        issues.getChildren().addAll(issue1, issue2, issue3);
        needsAttentionBox.getChildren().addAll(title, issues);
        
        return needsAttentionBox;
    }
    
    private HBox createFooter() {
        HBox footer = new HBox(20);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(30, 0, 10, 0));
        footer.setStyle("-fx-border-color: #dee2e6; -fx-border-width: 1 0 0 0; -fx-padding: 20 0 0 0;");
        
        Label copyright = new Label("© 2026 SportSync Technologies Pvt. Ltd. — Internal admin console. Sample data.");
        copyright.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");
        
        footer.getChildren().add(copyright);
        return footer;
    }
    
    private void loadData() {
        // Firebase पासून डेटा लोड करा
        controller.loadDashboardData();
    }
    
    public void updateKPIs(AdminDashboardModel model) {
        // Firebase पासून डेटा येईल तेव्हा KPI update करा
        this.model = model;
        Platform.runLater(() -> {
            // KPI Labels Update
            g