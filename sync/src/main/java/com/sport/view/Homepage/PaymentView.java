package com.sport.view.Homepage;



import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.PlayerView.PlayerBookingConfirmationView;
import com.sport.view.Shared.DemoState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PaymentView implements Runnable {
    private String existingBookingId;
    private String venueName;
    private String sport;
    private String bookingDate;
    private String timeSlot;
    private int durationHours;
    private int playerCount;
    private int amount;
    private String source;

    public PaymentView() {
        this(null, "Turf Arena Baner", "Football", "Sat, 29 Aug 2026", "7:00 PM - 8:00 PM", 1, 10, 1125, "DEFAULT");
    }

    public PaymentView(BookingModel booking) {
        this(
                booking.getBookingId(),
                booking.getVenueName(),
                booking.getSport(),
                booking.getBookingDate(),
                booking.getTimeSlot(),
                booking.getDurationHours(),
                booking.getPlayerCount(),
                booking.getAmount(),
                "EXISTING_BOOKING"
        );
    }

    public PaymentView(String venueName, String sport, String bookingDate, String timeSlot,
                       int durationHours, int playerCount, int amount, String source) {
        this(null, venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount, source);
    }

    private PaymentView(String existingBookingId, String venueName, String sport, String bookingDate,
                        String timeSlot, int durationHours, int playerCount, int amount, String source) {
        this.existingBookingId = existingBookingId;
        this.venueName = venueName;
        this.sport = sport;
        this.bookingDate = bookingDate;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.playerCount = playerCount;
        this.amount = amount;
        this.source = source;
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 50, 35, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = ghostButton("← Back to My Bookings");
        backBtn.setOnAction(e -> new BookingsView().run());
        topBar.getChildren().add(backBtn);

        Label title = new Label("Secure Checkout");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Demo payment gateway — no real money is charged.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        HBox main = new HBox(22);
        main.setAlignment(Pos.TOP_LEFT);

        VBox paymentCard = new VBox(15);
        paymentCard.setPrefWidth(560);
        paymentCard.setPadding(new Insets(24));
        paymentCard.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 14px; -fx-border-radius: 14px;");

        Label paymentTitle = new Label("Payment Method");
        paymentTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        paymentTitle.setStyle("-fx-text-fill: #c9d1d9;");

        ComboBox<String> methodCombo = new ComboBox<>();
        methodCombo.getItems().addAll("UPI", "Debit / Credit Card", "Wallet");
        methodCombo.setValue("UPI");
        styleInput(methodCombo);

        TextField upiField = inputField("demo@upi");
        TextField cardNameField = inputField("Aarav Sharma");
        TextField cardNumberField = inputField("4242 4242 4242 4242");

        Label message = new Label();
        message.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 13px;");

        Button payButton = primaryButton("Pay ₹" + amount + " • Confirm Booking");

        payButton.setOnAction(e -> {
            message.setText("");

            String method = methodCombo.getValue();
            if (method == null || method.trim().isEmpty()) {
                message.setText("Please select a payment method.");
                return;
            }

            if ("UPI".equals(method) && upiField.getText().trim().isEmpty()) {
                message.setText("Please enter your UPI ID.");
                return;
            }

            if ("Debit / Credit Card".equals(method)) {
                if (cardNameField.getText().trim().isEmpty() || cardNumberField.getText().trim().length() < 8) {
                    message.setText("Please enter valid card details.");
                    return;
                }
            }

            DemoState.paymentDone = true;

            BookingModel booking;
            if (existingBookingId != null) {
                booking = BookingController.markBookingPaid(existingBookingId);
                if (booking == null) {
                    booking = BookingController.createBooking(AppSession.getDisplayName(), AppSession.getEmail(), venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount);
                }
            } else {
                booking = BookingController.createBooking(AppSession.getDisplayName(), AppSession.getEmail(), venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount);
            }

            new PlayerBookingConfirmationView(booking).run();
        });

        paymentCard.getChildren().addAll(
                paymentTitle,
                smallLabel("Payment Method"), methodCombo,
                smallLabel("UPI ID"), upiField,
                smallLabel("Cardholder Name"), cardNameField,
                smallLabel("Card Number"), cardNumberField,
                message,
                payButton
        );

        VBox summaryCard = new VBox(12);
        summaryCard.setPrefWidth(420);
        summaryCard.setPadding(new Insets(24));
        summaryCard.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 14px; -fx-border-radius: 14px;");

        Label summaryTitle = new Label("Booking Summary");
        summaryTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        summaryTitle.setStyle("-fx-text-fill: #c9d1d9;");

        summaryCard.getChildren().addAll(
                summaryTitle,
                summaryRow("Venue", venueName),
                summaryRow("Sport", sport),
                summaryRow("Date", bookingDate),
                summaryRow("Slot", timeSlot),
                summaryRow("Duration", durationHours + " hour(s)"),
                summaryRow("Players", String.valueOf(playerCount)),
                totalRow("Total Payable", "₹" + amount)
        );

        main.getChildren().addAll(paymentCard, summaryCard);

        content.getChildren().addAll(topBar, title, subtitle, main);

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

    private Label smallLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-font-size: 13px;");
        return label;
    }

    private TextField inputField(String text) {
        TextField field = new TextField(text);
        styleInput(field);
        return field;
    }

    private void styleInput(Control control) {
        control.setPrefWidth(360);
        control.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 9 12;");
    }

    private HBox summaryRow(String key, String value) {
        HBox row = new HBox(12);
        Label k = new Label(key);
        k.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label v = new Label(value);
        v.setStyle("-fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-font-size: 13px;");
        v.setWrapText(true);

        row.getChildren().addAll(k, spacer, v);
        return row;
    }

    private HBox totalRow(String key, String value) {
        HBox row = summaryRow(key, value);
        row.setPadding(new Insets(14, 0, 0, 0));
        return row;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 11 24; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button ghostButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        return button;
    }
}
