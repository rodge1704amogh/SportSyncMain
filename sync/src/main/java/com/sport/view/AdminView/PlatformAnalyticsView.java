package com.sport.view.AdminView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlatformAnalyticsView extends VBox {

    public PlatformAnalyticsView() {
        this.setSpacing(14);
        this.setPadding(new Insets(16, 20, 16, 20));
        this.setStyle("-fx-background-color: #0d1117;");

        // 1. Header Section
        HBox header = buildHeaderSection();

        // 2. 4 Key Metrics Cards
        GridPane metricsGrid = buildMetricsGrid();

        // 3. Charts Split: GMV Bar Chart (Left) + Sports Pie Chart (Right)
        HBox chartsSplit = new HBox(16);
        VBox barChartCard = buildBarChartCard();
        VBox pieChartCard = buildPieChartCard();
        
        HBox.setHgrow(barChartCard, Priority.ALWAYS);
        chartsSplit.getChildren().addAll(barChartCard, pieChartCard);

        // 4. Bottom Split: Top Performing Venues Table (Left) + City Expansion (Right)
        HBox bottomSplit = new HBox(16);
        VBox topVenuesCard = buildTopVenuesCard();
        VBox cityCard = buildCityExpansionCard();

        HBox.setHgrow(topVenuesCard, Priority.ALWAYS);
        bottomSplit.getChildren().addAll(topVenuesCard, cityCard);

        this.getChildren().addAll(header, metricsGrid, chartsSplit, bottomSplit);
    }

    // --- 1. HEADER SECTION ---
    private HBox buildHeaderSection() {
        HBox section = new HBox();
        section.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label tag = new Label("INSIGHTS");
        tag.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label title = new Label("Platform analytics");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label desc = new Label("How SportSync is growing — money in, sports played, venues performing and which city should open next.");
        desc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");

        titleBox.getChildren().addAll(tag, title, desc);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button durationBtn = new Button("Last 6 months");
        durationBtn.setStyle("-fx-background-color: #161b22; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button exportBtn = new Button("Export board deck");
        exportBtn.setStyle("-fx-background-color: #0d1117; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox actions = new HBox(8, durationBtn, exportBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        section.getChildren().addAll(titleBox, spacer, actions);
        return section;
    }

    // --- 2. METRICS GRID ---
    private GridPane buildMetricsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(createMetricCard("GMV (6 MONTHS)", "₹1,66,30,000", "+115% Mar → Aug", "#16a34a"), 0, 0);
        grid.add(createMetricCard("TAKE RATE", "15.0%", "blended commission", "#64748b"), 1, 0);
        grid.add(createMetricCard("REPEAT RATE", "62%", "+5 pts players booking 2x+", "#16a34a"), 2, 0);
        grid.add(createMetricCard("SLOT FILL RATE", "74%", "+3 pts peak hours 91%", "#16a34a"), 3, 0);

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

    // --- 3. BAR CHART CARD (GMV & COMMISSION) ---
    private VBox buildBarChartCard() {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label title = new Label("GMV & commission");
        title.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sub = new Label("Monthly gross bookings value vs SportSync revenue");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount (in Lakhs)");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setPrefHeight(200);
        barChart.setLegendVisible(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Mar", 12));
        series.getData().add(new XYChart.Data<>("Apr", 18));
        series.getData().add(new XYChart.Data<>("May", 22));
        series.getData().add(new XYChart.Data<>("Jun", 28));
        series.getData().add(new XYChart.Data<>("Jul", 34));
        series.getData().add(new XYChart.Data<>("Aug", 39.2));

        barChart.getData().add(series);

        card.getChildren().addAll(title, sub, barChart);
        return card;
    }

    // --- 4. PIE CHART CARD (BOOKINGS BY SPORT) ---
    private VBox buildPieChartCard() {
        VBox card = new VBox(8);
        card.setPrefWidth(320);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label title = new Label("Bookings by sport");
        title.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sub = new Label("Last 90 days");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
            new PieChart.Data("Cricket", 14000),
            new PieChart.Data("Badminton", 10500),
            new PieChart.Data("Football", 7000),
            new PieChart.Data("Pickleball", 3500),
            new PieChart.Data("PS5", 2000),
            new PieChart.Data("Swimming", 1200)
        );

        PieChart pieChart = new PieChart(pieData);
        pieChart.setPrefHeight(200);
        pieChart.setLegendVisible(true);

        card.getChildren().addAll(title, sub, pieChart);
        return card;
    }

    // --- 5. TOP PERFORMING VENUES TABLE CARD ---
    private VBox buildTopVenuesCard() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label title = new Label("Top performing venues");
        title.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sub = new Label("By commission contributed");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        TableView<VenuePerfRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-control-inner-background: #161b22; -fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10;");
        table.setPrefHeight(180);

        TableColumn<VenuePerfRow, String> cVenue = new TableColumn<>("VENUE");
        cVenue.setCellValueFactory(new PropertyValueFactory<>("venue"));

        TableColumn<VenuePerfRow, String> cArea = new TableColumn<>("AREA");
        cArea.setCellValueFactory(new PropertyValueFactory<>("area"));

        TableColumn<VenuePerfRow, String> cBookings = new TableColumn<>("BOOKINGS");
        cBookings.setCellValueFactory(new PropertyValueFactory<>("bookings"));

        TableColumn<VenuePerfRow, String> cGmv = new TableColumn<>("GMV");
        cGmv.setCellValueFactory(new PropertyValueFactory<>("gmv"));

        TableColumn<VenuePerfRow, String> cFill = new TableColumn<>("FILL RATE");
        cFill.setCellValueFactory(new PropertyValueFactory<>("fillRate"));

        TableColumn<VenuePerfRow, String> cRating = new TableColumn<>("RATING");
        cRating.setCellValueFactory(new PropertyValueFactory<>("rating"));

        table.getColumns().addAll(cVenue, cArea, cBookings, cGmv, cFill, cRating);

        ObservableList<VenuePerfRow> data = FXCollections.observableArrayList(
            new VenuePerfRow("Turf Arena Baner", "Baner", "812", "₹7,31,000", "89%", "★ 4.8"),
            new VenuePerfRow("SmashPoint Badminton", "Kothrud", "694", "₹2,78,000", "81%", "★ 4.7"),
            new VenuePerfRow("Greenfield Cricket Hub", "Hinjawadi", "431", "₹5,17,000", "72%", "★ 4.6"),
            new VenuePerfRow("Rooftop Rally Courts", "Viman Nagar", "388", "₹2,71,000", "68%", "★ 4.9"),
            new VenuePerfRow("Playzone Magarpatta", "Magarpatta", "352", "₹1,93,000", "64%", "★ 4.5")
        );
        table.setItems(data);

        box.getChildren().addAll(title, sub, table);
        return box;
    }

    // --- 6. CITY EXPANSION CARD ---
    private VBox buildCityExpansionCard() {
        VBox box = new VBox(10);
        box.setPrefWidth(260);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label title = new Label("City expansion");
        title.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sub = new Label("Supply readiness vs Pune baseline");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        VBox cityList = new VBox(8,
            createCityItem("Pune", "230 venues", "#0f172a"),
            createCityItem("Mumbai", "92 venues", "#38bdf8"),
            createCityItem("Nashik", "46 venues", "#64748b"),
            createCityItem("Nagpur", "38 venues", "#94a3b8")
        );

        box.getChildren().addAll(title, sub, cityList);
        return box;
    }

    private HBox createCityItem(String city, String count, String colorHex) {
        HBox item = new HBox(8);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(8));
        item.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 6; -fx-border-color: #f1f5f9;");

        Label lCity = new Label(city);
        lCity.setFont(Font.font("System", FontWeight.BOLD, 11));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label lCount = new Label(count);
        lCount.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");

        item.getChildren().addAll(lCity, sp, lCount);
        return item;
    }

    // --- TABLE MODEL CLASS ---
    public static class VenuePerfRow {
        private final String venue;
        private final String area;
        private final String bookings;
        private final String gmv;
        private final String fillRate;
        private final String rating;

        public VenuePerfRow(String venue, String area, String bookings, String gmv, String fillRate, String rating) {
            this.venue = venue;
            this.area = area;
            this.bookings = bookings;
            this.gmv = gmv;
            this.fillRate = fillRate;
            this.rating = rating;
        }

        public String getVenue() { return venue; }
        public String getArea() { return area; }
        public String getBookings() { return bookings; }
        public String getGmv() { return gmv; }
        public String getFillRate() { return fillRate; }
        public String getRating() { return rating; }
    }
}