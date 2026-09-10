// package com.sport.view.Homepage;

// import com.sport.controller.PlayerController.BookingController;
// import com.sport.model.PlayerModel.BookingModel;
// import com.sport.view.PlayerView.PlayerBookingConfirmationView;
// import com.sport.view.Shared.AppSession;
// import com.sport.view.Shared.AuthGuard;
// import com.sport.view.Shared.DemoState;
// import com.sport.controller.NotificationController.NotificationController;
// import com.sport.dao.PaymentDao.Razorpay;
// import javafx.application.Platform;

// import com.sport.view.Shared.PremiumUI;
// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// // import javafx.scene.control.Button;
// import javafx.scene.control.Label;
// import javafx.scene.control.TextField;
// import javafx.scene.control.ToggleButton;
// import javafx.scene.control.ToggleGroup;
// import javafx.scene.layout.BorderPane;
// import javafx.scene.layout.FlowPane;
// import javafx.scene.layout.HBox;
// import javafx.scene.layout.VBox;

// public class PaymentView implements Runnable {

//     private static final String ACCENT = "#58a6ff";
//     private static final String[] METHODS = {"UPI", "Card", "Wallet"};

//     private final String existingBookingId;
//     private final String venueName;
//     private final String sport;
//     private final String bookingDate;
//     private final String timeSlot;
//     private final int durationHours;
//     private final int playerCount;
//     private final int amount;
//     private final String source;
//     private boolean gateOpen = false;

//     private String selectedMethod = "UPI";

//     public PaymentView() {
//         this(null, "Turf Arena Baner", "Football", "Sat, 29 Aug 2026", "7:00 PM - 8:00 PM", 1, 10, 1125, "DEFAULT");
//     }

//     public PaymentView(BookingModel booking) {
//         this(
//                 booking.getBookingId(),
//                 booking.getVenueName(),
//                 booking.getSport(),
//                 booking.getBookingDate(),
//                 booking.getTimeSlot(),
//                 booking.getDurationHours(),
//                 booking.getPlayerCount(),
//                 booking.getAmount(),
//                 "EXISTING_BOOKING"
//         );
//     }

//     public PaymentView(String venueName, String sport, String bookingDate, String timeSlot,
//                        int durationHours, int playerCount, int amount, String source) {
//         this(null, venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount, source);
//     }

//     private PaymentView(String existingBookingId, String venueName, String sport, String bookingDate,
//                         String timeSlot, int durationHours, int playerCount, int amount, String source) {
//         this.existingBookingId = existingBookingId;
//         this.venueName = venueName;
//         this.sport = sport;
//         this.bookingDate = bookingDate;
//         this.timeSlot = timeSlot;
//         this.durationHours = durationHours;
//         this.playerCount = playerCount;
//         this.amount = amount;
//         this.source = source;
//     }

//     @Override
//     public void run() {
//         if (!AuthGuard.requirePlayerAccess()) {
//             return;
//         }

//         VBox page = new VBox(24);
//         page.setPadding(new Insets(28, 40, 40, 40));
//         page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

//         HBox header = new HBox(12);
//         header.setAlignment(Pos.CENTER_LEFT);

//         Button back = PremiumUI.ghostButton("← Back to My Bookings");
//         back.setOnAction(e -> new BookingsView().run());

//         header.getChildren().addAll(back, PremiumUI.spacer(),
//                 PremiumUI.badge("SECURE CHECKOUT", PremiumUI.GREEN));
//         page.getChildren().add(header);

//         HBox body = new HBox(22);
//         body.setAlignment(Pos.TOP_LEFT);

//         VBox left = new VBox(20);
//         left.setPrefWidth(770);
//         left.getChildren().addAll(methodCard());

//         VBox right = new VBox(20);
//         right.setPrefWidth(390);
//         right.getChildren().addAll(summaryCard(), trustCard());

//         body.getChildren().addAll(left, right);
//         page.getChildren().add(body);

//         BorderPane root = new BorderPane();
//         root.setTop(Navbar.getNavbar());
//         root.setCenter(PremiumUI.scroll(page));
//         root.setBottom(Footer.getFooter());

//         Homepage.show(root);
//         Homepage.mystage.setTitle("SportSync - Secure Checkout");
//     }

//     private VBox methodCard() {
//         VBox card = PremiumUI.card();
//         card.setPadding(new Insets(22));

