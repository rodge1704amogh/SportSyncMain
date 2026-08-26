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

public class BookingsAndPaymentsView extends VBox {

    public BookingsAndPaymentsView() {
        this.setSpacing(14);
        this.setPadding(new Insets(16, 20, 16, 20));
        this.setStyle("-fx-background-color: #0d1117;");

        // 1. Header Section
        HBox header = buildHeaderSection();

        // 2. 4 Key Metrics Cards
        GridPane metricsGrid = buildMetricsGrid();

        // 3. Main Booking Ledger Table Card
        VBox ledgerCard = buildBookingLedgerCard();

        // 4. Bottom Split: Payout Batches (Left) + Refund Policy (Right)
        HBox bottomSplit = new HBox(16);
        VBox payoutCard = buildPayoutBatchesCard();
        VBox refundPolicyCard = buildRefundPolicyCard();

        HBox.setHgrow(payoutCard, Priority.ALWAYS);
        bottomSplit.getChildren().addAll(payoutCard, refundPolicyCard);

        this.getChildren().addAll(header, metricsGrid, ledgerCard, bottomSplit);
    }

    // --- 1. HEADER SECTION ---
    private HBox buildHeaderSection() {
        HBox section = new HBox();
        section.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label tag = new Label("MONEY");
        tag.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label title = new Label("Bookings & payments");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label desc = new Label("Ledger of slots sold across venues and coaches, with refund, dispute and payout controls in one place.");
        desc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");

        titleBox.getChildren().addAll(tag, title, desc);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button syncBtn = new Button("Sync gateway");
        syncBtn.setStyle("-fx-background-color: #161b22; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button payoutBtn = new Button("Release payouts");
        payoutBtn.setStyle("-fx-background-color: #0d1117; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox actions = new HBox(8, syncBtn, payoutBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        section.getChildren().addAll(titleBox, spacer, actions);
        return section;
    }

    // --- 2. METRICS GRID ---
    private GridPane buildMetricsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(createMetricCard("BOOKINGS TODAY", "1,284", "+8.2% vs yesterday", "#16a34a"), 0, 0);
        grid.add(createMetricCard("COLLECTED TODAY", "₹7,42,500", "94% success gateway", "#16a34a"), 1, 0);
        grid.add(createMetricCard("REFUNDS (7 D)", "₹38,400", "26 bookings", "#64748b"), 2, 0);
        grid.add(createMetricCard("OPEN DISPUTES", "3", "₹2,300 held", "#dc2626"), 3, 0);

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

    // --- 3. BOOKING LEDGER CARD & TABLE ---
    private VBox buildBookingLedgerCard() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        HBox lHeader = new HBox();
        VBox lTitles = new VBox(2);
        Label lTitle = new Label("Booking ledger");
        lTitle.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label lSub = new Label("Latest transactions across all venues");
        lSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");
        lTitles.getChildren().addAll(lTitle, lSub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Status Tabs
        HBox tabs = new HBox(4,
            createFilterTab("All", true),
            createFilterTab("Paid", false),
            createFilterTab("Refunded", false),
            createFilterTab("Pending", false),
            createFilterTab("Disputed", false)
        );

        lHeader.getChildren().addAll(lTitles, sp, tabs);

        // Table
        TableView<BookingLedgerRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-control-inner-background: #161b22; -fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10;");
        table.setPrefHeight(210);

        TableColumn<BookingLedgerRow, String> colBook = new TableColumn<>("BOOKING");
        colBook.setCellValueFactory(new PropertyValueFactory<>("booking"));

        TableColumn<BookingLedgerRow, String> colPlayer = new TableColumn<>("PLAYER");
        colPlayer.setCellValueFactory(new PropertyValueFactory<>("player"));

        TableColumn<BookingLedgerRow, String> colVenue = new TableColumn<>("VENUE");
        colVenue.setCellValueFactory(new PropertyValueFactory<>("venue"));

        TableColumn<BookingLedgerRow, String> colSport = new TableColumn<>("SPORT");
        colSport.setCellValueFactory(new PropertyValueFactory<>("sport"));

        TableColumn<BookingLedgerRow, String> colSlot = new TableColumn<>("SLOT");
        colSlot.setCellValueFactory(new PropertyValueFactory<>("slot"));

        TableColumn<BookingLedgerRow, String> colAmount = new TableColumn<>("AMOUNT");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<BookingLedgerRow, String> colPayout = new TableColumn<>("PARTNER PAYOUT");
        colPayout.setCellValueFactory(new PropertyValueFactory<>("payout"));

        TableColumn<BookingLedgerRow, String> colMethod = new TableColumn<>("METHOD");
        colMethod.setCellValueFactory(new PropertyValueFactory<>("method"));

        TableColumn<BookingLedgerRow, String> colStatus = new TableColumn<>("STATUS");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(colBook, colPlayer, colVenue, colSport, colSlot, colAmount, colPayout, colMethod, colStatus);

        ObservableList<BookingLedgerRow> data = FXCollections.observableArrayList(
            new BookingLedgerRow("SS-8241KD", "Aarav Shinde", "Turf Arena Baner", "Football", "14 Aug, 7:00 PM", "₹1,800", "₹1,530", "UPI", "Paid"),
            new BookingLedgerRow("SS-8107PB", "Priya Nair", "SmashPoint Badminton", "Badminton", "14 Aug, 6:00 AM", "₹800", "₹680", "Card", "Paid"),
            new BookingLedgerRow("SS-7719CR", "Siddharth Rao", "Greenfield Cricket Hub", "Cricket", "13 Aug, 8:00 PM", "₹2,400", "₹0", "UPI", "Refunded"),
            new BookingLedgerRow("SS-7602PS", "Kabir Sheth", "LevelUp Gaming Wakad", "PS5", "13 Aug, 10:00 PM", "₹500", "₹425", "Wallet", "Disputed"),
            new BookingLedgerRow("SS-7588TN", "Ishita Bose", "Rooftop Rally Courts", "Tennis", "12 Aug, 5:30 PM", "₹1,400", "₹1,190", "Card", "Paid"),
            new BookingLedgerRow("SS-7501SW", "Manav Gupta", "AquaOne Kalyani Nagar", "Swimming", "12 Aug, 7:15 AM", "₹600", "₹510", "Netbanking", "Pending"),
            new BookingLedgerRow("SS-7466PK", "Riya Menon", "Playzone Magarpatta", "Pickleball", "11 Aug, 9:00 PM", "₹1,100", "₹935", "UPI", "Paid")
        );
        table.setItems(data);

        box.getChildren().addAll(lHeader, table);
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

    // --- 4. PAYOUT BATCHES CARD ---
    private VBox buildPayoutBatchesCard() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label pTitle = new Label("Payout batches");
        pTitle.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label pSub = new Label("Weekly settlement to venue partners and coaches");
        pSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        TableView<PayoutBatchRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-control-inner-background: #161b22; -fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10;");
        table.setPrefHeight(150);

        TableColumn<PayoutBatchRow, String> cBatch = new TableColumn<>("BATCH");
        cBatch.setCellValueFactory(new PropertyValueFactory<>("batch"));

        TableColumn<PayoutBatchRow, String> cParty = new TableColumn<>("PARTY");
        cParty.setCellValueFactory(new PropertyValueFactory<>("party"));

        TableColumn<PayoutBatchRow, String> cType = new TableColumn<>("TYPE");
        cType.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<PayoutBatchRow, String> cCycle = new TableColumn<>("CYCLE");
        cCycle.setCellValueFactory(new PropertyValueFactory<>("cycle"));

        TableColumn<PayoutBatchRow, String> cGross = new TableColumn<>("GROSS");
        cGross.setCellValueFactory(new PropertyValueFactory<>("gross"));

        TableColumn<PayoutBatchRow, String> cComm = new TableColumn<>("COMMISSION");
        cComm.setCellValueFactory(new PropertyValueFactory<>("commission"));

        TableColumn<PayoutBatchRow, String> cNet = new TableColumn<>("NET");
        cNet.setCellValueFactory(new PropertyValueFactory<>("net"));

        TableColumn<PayoutBatchRow, String> cStatus = new TableColumn<>("STATUS");
        cStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(cBatch, cParty, cType, cCycle, cGross, cComm, cNet, cStatus);

        ObservableList<PayoutBatchRow> data = FXCollections.observableArrayList(
            new PayoutBatchRow("PO-2201", "Arena Sports Pvt Ltd", "Venue partner", "01–07 Aug", "₹1,84,500", "₹27,675", "₹1,56,825", "Settled"),
            new PayoutBatchRow("PO-2202", "SmashPoint Courts", "Venue partner", "01–07 Aug", "₹96,200", "₹14,430", "₹81,770", "Processing"),
            new PayoutBatchRow("PO-2203", "Rohit Deshmukh", "Coach", "01–07 Aug", "₹43,200", "₹6,480", "₹36,720", "Scheduled"),
            new PayoutBatchRow("PO-2204", "Playzone Arenas", "Venue partner", "01–07 Aug", "₹71,400", "₹10,710", "₹60,690", "Scheduled")
        );
        table.setItems(data);

        box.getChildren().addAll(pTitle, pSub, table);
        return box;
    }

    // --- 5. REFUND POLICY CARD ---
    private VBox buildRefundPolicyCard() {
        VBox box = new VBox(10);
        box.setPrefWidth(260);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        Label rTitle = new Label("Refund policy");
        rTitle.setFont(Font.font("System", FontWeight.BOLD, 13));

        Label rSub = new Label("Applied automatically at cancellation");
        rSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");

        VBox policyList = new VBox(8,
            createPolicyItem("> 6 hours before slot", "100% refund"),
            createPolicyItem("1–6 hours before slot", "60% refund"),
            createPolicyItem("< 1 hour before slot", "No refund"),
            createPolicyItem("Venue-side cancellation", "100% + ₹100 credit")
        );

        box.getChildren().addAll(rTitle, rSub, policyList);
        return box;
    }

    private VBox createPolicyItem(String condition, String rule) {
        VBox item = new VBox(2);
        item.setPadding(new Insets(6, 8, 6, 8));
        item.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 6; -fx-border-color: #f1f5f9;");

        Label cond = new Label(condition);
        cond.setStyle("-fx-text-fill: #475569; -fx-font-size: 10px;");

        Label r = new Label(rule);
        r.setFont(Font.font("System", FontWeight.BOLD, 11));
        r.setTextFill(Color.web("#0f172a"));

        item.getChildren().addAll(cond, r);
        return item;
    }

    // --- TABLE MODEL CLASSES ---
    public static class BookingLedgerRow {
        private final String booking;
        private final String player;
        private final String venue;
        private final String sport;
        private final String slot;
        private final String amount;
        private final String payout;
        private final String method;
        private final String status;

        public BookingLedgerRow(String booking, String player, String venue, String sport, String slot, String amount, String payout, String method, String status) {
            this.booking = booking;
            this.player = player;
            this.venue = venue;
            this.sport = sport;
            this.slot = slot;
            this.amount = amount;
            this.payout = payout;
            this.method = method;
            this.status = status;
        }

        public String getBooking() { return booking; }
        public String getPlayer() { return player; }
        public String getVenue() { return venue; }
        public String getSport() { return sport; }
        public String getSlot() { return slot; }
        public String getAmount() { return amount; }
        public String getPayout() { return payout; }
        public String getMethod() { return method; }
        public String getStatus() { return status; }
    }

    public static class PayoutBatchRow {
        private final String batch;
        private final String party;
        private final String type;
        private final String cycle;
        private final String gross;
        private final String commission;
        private final String net;
        private final String status;

        public PayoutBatchRow(String batch, String party, String type, String cycle, String gross, String commission, String net, String status) {
            this.batch = batch;
            this.party = party;
            this.type = type;
            this.cycle = cycle;
            this.gross = gross;
            this.commission = commission;
            this.net = net;
            this.status = status;
        }

        public String getBatch() { return batch; }
        public String getParty() { return party; }
        public String getType() { return type; }
        public String getCycle() { return cycle; }
        public String getGross() { return gross; }
        public String getCommission() { return commission; }
        public String getNet() { return net; }
        public String getStatus() { return status; }
    }
}