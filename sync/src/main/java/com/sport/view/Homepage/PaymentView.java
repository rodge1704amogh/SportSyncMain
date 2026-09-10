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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PaymentView implements Runnable {

    private static final String ACCENT = "#58a6ff";

    private final String existingBookingId;
    private final String venueName;
    private final String sport;
    private final String bookingDate;
    private final String timeSlot;
    private final int durationHours;
    private final int playerCount;
    private final int amount;
    private final String source;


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
        card.setPadding(new Insets(22));
        card.getChildren().add(PremiumUI.title("How payment works", 20));
        String[] steps = isTournamentEntry()
                ? new String[]{
                        "1. Tap the button below - a secure payment page opens in your browser.",
                        "2. Pay the entry fee there (UPI, card, net banking or wallet).",
                        "3. Come back and tap \"I've paid - verify & confirm\". Your team is confirmed only once the gateway confirms the payment.",
                        "Your seat stays held for the payment window; it is released automatically if the fee is not paid in time."}
                : new String[]{
                        "1. Tap the button below - the hour is reserved for you and a secure payment page opens in your browser.",
                        "2. Pay there (UPI, card, net banking or wallet).",
                        "3. Come back and tap \"I've paid - verify & confirm\". The booking is confirmed only once the gateway confirms the payment.",
                        "Nothing is charged if you go back or the payment fails - the hour is released and you land on My Bookings."};
        for (String step : steps) {
            Label l = PremiumUI.small(step);
            l.setWrapText(true);
            card.getChildren().add(l);
        }
        Label mode = PremiumUI.small(com.sport.dao.PaymentDao.PaymentGateway.isTestMode()
                ? "\u26A0 TEST gateway - use Razorpay test cards / UPI (success@razorpay); no real money moves."
                : "\uD83D\uDD12 Live gateway - real money is charged.");
        mode.setWrapText(true);
        mode.setStyle("-fx-text-fill: " + (com.sport.dao.PaymentDao.PaymentGateway.isTestMode() ? "#d29922" : "#3fb950") + "; -fx-font-size: 12px;");
        card.getChildren().add(mode);

        Label message = PremiumUI.small("");
        Label bigTotal = PremiumUI.title("\u20B9" + amount, 34);
        bigTotal.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");
        card.getChildren().addAll(bigTotal, PremiumUI.small("Total payable \u2022 " + venueName));

        Button pay = PremiumUI.primaryButton("Pay \u20B9" + amount + (isTournamentEntry() ? " \u2022 Continue to Secure Payment" : " \u2022 Reserve & Pay Securely"));
        pay.setId("checkout-continue");
        pay.setMaxWidth(Double.MAX_VALUE);
        pay.setOnAction(e -> {
            Razorpay razorpay = new Razorpay(amount, venueName, sport, bookingDate, timeSlot, durationHours, playerCount, existingBookingId);
            Homepage.show(razorpay.getView());
            Homepage.mystage.setTitle("SportSync - Secure Payment");
        });
        card.getChildren().addAll(pay, message);
        return card;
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

}
