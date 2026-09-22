package com.sport.dao.PaymentDao;

import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.PlayerView.PlayerBookingConfirmationView;
import com.sport.view.Shared.AppSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.net.URI;

/**
 * Secure payment page. The gateway calls live in {@link PaymentGateway}; this
 * class owns the JavaFX page and the
 * pay-first / confirm-after flow (see the comment on {@link #getView()}).
 */
public class Razorpay {

    /**
     * Active key id (config first, built-in TEST key as fallback) - see
     * {@link PaymentGateway}.
     */
    private static final String KEY_ID = PaymentGateway.keyId();

    private double bookingAmount;
    private String venueName;
    private String sport;
    private String bookingDate;
    private String timeSlot;
    private int durationHours;
    private int playerCount;
    private String existingBookingId;

    public Razorpay() {
        this(0, "SportSync Venue", "Sport", "", "", 1, 1, null);
    }

    public Razorpay(double amount, String venueName, String sport, String bookingDate, String timeSlot,
            int durationHours, int playerCount, String existingBookingId) {
        this.bookingAmount = amount;
        this.venueName = venueName;
        this.sport = sport;
        this.bookingDate = bookingDate;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.playerCount = playerCount;
        this.existingBookingId = existingBookingId;
    }

    /*
     * ============================================================
     * SECURE PAYMENT PAGE (JavaFX) - pay first, confirm after
     * ============================================================
     *
     * 1. The hour is reserved as a PENDING / UNPAID hold (nothing confirmed yet).
     * 2. "Proceed to Secure Payment" fetches ONE hosted payment link for this
     * booking
     * (reused on every retry - no new link per click) and opens it in the browser.
     * 3. "I've paid - verify & confirm" asks the gateway whether the link is PAID.
     * Only then does the booking become CONFIRMED / PAID and the pass is shown.
     * 4. "Back" / a failed or abandoned payment releases the hold and returns the
     * player to My Bookings - the hour goes back on sale.
     */
    private String holdBookingId; // the PENDING booking this page is paying for
    private String linkId; // gateway link (plink_...) once created
    private String linkUrl;
    private volatile boolean busy;

    /**
     * True when this page pays a tournament entry fee (the registration hold owns
     * the seat).
     */
    private boolean isTournamentEntry() {
        return venueName != null && venueName.startsWith("Tournament - ");
    }