//         card.getChildren().add(PremiumUI.title("Payment method", 20));
//         card.getChildren().add(PremiumUI.small("Tap a method — demo gateway, no real money is charged."));

//         FlowPane chips = new FlowPane(8, 8);
//         ToggleGroup group = new ToggleGroup();

//         for (int i = 0; i < METHODS.length; i++) {
//             String method = METHODS[i];
//             ToggleButton chip = new ToggleButton(method);
//             chip.setToggleGroup(group);
//             styleChip(chip, i == 0);
//             if (i == 0) {
//                 group.selectToggle(chip);
//             }
//             chip.setOnAction(e -> {
//                 selectedMethod = method;
//                 for (javafx.scene.Node node : chips.getChildren()) {
//                     if (node instanceof ToggleButton) {
//                         styleChip((ToggleButton) node, node == chip);
//                     }
//                 }
//             });
//             chips.getChildren().add(chip);
//         }

//         card.getChildren().add(chips);

//         TextField upiField = field("demo@upi");
//         TextField cardNameField = field("Aarav Sharma");
//         TextField cardNumberField = field("4242 4242 4242 4242");

//         card.getChildren().add(PremiumUI.small("UPI ID"));
//         card.getChildren().add(upiField);
//         card.getChildren().add(PremiumUI.small("Cardholder name"));
//         card.getChildren().add(cardNameField);
//         card.getChildren().add(PremiumUI.small("Card number"));
//         card.getChildren().add(cardNumberField);

//         Label message = PremiumUI.small("");

//         Label bigTotal = PremiumUI.title("₹" + amount, 34);
//         bigTotal.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");
//         card.getChildren().addAll(bigTotal, PremiumUI.small("Total payable • " + venueName));

//         Button pay = PremiumUI.primaryButton("Pay ₹" + amount + " • Confirm Booking");
//         pay.setMaxWidth(Double.MAX_VALUE);
//         pay.setOnAction(e -> {
//             message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
//             message.setText("");

//             if ("UPI".equals(selectedMethod) && upiField.getText().trim().isEmpty()) {
//                 message.setText("Please enter your UPI ID.");
//                 return;
//             }

//             if ("Card".equals(selectedMethod)
//                     && (cardNameField.getText().trim().isEmpty() || cardNumberField.getText().trim().length() < 8)) {
//                 message.setText("Please enter valid card details.");
//                 return;
//             }

//             if (!gateOpen) {
//                 razorpayGate(pay, message);
//                 return;
//             }
//             gateOpen = false;

//             DemoState.paymentDone = true;

//             BookingModel booking;
//             if (existingBookingId != null) {
//                 booking = BookingController.markBookingPaid(existingBookingId);
//                 if (booking == null) {
//                     booking = BookingController.createBooking(AppSession.getDisplayName(), AppSession.getEmail(), venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount);
//                 }
//             } else {
//                 booking = BookingController.createBooking(AppSession.getDisplayName(), AppSession.getEmail(), venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount);
//             }

//             NotificationController.sendBookingPass(booking);
//             new PlayerBookingConfirmationView(booking).run();
//         });

//         card.getChildren().addAll(pay, message);
//         return card;
//     }

//     private TextField field(String text) {
//         TextField input = new TextField(text);
//         input.setPrefWidth(420);
//         input.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
//                 + " -fx-border-color: #30363d; -fx-border-radius: 8; -fx-background-radius: 8;"
//                 + " -fx-padding: 9 12 9 12; -fx-prompt-text-fill: #8b949e; -fx-font-size: 13px;");
//         return input;
//     }

//     private VBox summaryCard() {
//         VBox card = PremiumUI.card();

//         Label title = PremiumUI.title("Booking summary", 20);

//         card.getChildren().addAll(
//                 title,
//                 row("Venue", venueName),
//                 row("Sport", sport),
//                 row("Date", bookingDate),
//                 row("Slot", timeSlot),
//                 row("Duration", durationHours + " hour(s)"),
//                 row("Players", String.valueOf(playerCount)),
//                 totalRow("Total payable", "₹" + amount)
//         );

//         return card;
//     }

//     private HBox row(String key, String value) {
//         HBox line = new HBox(10);
//         line.setAlignment(Pos.CENTER_LEFT);

//         Label k = PremiumUI.small(key);
//         Label v = PremiumUI.title(value, 14);
//         v.setWrapText(true);

