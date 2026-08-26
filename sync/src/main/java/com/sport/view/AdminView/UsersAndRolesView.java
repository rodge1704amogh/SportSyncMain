package com.sport.view.AdminView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class UsersAndRolesView extends BorderPane {

    public UsersAndRolesView() {
        // Main Container Style
        this.setStyle("-fx-background-color: #0d1117;");

        // 1. Sidebar (Dark Theme)
        VBox sidebar = buildSidebar();
        this.setLeft(sidebar);

        // 2. Main Workspace
        VBox mainContent = new VBox(14);
        mainContent.setPadding(new Insets(16, 20, 16, 20));

        // Top Navigation Bar
        HBox topBar = buildTopBar();

        // Header Section (Title + Action Buttons)
        HBox headerSection = buildHeaderSection();

        // 4 Stat Cards
        GridPane metricsGrid = buildMetricsGrid();

        // Body Split: Directory Table (Left) + Role Permissions Card (Right)
        HBox bodySplit = new HBox(16);
        VBox tableCard = buildDirectoryCard();
        VBox permissionsCard = buildPermissionsCard();

        HBox.setHgrow(tableCard, Priority.ALWAYS);
        bodySplit.getChildren().addAll(tableCard, permissionsCard);

        // Footer
        Label footer = new Label("© 2026 SportSync Technologies Pvt. Ltd. — Internal admin console. Sample data.");
        footer.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        mainContent.getChildren().addAll(topBar, headerSection, metricsGrid, bodySplit, footer);

        // ScrollPane for 14-inch Laptop Display
        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        this.setCenter(scrollPane);
    }

    // --- 1. SIDEBAR ---
    private VBox buildSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(16, 12, 16, 12));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #0d1117;");

        Label logo = new Label("SportSync");
        logo.setFont(Font.font("System", FontWeight.BOLD, 18));
        logo.setTextFill(Color.WHITE);

        Label subLogo = new Label("ADMIN CONSOLE");
        subLogo.setFont(Font.font("System", FontWeight.BOLD, 9));
        subLogo.setTextFill(Color.web("#38bdf8"));

        VBox brandBox = new VBox(2, logo, subLogo);
        brandBox.setPadding(new Insets(0, 0, 10, 4));

        VBox navBox = new VBox(4,
            createNavBtn("Overview", false),
            createNavBtn("Users & roles", true),
            createNavBtn("Listings approval", false),
            createNavBtn("Bookings & payments", false),
            createNavBtn("Platform analytics", false)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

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

    private Button createNavBtn(String title, boolean active) {
        Button btn = new Button(title);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("System", FontWeight.MEDIUM, 11));
        if (active) {
            btn.setStyle("-fx-background-color: #161b22; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 8 10;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #8b949e; -fx-padding: 8 10;");
        }
        return btn;
    }

    // --- 2. TOP BAR ---
    private HBox buildTopBar() {
        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("Search users, venues, booking IDs…");
        search.setPrefWidth(300);
        search.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 6 10; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label avatar = new Label("MK");
        avatar.setStyle("-fx-background-color: #21262d; -fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-padding: 6 8; -fx-background-radius: 20; -fx-font-size: 11px;");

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

    // --- 3. HEADER SECTION ---
    private HBox buildHeaderSection() {
        HBox section = new HBox();
        section.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label tag = new Label("PEOPLE");
        tag.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label title = new Label("Users & roles");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label desc = new Label("Every player, coach, venue partner and admin on SportSync. Roles are assigned server-side — suspensions take effect on the next booking attempt.");
        desc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");

        titleBox.getChildren().addAll(tag, title, desc);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button importBtn = new Button("Import CSV");
        importBtn.setStyle("-fx-background-color: #161b22; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button inviteBtn = new Button("Invite admin");
        inviteBtn.setStyle("-fx-background-color: #0d1117; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox actions = new HBox(8, importBtn, inviteBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        section.getChildren().addAll(titleBox, spacer, actions);
        return section;
    }

    // --- 4. METRICS GRID ---
    private GridPane buildMetricsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(createMetricCard("PLAYERS", "47,106", "+2,041 last 30 days", "#16a34a"), 0, 0);
        grid.add(createMetricCard("COACHES", "126", "4 pending verification", "#d97706"), 1, 0);
        grid.add(createMetricCard("VENUE PARTNERS", "212", "2 pending KYC", "#d97706"), 2, 0);
        grid.add(createMetricCard("SUSPENDED", "38", "fraud & no-shows", "#dc2626"), 3, 0);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            grid.getColumnConstraints().add(col);
        }

        return grid;
    }

    private VBox createMetricCard(String title, String value, String sub, String subColorHex) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label v = new Label(value);
        v.setFont(Font.font("System", FontWeight.BOLD, 18));

        Label s = new Label(sub);
        s.setStyle("-fx-text-fill: " + subColorHex + "; -fx-font-size: 10px; -fx-font-weight: bold;");

        card.getChildren().addAll(t, v, s);
        return card;
    }

    // --- 5. DIRECTORY CARD (TABLE + TABS) ---
    private VBox buildDirectoryCard() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        HBox dHeader = new HBox();
        VBox dTitles = new VBox(2);
        Label dTitle = new Label("Directory");
        dTitle.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label dSub = new Label("10 of 48,210 accounts");
        dSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");
        dTitles.getChildren().addAll(dTitle, dSub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Filter Tabs
        HBox tabs = new HBox(4,
            createFilterTab("All", true),
            createFilterTab("Players", false),
            createFilterTab("Coaches", false),
            createFilterTab("Partners", false),
            createFilterTab("Admins", false)
        );

        dHeader.getChildren().addAll(dTitles, sp, tabs);

        // Users Directory Table
        TableView<UserRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-control-inner-background: #161b22; -fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10;");
        table.setPrefHeight(280);

        TableColumn<UserRow, String> colUser = new TableColumn<>("USER");
        colUser.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<UserRow, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<UserRow, String> colRole = new TableColumn<>("ROLE");
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        TableColumn<UserRow, String> colCity = new TableColumn<>("CITY");
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));

        TableColumn<UserRow, String> colJoined = new TableColumn<>("JOINED");
        colJoined.setCellValueFactory(new PropertyValueFactory<>("joined"));

        TableColumn<UserRow, String> colBookings = new TableColumn<>("BOOKINGS");
        colBookings.setCellValueFactory(new PropertyValueFactory<>("bookings"));

        TableColumn<UserRow, String> colStatus = new TableColumn<>("STATUS");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(colUser, colId, colRole, colCity, colJoined, colBookings, colStatus);

        ObservableList<UserRow> data = FXCollections.observableArrayList(
            new UserRow("Aarav Shinde", "USR-1041", "Player", "Baner, Pune", "12 Jan 2026", "34", "Active"),
            new UserRow("Rohit Deshmukh", "USR-1042", "Coach", "Baner, Pune", "04 Feb 2026", "128", "Active"),
            new UserRow("Turf Arena Baner", "USR-1043", "Partner", "Baner, Pune", "18 Nov 2025", "812", "Active"),
            new UserRow("Aisha Khan", "USR-1044", "Coach", "Kothrud, Pune", "09 Aug 2026", "0", "Pending Verify"),
            new UserRow("Neha Joshi", "USR-1045", "Coach", "Viman Nagar, Pune", "22 Mar 2026", "61", "Active"),
            new UserRow("LevelUp Gaming Wakad", "USR-1046", "Partner", "Wakad, Pune", "11 Aug 2026", "0", "Pending Verify"),
            new UserRow("Siddharth Rao", "USR-1047", "Player", "NIBM, Pune", "27 Apr 2026", "7", "Suspended"),
            new UserRow("Priya Nair", "USR-1048", "Player", "Kalyani Nagar, Pune", "02 Jun 2026", "19", "Active"),
            new UserRow("Vikram Patil", "USR-1049", "Coach", "Hinjawadi, Pune", "15 Dec 2025", "152", "Active"),
            new UserRow("Meera Kulkarni", "USR-1050", "Admin", "Pune HQ", "01 Oct 2025", "0", "Active")
        );
        table.setItems(data);

        box.getChildren().addAll(dHeader, table);
        return box;
    }

    private Button createFilterTab(String text, boolean active) {
        Button btn = new Button(text);
        btn.setFont(Font.font("System", FontWeight.BOLD, 10));
        if (active) {
            btn.setStyle("-fx-background-color: #0d1117; -fx-text-fill: white; -fx-padding: 4 10; -fx-background-radius: 4;");
        } else {
            btn.setStyle("-fx-background-color: #161b22; -fx-text-fill: #475569; -fx-padding: 4 10; -fx-background-radius: 4;");
        }
        return btn;
    }

    // --- 6. ROLE PERMISSIONS CARD ---
    private VBox buildPermissionsCard() {
        VBox box = new VBox(12);
        box.setPrefWidth(260);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label pTitle = new Label("Role permissions");
        pTitle.setFont(Font.font("System", FontWeight.BOLD, 13));

        Label pSub = new Label("What each role can do on SportSync");
        pSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        VBox list = new VBox(10,
            createRolePermissionGroup("Player", new String[]{"Book slots", "Join tournaments", "Book coaches"}),
            createRolePermissionGroup("Coach", new String[]{"Manage sessions", "Set availability", "View earnings"}),
            createRolePermissionGroup("Partner", new String[]{"List venues", "Manage slots & pricing", "View revenue"}),
            createRolePermissionGroup("Admin", new String[]{"Approve listings", "Refund & payout", "Assign roles"})
        );

        box.getChildren().addAll(pTitle, pSub, list);
        return box;
    }

    private VBox createRolePermissionGroup(String roleName, String[] permissions) {
        VBox group = new VBox(4);
        group.setPadding(new Insets(8));
        group.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 6; -fx-border-color: #f1f5f9;");

        Label rLabel = new Label(roleName);
        rLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        rLabel.setTextFill(Color.web("#0f172a"));

        VBox itemsBox = new VBox(2);
        for (String perm : permissions) {
            Label item = new Label("• " + perm);
            item.setStyle("-fx-text-fill: #475569; -fx-font-size: 10px;");
            itemsBox.getChildren().add(item);
        }

        group.getChildren().addAll(rLabel, itemsBox);
        return group;
    }

    // --- TABLE MODEL CLASS ---
    public static class UserRow {
        private final String name;
        private final String id;
        private final String role;
        private final String city;
        private final String joined;
        private final String bookings;
        private final String status;

        public UserRow(String name, String id, String role, String city, String joined, String bookings, String status) {
            this.name = name;
            this.id = id;
            this.role = role;
            this.city = city;
            this.joined = joined;
            this.bookings = bookings;
            this.status = status;
        }

        public String getName() { return name; }
        public String getId() { return id; }
        public String getRole() { return role; }
        public String getCity() { return city; }
        public String getJoined() { return joined; }
        public String getBookings() { return bookings; }
        public String getStatus() { return status; }
    }
}