    public Parent getView() {
        final String TEXT = "#e6edf3", MUTED = "#8b949e", SURFACE = "#161b22", BORDER = "#30363d";

        // ---------- reserve the hour first (venue / coach bookings) ----------
        String reserveError = null;
        if (existingBookingId != null && !existingBookingId.trim().isEmpty()) {
            holdBookingId = existingBookingId.trim();
            BookingModel existing = BookingController.getBookingById(holdBookingId);
            if (existing != null) {
                linkId = existing.getPaymentLinkId();
                linkUrl = existing.getPaymentLinkUrl();
            }
        } else if (bookingAmount > 0) {
            BookingModel hold = BookingController.startCheckout(AppSession.getDisplayName(), AppSession.getEmail(),
                    venueName, sport, bookingDate, timeSlot, durationHours, playerCount, (int) bookingAmount);
            if (hold == null) {
                boolean held = com.sport.controller.WaitlistController.WaitlistController.isSlotHeld(venueName,
                        bookingDate, timeSlot);
                boolean passed = BookingController.slotHasPassed(bookingDate, timeSlot);
                reserveError = passed ? "This hour has already started - pick a later slot."
                        : held ? "This hour is on hold for a waitlisted player. Join the waitlist and we'll book it for you if it opens up."
                                : "This hour was just booked by someone else. Nothing was charged - join the waitlist or pick another slot.";
            } else {
                holdBookingId = hold.getBookingId();
                linkId = hold.getPaymentLinkId();
                linkUrl = hold.getPaymentLinkUrl();
            }
        }

        // ---------- header ----------
        Label badge = new Label(PaymentGateway.isConfigured()
                ? (PaymentGateway.isTestMode() ? "SECURE CHECKOUT \u2022 TEST MODE" : "SECURE CHECKOUT")
                : "SECURE CHECKOUT \u2022 KEYS NOT CONFIGURED");
        badge.setStyle("-fx-background-color: #1a3a2a; -fx-text-fill: #3fb950; -fx-font-size: 11px;"
                + " -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 999;");
        Label titleLabel = new Label("Secure Payment");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label subtitle = new Label(isTournamentEntry()
                ? "Pay the entry fee on the secure page that opens in your browser, then come back and tap \"I've paid\" - "
                        + "your team is confirmed only after the payment is verified."
                : "Your hour is reserved while you pay. Complete the payment on the secure page that opens in your browser, "
                        + "then come back and tap \"I've paid\" - the booking is confirmed only after the payment is verified.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: " + MUTED + ";");

        // ---------- booking summary ----------
        VBox summary = new VBox(10);
        summary.setPadding(new Insets(18));
        summary.setStyle("-fx-background-color: " + SURFACE + "; -fx-border-color: " + BORDER + ";"
                + " -fx-background-radius: 14px; -fx-border-radius: 14px;");
        Label summaryTitle = new Label(isTournamentEntry() ? "Team entry summary" : "Booking summary");
        summaryTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        summary.getChildren().add(summaryTitle);
        summary.getChildren().add(summaryRow(isTournamentEntry() ? "Tournament" : "Venue",
                isTournamentEntry() ? venueName.substring("Tournament - ".length()) : venueName, TEXT, MUTED));
        summary.getChildren().add(summaryRow("Sport", sport, TEXT, MUTED));
        if (bookingDate != null && !bookingDate.trim().isEmpty()) {
            summary.getChildren().add(summaryRow("Date", bookingDate, TEXT, MUTED));
        }
        if (timeSlot != null && !timeSlot.trim().isEmpty()) {
            summary.getChildren().add(summaryRow("Slot", timeSlot
                    + (durationHours > 1 ? "  (" + durationHours + " hours)" : ""), TEXT, MUTED));
        }
        if (playerCount > 0) {
            summary.getChildren().add(
                    summaryRow(isTournamentEntry() ? "Squad" : "Players", String.valueOf(playerCount), TEXT, MUTED));
        }
        if (holdBookingId != null) {
            summary.getChildren().add(summaryRow("Booking ID", holdBookingId, TEXT, MUTED));
        }
        String who = AppSession.getDisplayName() == null || AppSession.getDisplayName().isBlank()
                ? "Guest"
                : AppSession.getDisplayName() + "  \u2022  " + AppSession.getEmail();
        Label payer = new Label(who);
        payer.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        summary.getChildren().add(payer);

        // ---------- amount ----------
        Label amountLabel = new Label("Amount to pay (\u20B9)");
        amountLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label amountValue = new Label("\u20B9" + (int) bookingAmount);
        amountValue.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #3fb950;");
        Label holdLine = new Label("");
        holdLine.setWrapText(true);
        holdLine.setStyle("-fx-font-size: 12px; -fx-text-fill: #d29922;");
        holdLine.managedProperty().bind(holdLine.textProperty().isNotEmpty());
        holdLine.visibleProperty().bind(holdLine.textProperty().isNotEmpty());
        refreshHoldLine(holdLine);

        Label status = new Label("");
        status.setId("pay-status");
        status.setWrapText(true);
        status.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        status.managedProperty().bind(status.textProperty().isNotEmpty());
        status.visibleProperty().bind(status.textProperty().isNotEmpty());

        // ---------- actions ----------
        Button payButton = new Button("Proceed to Secure Payment");
        payButton.setId("pay-proceed");
        payButton.setMaxWidth(Double.MAX_VALUE);
        payButton.setMnemonicParsing(false);
        payButton.setStyle("-fx-background-color: #238636; -fx-text-fill: white; -fx-font-size: 15px;"
                + " -fx-font-weight: bold; -fx-padding: 12 28; -fx-background-radius: 10px; -fx-cursor: hand;");

        Button verifyButton = new Button("I've paid - verify & confirm");
        verifyButton.setId("pay-verify");
        verifyButton.setMaxWidth(Double.MAX_VALUE);
        verifyButton.setMnemonicParsing(false);
        verifyButton.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-border-color: " + BORDER + ";"
                + " -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 24;"
                + " -fx-background-radius: 10px; -fx-border-radius: 10px; -fx-cursor: hand;");
        verifyButton.setDisable(linkId == null || linkId.isEmpty()); // nothing to verify until a link exists