//         line.getChildren().addAll(k, PremiumUI.spacer(), v);
//         return line;
//     }

//     private HBox totalRow(String key, String value) {
//         HBox line = row(key, value);
//         Label v = (Label) line.getChildren().get(2);
//         v.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 18px; -fx-font-weight: bold;");
//         return line;
//     }

//     private VBox trustCard() {
//         VBox card = PremiumUI.card();

//         Label title = PremiumUI.title("Why it's safe", 20);

//         card.getChildren().addAll(
//                 title,
//                 trustRow("Instant confirmation & digital pass", PremiumUI.GREEN),
//                 trustRow("Slot locked the moment you pay", ACCENT),
//                 trustRow("Full refund on venue-side cancellation", "#d29922")
//         );

//         return card;
//     }

//     private HBox trustRow(String text, String color) {
//         HBox line = new HBox(10);
//         line.setAlignment(Pos.CENTER_LEFT);
//         line.setPadding(new Insets(10));
//         line.setStyle(
//                 "-fx-background-color: #161b22;" +
//                 "-fx-border-color: #30363d;" +
//                 "-fx-background-radius: 10px;" +
//                 "-fx-border-radius: 10px;"
//         );

//         Label dot = new Label("●");
//         dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
//         Label t = PremiumUI.small(text);
//         t.setWrapText(true);

//         line.getChildren().addAll(dot, t);
//         return line;
//     }

//     private void razorpayGate(Button pay, Label message) {
//         if (!Razorpay.isConfigured()) {
//             gateOpen = true;
//             pay.fire();
//             return;
//         }

//         if (Razorpay.hasLink()) {
//             razorpayVerify(pay, message);
//             return;
//         }

//         pay.setDisable(true);
//         message.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px;");
//         message.setText("Opening Razorpay secure checkout in your browser...");
//         new Thread(() -> {
//             String url = null;
//             try {
//                 url = Razorpay.createPaymentLink(amount, "SportSync booking - " + venueName);
//             } catch (Exception e) {
//                 System.out.println("Razorpay link creation failed: " + e.getMessage());
//             }
//             final String link = url;
//             Platform.runLater(() -> {
//                 pay.setDisable(false);
//                 if (link == null) {
//                     message.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
//                     message.setText("Gateway unreachable - using demo checkout");
//                     gateOpen = true;
//                     pay.fire();
//                     return;
//                 }
//                 try {
//                     java.awt.Desktop.getDesktop().browse(new java.net.URI(link));
//                 } catch (Exception ex) {
//                     ex.printStackTrace();
//                     message.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
//                     message.setText("Browser failed - open this link to pay: " + link);
//                 }
//                 pay.setText("Verify Payment - Confirm Booking");
//                 message.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px;");
//                 message.setText("Complete the payment in your browser, then come back and tap Verify");
//             });
//         }).start();
//     }

//     private void razorpayVerify(Button pay, Label message) {
//         pay.setDisable(true);
//         message.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px;");
//         message.setText("Verifying payment status...");
//         new Thread(() -> {
//             boolean paid = false;
//             for (int i = 0; i < 10 && !paid; i++) {
//                 try {
//                     Thread.sleep(3000);
//                 } catch (InterruptedException ignored) {
//                 }
//                 paid = Razorpay.isPaid();
//             }
//             final boolean ok = paid;
//             Platform.runLater(() -> {
//                 pay.setDisable(false);
//                 if (!ok) {
//                     message.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
//                     message.setText("Payment not detected yet - finish in browser, then tap Verify again");
//                     return;
//                 }
//                 message.setText("");
//                 gateOpen = true;
//                 pay.fire();
//             });
//         }).start();
//     }

//     private void styleChip(ToggleButton chip, boolean selected) {
//         chip.setStyle(selected
//                 ? "-fx-background-color: #1f6feb; -fx-text-fill: white; -fx-background-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-font-weight: bold;"
//                 : "-fx-background-color: #161b22; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px;");
//     }
// }


package com.sport.view.Homepage;

import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.PlayerView.PlayerBookingConfirmationView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.DemoState;
import com.sport.controller.NotificationController.NotificationController;
import com.sport.dao.PaymentDao.Razorpay;

