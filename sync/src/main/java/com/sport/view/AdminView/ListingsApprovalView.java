package com.sport.view.AdminView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ListingsApprovalView extends VBox {

    public ListingsApprovalView() {
        this.setSpacing(14);
        this.setPadding(new Insets(16, 20, 16, 20));
        this.setStyle("-fx-background-color: #0d1117;");

        // Header Section
        HBox header = buildHeaderSection();

        // 4 Stat Cards
        GridPane metricsGrid = buildMetricsGrid();

        // Pending Approval Cards Section (LevelUp Gaming & The Pitch NIBM)
        Label pendingTitle = new Label("Pending Review Queue");
        pendingTitle.setFont(Font.font("System", FontWeight.BOLD, 13));

        HBox pendingCardsBox = new HBox(12,
            createPendingVenueCard("VEN-3301", "LevelUp Gaming Wakad", "Wakad, Pune • LevelUp Sports LLP", "6", "₹250/hr", "11 Aug 2026", "PS5, 8 Ball Pool", "GST + Fire NOC"),
            createPendingVenueCard("VEN-3302", "The Pitch NIBM", "NIBM, Pune • Pitch Ventures", "3", "₹1,100/hr", "10 Aug 2026", "Football, Cricket", "GST pending")
        );

        // Marketplace Inventory Table
        VBox tableCard = buildInventoryTableCard();

        this.getChildren().addAll(header, metricsGrid, pendingTitle, pendingCardsBox, tableCard);
    }

    private HBox buildHeaderSection() {
        HBox section = new HBox();
        section.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label tag = new Label("SUPPLY");
        tag.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label title = new Label("Venues & listings approval");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label desc = new Label("Approve new facilities, keep documents current and pull flagged venues off the marketplace before players notice.");
        desc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");

        titleBox.getChildren().addAll(tag, title, desc);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button downloadBtn = new Button("Download queue");
        downloadBtn.setStyle("-fx-background-color: #161b22; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button bulkBtn = new Button("Bulk approve verified");
        bulkBtn.setStyle("-fx-background-color: #0d1117; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox actions = new HBox(8, downloadBtn, bulkBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        section.getChildren().addAll(titleBox, spacer, actions);
        return section;
    }

    private GridPane buildMetricsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(createMetricCard("LIVE LISTINGS", "230", "+18 this month", "#16a34a"), 0, 0);
        grid.add(createMetricCard("PENDING REVIEW", "2", "avg 6h wait", "#d97706"), 1, 0);
        grid.add(createMetricCard("FLAGGED", "1", "hygiene complaints", "#dc2626"), 2, 0);
        grid.add(createMetricCard("REJECTED (30D)", "4", "safety / documents", "#64748b"), 3, 0);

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

    private VBox createPendingVenueCard(String code, String name, String sub, String courts, String price, String date, String sports, String docs) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        HBox top = new HBox();
        Label codeL = new Label(code);
        codeL.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label statusL = new Label("Pending");
        statusL.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #d97706; -fx-font-size: 9px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 4;");
        top.getChildren().addAll(codeL, sp, statusL);

        Label nameL = new Label(name);
        nameL.setFont(Font.font("System", FontWeight.BOLD, 14));

        Label subL = new Label(sub);
        subL.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        HBox info = new HBox(16);
        info.getChildren().addAll(
            new Label("Courts: " + courts),
            new Label("Price: " + price),
            new Label("Submitted: " + date)
        );
        info.setStyle("-fx-font-size: 10px; -fx-text-fill: #c9d1d9;");

        Label sportsL = new Label("Sports: " + sports + "  |  Docs: " + docs);
        sportsL.setStyle("-fx-font-size: 10px; -fx-text-fill: #475569;");

        HBox btns = new HBox(8);
        Button approve = new Button("Approve listing");
        approve.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 4;");
        
        Button reject = new Button("Reject");
        reject.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #dc2626; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 4;");

        Button req = new Button("Request info");
        req.setStyle("-fx-background-color: #161b22; -fx-text-fill: #475569; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 4;");

        btns.getChildren().addAll(approve, reject, req);

        card.getChildren().addAll(top, nameL, subL, info, sportsL, btns);
        return card;
    }

    private VBox buildInventoryTableCard() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label t = new Label("All listings");
        t.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sub = new Label("Marketplace inventory across Pune");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        TableView<VenueRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-control-inner-background: #161b22; -fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10;");
        table.setPrefHeight(220);

        TableColumn<VenueRow, String> cVenue = new TableColumn<>("VENUE");
        cVenue.setCellValueFactory(new PropertyValueFactory<>("venue"));

        TableColumn<VenueRow, String> cPartner = new TableColumn<>("PARTNER");
        cPartner.setCellValueFactory(new PropertyValueFactory<>("partner"));

        TableColumn<VenueRow, String> cArea = new TableColumn<>("AREA");
        cArea.setCellValueFactory(new PropertyValueFactory<>("area"));

        TableColumn<VenueRow, String> cSports = new TableColumn<>("SPORTS");
        cSports.setCellValueFactory(new PropertyValueFactory<>("sports"));

        TableColumn<VenueRow, String> cCourts = new TableColumn<>("COURTS");
        cCourts.setCellValueFactory(new PropertyValueFactory<>("courts"));

        TableColumn<VenueRow, String> cPrice = new TableColumn<>("PRICE");
        cPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<VenueRow, String> cStatus = new TableColumn<>("STATUS");
        cStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(cVenue, cPartner, cArea, cSports, cCourts, cPrice, cStatus);

        ObservableList<VenueRow> data = FXCollections.observableArrayList(
            new VenueRow("LevelUp Gaming Wakad", "LevelUp Sports LLP", "Wakad", "PS5, 8 Ball Pool", "6", "₹250", "Pending Review"),
            new VenueRow("The Pitch NIBM", "Pitch Ventures", "NIBM", "Football, Cricket", "3", "₹1,100", "Pending Review"),
            new VenueRow("Turf Arena Baner", "Arena Sports Pvt Ltd", "Baner", "Football, Cricket", "4", "₹900", "Approved"),
            new VenueRow("SmashPoint Badminton", "SmashPoint Courts", "Kothrud", "Badminton, Pickleball", "8", "₹400", "Approved"),
            new VenueRow("AquaOne Kalyani Nagar", "AquaOne Clubs", "Kalyani Nagar", "Swimming", "2", "₹600", "Flagged"),
            new VenueRow("Playzone Magarpatta", "Playzone Arenas", "Magarpatta", "Badminton, Tennis", "5", "₹550", "Approved"),
            new VenueRow("Rooftop Rally Courts", "Rally Rooftop LLP", "Viman Nagar", "Tennis, Pickleball", "3", "₹700", "Rejected")
        );
        table.setItems(data);

        box.getChildren().addAll(t, sub, table);
        return box;
    }

    public static class VenueRow {
        private final String venue;
        private final String partner;
        private final String area;
        private final String sports;
        private final String courts;
        private final String price;
        private final String status;

        public VenueRow(String venue, String partner, String area, String sports, String courts, String price, String status) {
            this.venue = venue;
            this.partner = partner;
            this.area = area;
            this.sports = sports;
            this.courts = courts;
            this.price = price;
            this.status = status;
        }

        public String getVenue() { return venue; }
        public String getPartner() { return partner; }
        public String getArea() { return area; }
        public String getSports() { return sports; }
        public String getCourts() { return courts; }
        public String getPrice() { return price; }
        public String getStatus() { return status; }
    }
}