        Button backButton = new Button(
                isTournamentEntry() ? "\u2190 Back to Tournaments (pay later)" : "\u2190 Cancel & back to My Bookings");
        backButton.setId("pay-back");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMnemonicParsing(false);
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: " + MUTED + "; -fx-border-color: "
                + BORDER + ";"
                + " -fx-font-size: 12px; -fx-padding: 8 20; -fx-background-radius: 10px; -fx-border-radius: 10px; -fx-cursor: hand;");

        Label hint = new Label(isTournamentEntry()
                ? "Your seat stays held for the payment window shown on the Tournaments page. Leaving this page keeps the hold; the seat is released if the fee is not paid in time."
                : "Leaving this page releases the hour for other players. If a payment fails or you close the browser tab, nothing is charged - come back and try again.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");

        if (reserveError != null) {
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
            status.setText(reserveError);
            payButton.setDisable(true);
            verifyButton.setDisable(true);
            backButton.setText("\u2190 Back to My Bookings");
        } else if (!PaymentGateway.isConfigured()) {
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #d29922;");
            status.setText("Payments are not configured on this machine. Add SPORTSYNC_RAZORPAY_KEY_ID and "
                    + "SPORTSYNC_RAZORPAY_KEY_SECRET (your own Razorpay keys) to sportsync.env, restart, then book again. "
                    + "Nothing was charged.");
            payButton.setDisable(true);
            verifyButton.setDisable(true);
        }

        // --- Proceed: one link per booking, opened in the browser
        payButton.setOnAction(event -> {
            if (busy) {
                return;
            }
            if (holdBookingId == null) {
                status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                status.setText("Nothing to pay for - go back and pick a slot.");
                return;
            }
            BookingModel current = BookingController.getBookingById(holdBookingId);
            if (current == null
                    || (current.getStatus() != null && current.getStatus().toUpperCase().contains("CANCEL"))) {
                status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                status.setText(
                        "This reservation has expired - nothing was charged. Go back and book the hour again if it is still free.");
                payButton.setDisable(true);
                verifyButton.setDisable(true);
                return;
            }
            if ("PAID".equalsIgnoreCase(current.getPaymentStatus())) {
                showPass(current);
                return;
            }
            busy = true;
            payButton.setDisable(true);
            payButton.setText("Opening secure payment...");
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
            status.setText(
                    linkId == null ? "Creating your secure payment link..." : "Re-opening your secure payment page...");
            final long amountPaise = Math.round(bookingAmount * 100);
            Thread t = new Thread(() -> {
                try {
                    PaymentGateway.Link link = linkId == null || linkId.isEmpty()
                            ? PaymentGateway.linkFor(holdBookingId, amountPaise, "SportSync - " + venueName,
                                    AppSession.getDisplayName(), AppSession.getEmail())
                            : PaymentGateway.fetch(linkId);
                    if (link == null || link.url == null || link.url.isEmpty()) {
                        link = PaymentGateway.linkFor(holdBookingId, amountPaise, "SportSync - " + venueName,
                                AppSession.getDisplayName(), AppSession.getEmail());
                    }
                    final PaymentGateway.Link ready = link;
                    linkId = ready.id;
                    linkUrl = ready.url;
                    BookingController.attachPaymentLink(holdBookingId, ready.id, ready.url);
                    javafx.application.Platform.runLater(() -> {
                        busy = false;
                        payButton.setDisable(false);
                        payButton.setText("Proceed to Secure Payment");
                        verifyButton.setDisable(false);
                        if (ready.isPaid()) {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #3fb950;");
                            status.setText("\u2713 This payment is already complete - confirming your booking.");
                            confirmPaid(ready.id, status);
                            return;
                        }
                        boolean opened = openInBrowser(ready.url);
                        if (opened) {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #3fb950;");
                            status.setText(
                                    "\u2713 Secure payment page opened in your browser. Pay there, then tap \"I've paid - verify & confirm\".");
                        } else {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #d29922;");
                            status.setText(
                                    "Could not open your browser automatically. Open this link to pay: " + ready.url);
                        }
                    });
                } catch (PaymentGateway.GatewayException e) {
                    javafx.application.Platform.runLater(() -> {
                        busy = false;
                        payButton.setDisable(false);
                        payButton.setText("Proceed to Secure Payment");
                        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                        status.setText(PaymentGateway.explain(e));
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    javafx.application.Platform.runLater(() -> {
                        busy = false;
                        payButton.setDisable(false);
                        payButton.setText("Proceed to Secure Payment");
                        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                        status.setText("Payment could not be started: " + e.getMessage());
                    });
                }
            }, "sportsync-payment-link");
            t.setDaemon(true);
            t.start();
        });

        // --- Verify: ask the gateway; confirm only on PAID
        verifyButton.setOnAction(event -> {
            if (busy) {
                return;
            }
            if (linkId == null || linkId.isEmpty()) {
                status.setStyle("-fx-font-size: 12px; -fx-text-fill: #d29922;");
                status.setText("Start the payment first - tap \"Proceed to Secure Payment\".");
                return;
            }
            busy = true;
            verifyButton.setDisable(true);
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
            status.setText("Checking with the payment gateway...");
            Thread t = new Thread(() -> {
                try {
                    PaymentGateway.Link link = PaymentGateway.fetch(linkId);
                    final boolean paid = link != null && link.isPaid();
                    final String st = link == null ? "unknown" : link.status;
                    javafx.application.Platform.runLater(() -> {
                        busy = false;
                        verifyButton.setDisable(false);
                        if (paid) {
                            confirmPaid(linkId, status);
                        } else if ("expired".equalsIgnoreCase(st) || "cancelled".equalsIgnoreCase(st)) {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                            status.setText("That payment link is " + st
                                    + " - nothing was charged. Tap \"Proceed to Secure Payment\" for a fresh one.");
                            linkId = null;
                            linkUrl = null;
                            BookingController.attachPaymentLink(holdBookingId, null, null);
                        } else {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #d29922;");
                            status.setText("The gateway has not received this payment yet (status: " + st
                                    + "). Finish it in the browser, "
                                    + "then tap \"I've paid\" again. Nothing is confirmed until the payment goes through.");
                        }
                    });
                } catch (PaymentGateway.GatewayException e) {
                    javafx.application.Platform.runLater(() -> {
                        busy = false;
                        verifyButton.setDisable(false);
                        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                        status.setText(PaymentGateway.explain(e));
                    });
                }
            }, "sportsync-payment-verify");
            t.setDaemon(true);
            t.start();
        });

        // --- Back: release the hour (venue/coach) and return to My Bookings
        backButton.setOnAction(event -> {
            if (!isTournamentEntry() && holdBookingId != null) {
                BookingModel current = BookingController.getBookingById(holdBookingId);
                if (current != null && !"PAID".equalsIgnoreCase(current.getPaymentStatus())) {
                    BookingController.abandonCheckout(holdBookingId, AppSession.getEmail());
                }
            }
            if (isTournamentEntry()) {
                new com.sport.view.Homepage.TournamentsView().run();
            } else {
                new com.sport.view.Homepage.BookingsView().run();
            }
        });

        // ---------- card ----------
        VBox card = new VBox(16, badge, titleLabel, subtitle, summary, amountLabel, amountValue, holdLine, payButton,
                verifyButton, status, backButton, hint);
        card.setPadding(new Insets(32));
        card.setMaxWidth(560);
        card.setPrefWidth(560);
        // wrapped labels need a hard width inside a centred VBox, otherwise they
        // collapse to one clipped line
        for (Label l : new Label[] { subtitle, holdLine, status, hint }) {
            l.setMaxWidth(560 - 64);
            l.setPrefWidth(560 - 64);
            l.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        }
        card.setStyle("-fx-background-color: #0f141b; -fx-border-color: " + BORDER + ";"
                + " -fx-background-radius: 18px; -fx-border-radius: 18px;");

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #0d1117;");

        // live hold countdown while the page is open
        javafx.animation.Timeline tick = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(30), e -> {
                    if (root.getScene() == null) {
                        return;
                    }
                    refreshHoldLine(holdLine);
                    if (holdBookingId != null && !isTournamentEntry()) {
                        BookingModel current = BookingController.getBookingById(holdBookingId);
                        if (current != null && current.getStatus() != null
                                && current.getStatus().toUpperCase().contains("CANCEL")) {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                            status.setText(
                                    "Your reservation expired - nothing was charged. Go back and book the hour again if it is still free.");
                            payButton.setDisable(true);
                            verifyButton.setDisable(true);
                        }
                    }
                }));
        tick.setCycleCount(javafx.animation.Animation.INDEFINITE);
        tick.play();
        root.sceneProperty().addListener((obs, o, n) -> {
            if (n == null) {
                tick.stop();
            }
        });
        return root;
    }

    private void refreshHoldLine(Label holdLine) {
        if (holdBookingId == null || isTournamentEntry()) {
            holdLine.setText("");
            return;
        }
        BookingModel b = BookingController.getBookingById(holdBookingId);
        String label = BookingController.checkoutHoldLabel(b);
        holdLine.setText(label.isEmpty() ? "" : "\u23F3 " + label + " - complete the payment to confirm");
    }

    /**
     * The gateway said PAID: confirm the booking / team entry and show the pass.
     */
    private void confirmPaid(String paymentRef, Label status) {
        BookingModel booking;
        if (isTournamentEntry()) {
            com.sport.controller.TournamentController.TournamentController.confirmPayment(holdBookingId);
            booking = BookingController.getBookingById(holdBookingId);
            if (booking != null && "PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                showPass(booking);
                return;
            }
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
            status.setText(
                    "The payment went through but the tournament can no longer accept the entry (it started, ended or was cancelled). "
                            + "The amount is queued for refund - see My Bookings.");
            return;
        }
        booking = BookingController.markBookingPaid(holdBookingId, paymentRef);
        if (booking == null) {
            // the hold expired while the player was on the gateway page: the money is real,
            // so record it for refund
            BookingModel b = BookingController.getBookingById(holdBookingId);
            if (b != null) {
                b.setPaymentStatus("REFUND_PENDING");
                b.setPaymentRef(paymentRef);
                com.sport.dao.PlayerDao.BookingDao.update(b);
                com.sport.controller.NotificationController.Notify.refundPending(b, "PLAYER");
            }
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
            status.setText("Your payment arrived after the reservation expired and the hour is no longer held. "
                    + "The amount is queued for refund - see My Bookings.");
            return;
        }
        showPass(booking);
    }

    private void showPass(BookingModel booking) {
        new PlayerBookingConfirmationView(booking).run();
    }

    private static javafx.scene.layout.HBox summaryRow(String key, String value, String text, String muted) {
        Label k = new Label(key);
        k.setMinWidth(90);
        k.setStyle("-fx-font-size: 13px; -fx-text-fill: " + muted + ";");
        Label v = new Label(value == null || value.trim().isEmpty() ? "-" : value);
        v.setWrapText(true);
        v.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + text + ";");
        javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(12, k, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Opens the hosted payment page; falls back to JavaFX host services when AWT
     * Desktop is unavailable.
     */
    private static boolean openInBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                return true;
            }
        } catch (Exception ignore) {
            // fall through to host services
        }
        try {
            com.sport.view.Homepage.Homepage.openUrl(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kept for the T&C clause: which key pair is in use (test keys = no real
     * money).
     */
    public static String activeKeyId() {
        return PaymentGateway.keyId();
    }
}