import com.sport.view.Shared.PremiumUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PaymentView implements Runnable {

    private static final String ACCENT = "#58a6ff";
    private static final String[] METHODS = {"UPI", "Card", "Wallet"};

    private final String existingBookingId;
    private final String venueName;
    private final String sport;
    private final String bookingDate;
    private final String timeSlot;
    private final int durationHours;
    private final int playerCount;
    private final int amount;
    private final String source;

    private String selectedMethod = "UPI";

    public PaymentView() {
        this(
                null,
                "Turf Arena Baner",
                "Football",
                "Sat, 29 Aug 2026",
                "7:00 PM - 8:00 PM",
                1,
                10,
                1125,
                "DEFAULT"
        );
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

    public PaymentView(
            String venueName,
            String sport,
            String bookingDate,
            String timeSlot,
            int durationHours,
            int playerCount,
            int amount,
            String source
    ) {
        this(
                null,
                venueName,
                sport,
                bookingDate,
                timeSlot,
                durationHours,
                playerCount,
                amount,
                source
        );
    }

    private PaymentView(
            String existingBookingId,
            String venueName,
            String sport,
            String bookingDate,
            String timeSlot,
            int durationHours,
            int playerCount,
            int amount,
            String source
    ) {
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

    /** True when this checkout pays a tournament entry fee (booking created by TournamentController). */
    private boolean isTournamentEntry() {
        return existingBookingId != null && venueName != null && venueName.startsWith("Tournament - ");
    }

    @Override
    public void run() {

        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox page = new VBox(24);

        page.setPadding(
                new Insets(28, 40, 40, 40)
        );

        page.setStyle(
                "-fx-background-color: " + PremiumUI.BG + ";"
        );

        // ---------------------------------------------------------
        // HEADER
        // ---------------------------------------------------------

        HBox header = new HBox(12);

        header.setAlignment(
                Pos.CENTER_LEFT
        );

        Button back =
                PremiumUI.ghostButton(
                        "← Back to My Bookings"
                );

        back.setOnAction(
                e -> new BookingsView().run()
        );

        header.getChildren().addAll(
                back,
                PremiumUI.spacer(),
                PremiumUI.badge(
                        "SECURE CHECKOUT",
                        PremiumUI.GREEN
                )
        );

        page.getChildren().add(
                header
        );

        // ---------------------------------------------------------
        // BODY
        // ---------------------------------------------------------

        HBox body = new HBox(22);

        body.setAlignment(
                Pos.TOP_LEFT
        );

        VBox left = new VBox(20);

        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below

        left.getChildren().add(
                methodCard()
        );

        VBox right = new VBox(20);

        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below

        right.getChildren().addAll(
                summaryCard(),
                trustCard()
        );

        body.getChildren().addAll(
                left,
                right
        );

        page.getChildren().add(
                body
        );

        // ---------------------------------------------------------
        // ROOT
        // ---------------------------------------------------------

        BorderPane root = new BorderPane();

        root.setTop(
                Navbar.getNavbar()
        );

        root.setCenter(
                PremiumUI.scroll(page)
        );

        root.setBottom(
                Footer.getFooter()
        );

        Homepage.show(root);

        Homepage.mystage.setTitle(
                "SportSync - Secure Checkout"
        );
    }

    // =============================================================
    // PAYMENT METHOD CARD
    // =============================================================

    private VBox methodCard() {

        VBox card = PremiumUI.card();

        card.setPadding(
                new Insets(22)
        );

        card.getChildren().add(
                PremiumUI.title(
                        "Payment method",
                        20
                )
        );

        card.getChildren().add(
                PremiumUI.small(
                        "Tap a method — demo gateway, no real money is charged."
                )
        );

        FlowPane chips =
                new FlowPane(8, 8);

        ToggleGroup group =
                new ToggleGroup();

        for (int i = 0; i < METHODS.length; i++) {

            String method =
                    METHODS[i];

            ToggleButton chip =
                    new ToggleButton(method);

            chip.setToggleGroup(
                    group
            );

            styleChip(
                    chip,
                    i == 0
            );

            if (i == 0) {
                group.selectToggle(
                        chip
                );
            }

            chip.setOnAction(
                    e -> {

                        selectedMethod =
                                method;

                        for (
                                javafx.scene.Node node
                                : chips.getChildren()
                        ) {

                            if (
                                    node
                                    instanceof ToggleButton
                            ) {

                                styleChip(
                                        (ToggleButton) node,
                                        node == chip
                                );
                            }
                        }
                    }
            );

            chips.getChildren().add(
                    chip
            );
        }

        card.getChildren().add(
                chips
        );

        // ---------------------------------------------------------
        // PAYMENT FIELDS
        // ---------------------------------------------------------

        TextField upiField =
                field("demo@upi");

        TextField cardNameField =
                field("Aarav Sharma");

        TextField cardNumberField =
                field("4242 4242 4242 4242");

        card.getChildren().add(
                PremiumUI.small("UPI ID")
        );

        card.getChildren().add(
                upiField
        );

        card.getChildren().add(
                PremiumUI.small("Cardholder name")
        );

        card.getChildren().add(
                cardNameField
        );

        card.getChildren().add(
                PremiumUI.small("Card number")
        );

        card.getChildren().add(
                cardNumberField
        );

        // ---------------------------------------------------------
        // TOTAL
        // ---------------------------------------------------------

        Label message =
                PremiumUI.small("");

        Label bigTotal =
                PremiumUI.title(
                        "₹" + amount,
                        34
                );

        bigTotal.setStyle(
                "-fx-text-fill: "
                        + PremiumUI.GREEN
                        + ";"
        );

        card.getChildren().addAll(
                bigTotal,
                PremiumUI.small(
                        "Total payable • "
                                + venueName
                )
        );

        // ---------------------------------------------------------
        // PAY BUTTON
        // ---------------------------------------------------------

        Button pay =
                PremiumUI.primaryButton(
                        "Pay ₹"
                                + amount
                                + (isTournamentEntry() ? " • Confirm Team Entry" : " • Confirm Booking")
                );

        pay.setMaxWidth(
                Double.MAX_VALUE
        );

        pay.setOnAction(
                e -> {

                    message.setStyle(
                            "-fx-text-fill: #f85149;"
                                    + " -fx-font-size: 12px;"
                    );

                    message.setText("");

                    // UPI validation
                    if (
                            "UPI".equals(selectedMethod)
                                    && upiField.getText()
                                    .trim()
                                    .isEmpty()
                    ) {

                        message.setText(
                                "Please enter your UPI ID."
                        );

                        return;
                    }

                    // CARD validation
                    if (
                            "Card".equals(selectedMethod)
                                    && (
                                    cardNameField
                                            .getText()
                                            .trim()
                                            .isEmpty()
                                            ||
                                    cardNumberField
                                            .getText()
                                            .trim()
                                            .length() < 8
                    )
                    ) {

                        message.setText(
                                "Please enter valid card details."
                        );

                        return;
                    }

                    /*
                     * =================================================
                     * RAZORPAY PAGE
                     * =================================================
                     *
                     * Instead of directly creating a payment link here,
                     * open your Razorpay JavaFX page.
                     */

                    Razorpay razorpay =
                            new Razorpay(
                                    amount,
                                    venueName,
                                    sport,
                                    bookingDate,
                                    timeSlot,
                                    durationHours,
                                    playerCount,
                                    existingBookingId
                            );

                    Homepage.show(razorpay.getView());

                    Homepage.mystage.setTitle(
                            "SportSync - Secure Payment"
                    );
                }
        );

        card.getChildren().addAll(
                pay,
                message
        );

        return card;
    }

    // =============================================================
    // TEXT FIELD
    // =============================================================

    private TextField field(
            String text
    ) {

        TextField input =
                new TextField(text);

        input.setPrefWidth(
                420
        );

        input.setStyle(
                "-fx-background-color: #161b22;"
                        + " -fx-text-fill: #c9d1d9;"
                        + " -fx-border-color: #30363d;"
                        + " -fx-border-radius: 8;"
                        + " -fx-background-radius: 8;"
                        + " -fx-padding: 9 12 9 12;"
                        + " -fx-prompt-text-fill: #8b949e;"
                        + " -fx-font-size: 13px;"
        );

        return input;
    }

    // =============================================================
    // BOOKING SUMMARY
    // =============================================================

    private VBox summaryCard() {

        VBox card =
                PremiumUI.card();

        Label title =
                PremiumUI.title(
                        "Booking summary",
                        20
                );

        if (isTournamentEntry()) {
            // Entry fee for a team registration - the "venue" is the tournament itself.
            title.setText("Team entry summary");
            com.sport.model.TournamentModel.TournamentRegistrationModel reg =
                    com.sport.controller.TournamentController.TournamentController.registrationForBooking(existingBookingId);
            card.getChildren().addAll(
                    title,
                    row("Tournament", venueName.substring("Tournament - ".length())),
                    row("Sport", sport),
                    row("Date", bookingDate),
                    row("Reporting", timeSlot),
                    row("Team", reg == null ? "Your team" : reg.getTeamName()),
                    row("Squad size", String.valueOf(playerCount)),
                    totalRow("Entry fee payable", "₹" + amount)
            );
            return card;
        }
        card.getChildren().addAll(
                title,
                row("Venue", venueName),
                row("Sport", sport),
                row("Date", bookingDate),
                row("Slot", timeSlot),
                row(
                        "Duration",
                        durationHours + " hour(s)"
                ),
                row(
                        "Players",
                        String.valueOf(playerCount)
                ),
                totalRow(
                        "Total payable",
                        "₹" + amount
                )
        );

        return card;
    }

    // =============================================================
    // NORMAL ROW
    // =============================================================

    private HBox row(
            String key,
            String value
    ) {

        HBox line =
                new HBox(10);

        line.setAlignment(
                Pos.CENTER_LEFT
        );

        Label k =
                PremiumUI.small(key);

        Label v =
                PremiumUI.title(
                        value,
                        14
                );

        v.setWrapText(
                true
        );

        line.getChildren().addAll(
                k,
                PremiumUI.spacer(),
                v
        );

        return line;
    }

    // =============================================================
    // TOTAL ROW
    // =============================================================

    private HBox totalRow(
            String key,
            String value
    ) {

        HBox line =
                row(key, value);

        Label v =
                (Label) line
                        .getChildren()
                        .get(2);

        v.setStyle(
                "-fx-text-fill: "
                        + PremiumUI.GREEN
                        + ";"
                        + " -fx-font-size: 18px;"
                        + " -fx-font-weight: bold;"
        );

        return line;
    }

    // =============================================================
    // TRUST CARD
    // =============================================================

    private VBox trustCard() {

        VBox card =
                PremiumUI.card();

        Label title =
                PremiumUI.title(
                        "Why it's safe",
                        20
                );

        card.getChildren().addAll(
                title,

                trustRow(
                        "Instant confirmation & digital pass",
                        PremiumUI.GREEN
                ),

                trustRow(
                        isTournamentEntry() ? "Team seat confirmed the moment you pay" : "Slot locked the moment you pay",
                        ACCENT
                ),

                trustRow(
                        isTournamentEntry() ? "Full refund if the organizer cancels" : "Full refund on venue-side cancellation",
                        "#d29922"
                )
        );

        return card;
    }

    // =============================================================
    // TRUST ROW
    // =============================================================

    private HBox trustRow(
            String text,
            String color
    ) {

        HBox line =
                new HBox(10);

        line.setAlignment(
                Pos.CENTER_LEFT
        );

        line.setPadding(
                new Insets(10)
        );

        line.setStyle(
                "-fx-background-color: #161b22;"
                        + "-fx-border-color: #30363d;"
                        + "-fx-background-radius: 10px;"
                        + "-fx-border-radius: 10px;"
        );

        Label dot =
                new Label("●");

        dot.setStyle(
                "-fx-text-fill: "
                        + color
                        + ";"
                        + " -fx-font-size: 13px;"
        );

        Label t =
                PremiumUI.small(text);

        t.setWrapText(
                true
        );

        line.getChildren().addAll(
                dot,
                t
        );

        return line;
    }

    // =============================================================
    // PAYMENT METHOD CHIP STYLE
    // =============================================================

    private void styleChip(
            ToggleButton chip,
            boolean selected
    ) {

        chip.setStyle(
                selected

                        ? "-fx-background-color: #1f6feb;"
                        + " -fx-text-fill: white;"
                        + " -fx-background-radius: 14;"
                        + " -fx-padding: 8 16 8 16;"
                        + " -fx-font-size: 12px;"
                        + " -fx-font-weight: bold;"

                        : "-fx-background-color: #161b22;"
                        + " -fx-text-fill: #c9d1d9;"
                        + " -fx-border-color: #30363d;"
                        + " -fx-background-radius: 14;"
                        + " -fx-border-radius: 14;"
                        + " -fx-padding: 8 16 8 16;"
                        + " -fx-font-size: 12px;"
        );
    }
}
