package com.sport.view.AdminView;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminMainLayout extends BorderPane {

    private Button btnOverview;
    private Button btnUsers;
    private Button btnListings;
    private Button btnBookings;
    private Button btnAnalytics;
    private Button btnSupport;

    public AdminMainLayout() {
        this.setStyle("-fx-background-color: #0d1117;");

        // 1. Fixed Sidebar
        this.setLeft(buildSidebar());

        // 2. Fixed TopBar
        this.setTop(buildTopBar());

        // 3. Default Page: Overview Page (Page 1) Load होईल
        showPage(new AdminDashbordView(), btnOverview);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(16, 12, 16, 12));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #0d1117;");

        // Brand Logo
        Label logo = new Label("SportSync");
        logo.setFont(Font.font("System", FontWeight.BOLD, 18));
        logo.setTextFill(Color.WHITE);

        Label subLogo = new Label("ADMIN CONSOLE");
        subLogo.setFont(Font.font("System", FontWeight.BOLD, 9));
        subLogo.setTextFill(Color.web("#38bdf8"));

        VBox brandBox = new VBox(2, logo, subLogo);
        brandBox.setPadding(new Insets(0, 0, 10, 4));

        // Navigation Buttons
        btnOverview = createNavBtn("Overview");
        btnUsers = createNavBtn("Users & roles");
        btnListings = createNavBtn("Listings approval");
        btnBookings = createNavBtn("Bookings & payments");
        btnAnalytics = createNavBtn("Platform analytics");
        btnSupport = createNavBtn("Support requests");

        // -------------------------------------------------------------
        // 🔥 येथे आपण सर्व ५ पेजेसना कॉल (Connect) केले आहे!
        // -------------------------------------------------------------
        btnOverview.setOnAction(e -> showPage(new AdminDashbordView(), btnOverview));
        btnUsers.setOnAction(e -> showPage(new UsersAndRolesView(), btnUsers));
        btnListings.setOnAction(e -> showPage(new ListingsApprovalView(), btnListings));
        btnBookings.setOnAction(e -> showPage(new BookingsAndPaymentsView(), btnBookings));
        btnAnalytics.setOnAction(e -> showPage(new PlatformAnalyticsView(), btnAnalytics));
        btnSupport.setOnAction(e -> showPage(new SupportRequestsView(), btnSupport));

        VBox navBox = new VBox(4, btnOverview, btnUsers, btnListings, btnBookings, btnAnalytics, btnSupport);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Platform Health Status Card
        VBox healthCard = new VBox(4);
        healthCard.setPadding(new Insets(10));
        healthCard.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8;");

        Label healthTag = new Label("PLATFORM HEALTH");
        healthTag.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 9px; -fx-font-weight: bold;");

        Label healthVal = new Label("98.4%");
        healthVal.setFont(Font.font("System", FontWeight.BOLD, 18));
        healthVal.setTextFill(Color.web("#22c55e"));

        Label healthSub = new Label("Slot sync uptime, last 30 days");
        healthSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 9px;");

        healthCard.getChildren().addAll(healthTag, healthVal, healthSub);

        sidebar.getChildren().addAll(brandBox, navBox, spacer, healthCard);
        return sidebar;
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(12);
        topBar.setPadding(new Insets(12, 20, 12, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-border-width: 0 0 1 0;");

        TextField search = new TextField();
        search.setPromptText("Search users, venues, booking IDs…");
        search.setPrefWidth(320);
        search.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 6 10; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label avatar = new Label("MK");
        avatar.setStyle("-fx-background-color: #0d1117; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 8; -fx-background-radius: 20; -fx-font-size: 11px;");

        VBox userDetail = new VBox(0);
        Label userName = new Label("Meera Kulkarni");
        userName.setFont(Font.font("System", FontWeight.BOLD, 11));
        Label userRole = new Label("Super admin");
        userRole.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");
        userDetail.getChildren().addAll(userName, userRole);

        HBox userBox = new HBox(8, avatar, userDetail);
        userBox.setAlignment(Pos.CENTER_LEFT);

        topBar.getChildren().addAll(search, spacer, userBox);
        return topBar;
    }

    private Button createNavBtn(String title) {
        Button btn = new Button(title);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("System", FontWeight.MEDIUM, 11));
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #8b949e; -fx-padding: 8 10;");
        return btn;
    }

    // --- Dynamic Page Switcher ---
    public void showPage(Node pageContent, Button activeBtn) {
        // Reset all buttons style
        for (Button btn : new Button[]{btnOverview, btnUsers, btnListings, btnBookings, btnAnalytics}) {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #8b949e; -fx-padding: 8 10;");
        }
        
        // Active Button Highlight
        if (activeBtn != null) {
            activeBtn.setStyle("-fx-background-color: #161b22; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 8 10;");
        }

        // Put screen content into ScrollPane
        ScrollPane scrollPane = new ScrollPane(pageContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        // Display in Center
        this.setCenter(scrollPane);
    }
}