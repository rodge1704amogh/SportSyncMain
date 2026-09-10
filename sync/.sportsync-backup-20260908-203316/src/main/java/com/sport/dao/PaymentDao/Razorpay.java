// // package com.sport.dao.PaymentDao;

// // import java.net.URI;
// // import java.net.http.HttpClient;
// // import java.net.http.HttpRequest;
// // import java.net.http.HttpResponse;
// // import java.nio.charset.StandardCharsets;
// // import java.util.Base64;

// // public class Razorpay {

// //     private static final String KEY_ID = System.getenv("SPORTSYNC_RAZORPAY_KEY_ID");
// //     private static final String KEY_SECRET = System.getenv("SPORTSYNC_RAZORPAY_KEY_SECRET");

// //     private static String lastLinkId;

// //     public static boolean isConfigured() {
// //         return KEY_ID != null && KEY_ID.startsWith("rzp_")
// //                 && KEY_SECRET != null && !KEY_SECRET.trim().isEmpty();
// //     }

// //     public static boolean hasLink() {
// //         return lastLinkId != null && !lastLinkId.isEmpty();
// //     }

// //     public static String createPaymentLink(double amount) throws Exception {
// //         return createPaymentLink(amount, "SportSync booking payment");
// //     }

// //     public static String createPaymentLink(double amount, String description) throws Exception {
// //         long amountInPaise = Math.round(amount * 100);

// //         String QU = String.valueOf((char) 34);
// //         String safeDescription = description == null
// //                 ? "SportSync booking payment"
// //                 : description.replace(QU, "");

// //         String requestBody = "{"
// //                 + QU + "amount" + QU + ":" + amountInPaise + ","
// //                 + QU + "currency" + QU + ":" + QU + "INR" + QU + ","
// //                 + QU + "description" + QU + ":" + QU + safeDescription + QU
// //                 + "}";

// //         String credentials = KEY_ID + ":" + KEY_SECRET;

// //         String encodedCredentials = Base64.getEncoder()
// //                 .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

// //         HttpRequest request = HttpRequest.newBuilder()
// //                 .uri(URI.create("https://api.razorpay.com/v1/payment_links"))
// //                 .header("Authorization", "Basic " + encodedCredentials)
// //                 .header("Content-Type", "application/json")
// //                 .POST(HttpRequest.BodyPublishers.ofString(requestBody))
// //                 .build();

// //         HttpClient client = HttpClient.newHttpClient();

// //         HttpResponse<String> response = client.send(
// //                 request,
// //                 HttpResponse.BodyHandlers.ofString()
// //         );

// //         System.out.println("Razorpay Response : " + response.body());

// //         if (response.statusCode() < 200 || response.statusCode() >= 300) {
// //             throw new RuntimeException("Razorpay Error : " + response.body());
// //         }

// //         lastLinkId = extract(response.body(), "id");
// //         return extract(response.body(), "short_url");
// //     }

// //     public static String fetchLinkStatus() {
// //         try {
// //             if (!hasLink()) {
// //                 return null;
// //             }

// //             String credentials = KEY_ID + ":" + KEY_SECRET;

// //             String encodedCredentials = Base64.getEncoder()
// //                     .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

// //             HttpRequest request = HttpRequest.newBuilder()
// //                     .uri(URI.create("https://api.razorpay.com/v1/payment_links/" + lastLinkId))
// //                     .header("Authorization", "Basic " + encodedCredentials)
// //                     .GET()
// //                     .build();

// //             HttpClient client = HttpClient.newHttpClient();

// //             HttpResponse<String> response = client.send(
// //                     request,
// //                     HttpResponse.BodyHandlers.ofString()
// //             );

// //             if (response.statusCode() < 200 || response.statusCode() >= 300) {
// //                 return null;
// //             }

// //             return extract(response.body(), "status");
// //         } catch (Exception e) {
// //             return null;
// //         }
// //     }

// //     public static boolean isPaid() {
// //         return "paid".equalsIgnoreCase(fetchLinkStatus());
// //     }

// //     private static String extract(String body, String key) {
// //         String QU = String.valueOf((char) 34);
// //         String marker = QU + key + QU + ":" + QU;
// //         int at = body.indexOf(marker);
// //         if (at < 0) {
// //             return null;
// //         }
// //         int from = at + marker.length();
// //         int to = body.indexOf(QU, from);
// //         return to < 0 ? null : body.substring(from, to);
// //     }
// // }


// package com.sport.dao.PaymentDao;

// import java.awt.Desktop;
// import java.net.URI;
// import java.net.http.HttpClient;
// import java.net.http.HttpRequest;
// import java.net.http.HttpResponse;
// import java.nio.charset.StandardCharsets;
// import java.util.Base64;

// import org.json.JSONObject;

// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// import javafx.scene.Parent;
// import javafx.scene.control.Alert;
// import javafx.scene.control.Button;
// import javafx.scene.control.Label;
// import javafx.scene.control.TextField;
// import javafx.scene.layout.VBox;

// public class Razorpay {

//     private static final String KEY_ID = "Tk3yJfhFAV8aMx8YmTrtkqvg";
//     private static final String KEY_SECRET = "rzp_test_TVrcEws57EOOwE";

//     public Parent getView() {

//         Label titleLabel = new Label("Razorpay Payment");

//         titleLabel.setStyle(
//                 "-fx-font-size: 28px;" +
//                 "-fx-font-weight: bold;"
//         );

//         Label amountLabel = new Label("Enter Amount");

//         TextField amountField = new TextField();

//         amountField.setPromptText("Enter amount");

//         amountField.setMaxWidth(320);

//         amountField.setStyle(
//                 "-fx-padding: 12px;" +
//                 "-fx-font-size: 15px;"
//         );

//         Button payButton = new Button("Pay Now");

//         payButton.setStyle(
//                 "-fx-background-color: #2563EB;" +
//                 "-fx-text-fill: white;" +
//                 "-fx-font-size: 16px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-padding: 12px 40px;" +
//                 "-fx-background-radius: 8px;"
//         );

//         payButton.setOnAction(event -> {

//             try {

//                 String amountText =
//                         amountField.getText();

//                 if (amountText == null ||
//                         amountText.trim().isEmpty()) {

//                     showError(
//                             "Please enter amount"
//                     );

//                     return;
//                 }

//                 double amount =
//                         Double.parseDouble(
//                                 amountText
//                         );

//                 if (amount <= 0) {

//                     showError(
//                             "Please enter valid amount"
//                     );

//                     return;
//                 }

//                 String paymentUrl =
//                         createPaymentLink(
//                                 amount
//                         );

//                 Desktop.getDesktop().browse(
//                         new URI(paymentUrl)
//                 );

//             } catch (NumberFormatException e) {

//                 showError(
//                         "Amount must be a number"
//                 );

//             } catch (Exception e) {

//                 e.printStackTrace();

//                 showError(
//                         "Unable to start payment"
//                 );
//             }
//         });


//         VBox root = new VBox(
//                 20,
//                 titleLabel,
//                 amountLabel,
//                 amountField,
//                 payButton
//         );

//         root.setAlignment(
//                 Pos.CENTER
//         );

//         root.setPadding(
//                 new Insets(40)
//         );

//         root.setStyle(
//                 "-fx-background-color: #F5F7FB;"
//         );

//         return root;
//     }


//     private String createPaymentLink(
//             double amount) throws Exception {

//         long amountInPaise =
//                 Math.round(
//                         amount * 100
//                 );

//         JSONObject requestBody =
//                 new JSONObject();

//         requestBody.put(
//                 "amount",
//                 amountInPaise
//         );

//         requestBody.put(
//                 "currency",
//                 "INR"
//         );

//         requestBody.put(
//                 "description",
//                 "AI Startup Builder Payment"
//         );


//         String credentials =
//                 KEY_ID + ":" + KEY_SECRET;


//         String encodedCredentials =
//                 Base64.getEncoder()
//                         .encodeToString(
//                                 credentials.getBytes(
//                                         StandardCharsets.UTF_8
//                                 )
//                         );


//         HttpRequest request =
//                 HttpRequest.newBuilder()
//                         .uri(
//                                 URI.create(
//                                         "https://api.razorpay.com/v1/payment_links"
//                                 )
//                         )
//                         .header(
//                                 "Authorization",
//                                 "Basic " + encodedCredentials
//                         )
//                         .header(
//                                 "Content-Type",
//                                 "application/json"
//                         )
//                         .POST(
//                                 HttpRequest.BodyPublishers.ofString(
//                                         requestBody.toString()
//                                 )
//                         )
//                         .build();


//         HttpClient client =
//                 HttpClient.newHttpClient();


//         HttpResponse<String> response =
//                 client.send(
//                         request,
//                         HttpResponse.BodyHandlers.ofString()
//                 );


//         System.out.println(
//                 "Razorpay Response : "
//                         + response.body()
//         );


//         if (response.statusCode() < 200 ||
//                 response.statusCode() >= 300) {

//             throw new RuntimeException(
//                     "Razorpay Error : "
//                             + response.body()
//             );
//         }


//         JSONObject responseJson =
//                 new JSONObject(
//                         response.body()
//                 );


//         return responseJson.getString(
//                 "short_url"
//         );
//     }


//     private void showError(
//             String message) {

//         Alert alert =
//                 new Alert(
//                         Alert.AlertType.ERROR
//                 );

//         alert.setTitle(
//                 "Payment Error"
//         );

//         alert.setHeaderText(null);

//         alert.setContentText(
//                 message
//         );

//         alert.showAndWait();
//     }


	
// }

package com.sport.dao.PaymentDao;

import java.awt.Desktop;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.JSONObject;

import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.PlayerView.PlayerBookingConfirmationView;
import com.sport.view.Shared.AppSession;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class Razorpay {

    /*
     * ============================================================
     * RAZORPAY TEST CREDENTIALS
     * ============================================================
     *
     * IMPORTANT:
     * Do NOT upload your Key Secret to GitHub.
     *
     * Put your own TEST credentials here locally.
     *
     * KEY_ID is your Razorpay test key.
     * KEY_SECRET is your Razorpay test secret.
     */
    
    private static final String KEY_ID =
            "rzp_test_TVu2yBjXobO3WP";

    private static final String KEY_SECRET =
            "HdRYiYNwdiJCamKmta4icCiI";


    /*
     * ============================================================
     * PAYMENT DATA
     * ============================================================
     */

    private double bookingAmount;

    private String venueName;
    private String sport;
    private String bookingDate;
    private String timeSlot;

    private int durationHours;
    private int playerCount;

    private String existingBookingId;


    /*
     * ============================================================
     * DEFAULT CONSTRUCTOR
     * ============================================================
     */

    public Razorpay() {

        this(
                0,
                "SportSync Venue",
                "Football",
                "",
                "",
                1,
                1,
                null
        );
    }


    /*
     * ============================================================
     * CONSTRUCTOR FROM PAYMENTVIEW
     * ============================================================
     */

    public Razorpay(
            double amount,
            String venueName,
            String sport,
            String bookingDate,
            String timeSlot,
            int durationHours,
            int playerCount,
            String existingBookingId
    ) {

        this.bookingAmount = amount;

        this.venueName = venueName;

        this.sport = sport;

        this.bookingDate = bookingDate;

        this.timeSlot = timeSlot;

        this.durationHours = durationHours;

        this.playerCount = playerCount;

        this.existingBookingId =
                existingBookingId;
    }


    /*
     * ============================================================
     * RAZORPAY JAVAFX PAGE
     * ============================================================
     */

    /**
     * SECURE PAYMENT PAGE (JavaFX).
     *
     * Same flow as before - the amount is turned into a hosted payment link
     * that opens in the system browser, and "View Booking Confirmation"
     * records the booking as paid - but laid out in the app's dark theme so it
     * no longer looks like a foreign white page.
     */
    public Parent getView() {
        final String TEXT = "#e6edf3", MUTED = "#8b949e", SURFACE = "#161b22", BORDER = "#30363d";

        // ---------- header ----------
        Label badge = new Label("SECURE CHECKOUT");
        badge.setStyle("-fx-background-color: #1a3a2a; -fx-text-fill: #3fb950; -fx-font-size: 11px;"
                + " -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 999;");

        Label titleLabel = new Label("Secure Payment");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        Label subtitle = new Label("Complete the payment in the secure page that opens in your browser, "
                + "then come back here to confirm your booking.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: " + MUTED + ";");

        // ---------- booking summary ----------
        VBox summary = new VBox(10);
        summary.setPadding(new Insets(18));
        summary.setStyle("-fx-background-color: " + SURFACE + "; -fx-border-color: " + BORDER + ";"
                + " -fx-background-radius: 14px; -fx-border-radius: 14px;");
        Label summaryTitle = new Label("Booking summary");
        summaryTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        summary.getChildren().add(summaryTitle);
        summary.getChildren().add(summaryRow("Venue", venueName, TEXT, MUTED));
        summary.getChildren().add(summaryRow("Sport", sport, TEXT, MUTED));
        if (bookingDate != null && !bookingDate.trim().isEmpty()) {
            summary.getChildren().add(summaryRow("Date", bookingDate, TEXT, MUTED));
        }
        if (timeSlot != null && !timeSlot.trim().isEmpty()) {
            summary.getChildren().add(summaryRow("Slot", timeSlot
                    + (durationHours > 1 ? "  (" + durationHours + " hours)" : ""), TEXT, MUTED));
        }
        if (playerCount > 0) {
            summary.getChildren().add(summaryRow("Players", String.valueOf(playerCount), TEXT, MUTED));
        }
        String who = AppSession.getDisplayName() == null || AppSession.getDisplayName().isBlank()
                ? "Guest" : AppSession.getDisplayName() + "  \u2022  " + AppSession.getEmail();
        Label payer = new Label(who);
        payer.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        summary.getChildren().add(payer);

        // ---------- amount ----------
        Label amountLabel = new Label("Amount to pay (\u20B9)");
        amountLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        TextField amountField = new TextField();
        if (bookingAmount > 0) {
            amountField.setText(String.valueOf((int) bookingAmount));
        }
        amountField.setPromptText("Enter amount");
        amountField.setMaxWidth(Double.MAX_VALUE);
        amountField.setStyle("-fx-background-color: #1c2333; -fx-text-fill: " + TEXT + ";"
                + " -fx-prompt-text-fill: #6e7681; -fx-border-color: " + BORDER + ";"
                + " -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 12 14; -fx-font-size: 16px;");

        Label status = new Label("");
        status.setWrapText(true);
        status.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        status.managedProperty().bind(status.textProperty().isNotEmpty()); // no empty gap until there is something to say
        status.visibleProperty().bind(status.textProperty().isNotEmpty());

        // ---------- actions ----------
        Button payButton = new Button("Proceed to Secure Payment");
        payButton.setMaxWidth(Double.MAX_VALUE);
        payButton.setMnemonicParsing(false);
        payButton.setStyle("-fx-background-color: #238636; -fx-text-fill: white; -fx-font-size: 15px;"
                + " -fx-font-weight: bold; -fx-padding: 12 28; -fx-background-radius: 10px; -fx-cursor: hand;");

        Button backButton = new Button("View Booking Confirmation");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMnemonicParsing(false);
        backButton.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-border-color: " + BORDER + ";"
                + " -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 24;"
                + " -fx-background-radius: 10px; -fx-border-radius: 10px; -fx-cursor: hand;");
        backButton.setOnAction(event -> {
            int amt = (int) bookingAmount;
            BookingModel booking;
            if (existingBookingId != null && !existingBookingId.trim().isEmpty()) {
                // Tournament entry fee? Confirm the team, then show its pass.
                com.sport.model.TournamentModel.TournamentRegistrationModel entry =
                        com.sport.controller.TournamentController.TournamentController.registrationForBooking(existingBookingId);
                if (entry != null) {
                    com.sport.controller.TournamentController.TournamentController.confirmPayment(existingBookingId);
                    booking = BookingController.getBookingById(existingBookingId);
                    if (booking != null) {
                        new PlayerBookingConfirmationView(booking).run();
                        return;
                    }
                }
                booking = BookingController.markBookingPaid(existingBookingId);
                if (booking == null) {
                    booking = BookingController.createBooking(
                            AppSession.getDisplayName(),
                            AppSession.getEmail(),
                            venueName, sport, bookingDate, timeSlot,
                            durationHours, playerCount, amt);
                }
            } else {
                booking = BookingController.createBooking(
                        AppSession.getDisplayName(),
                        AppSession.getEmail(),
                        venueName, sport, bookingDate, timeSlot,
                        durationHours, playerCount, amt);
            }
            if (booking == null) {
                // Somebody else took the hour (or a waitlisted player holds it) while this page was open:
                // never show an empty pass - explain and offer the waitlist instead.
                boolean held = com.sport.controller.WaitlistController.WaitlistController.isSlotHeld(venueName, bookingDate, timeSlot);
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
                com.sport.view.Shared.AppTheme.own(a);
                a.setTitle("Slot no longer available");
                a.setHeaderText(held ? "This hour is on hold for a waitlisted player" : "This hour was just booked by someone else");
                a.setContentText("Nothing was charged. Join the waitlist for " + timeSlot + " on " + bookingDate
                        + " and we'll book it for you automatically if it opens up.");
                a.showAndWait();
                com.sport.view.Shared.WaitlistJoinDialog.open(venueName, sport, bookingDate, timeSlot,
                        durationHours, playerCount, amt, () -> new com.sport.view.PlayerView.PlayerDashboardView().run());
                return;
            }
            new PlayerBookingConfirmationView(booking).run();
        });

        Label hint = new Label("After paying in the browser, click \"View Booking Confirmation\" to record the payment and get your digital pass.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");

        payButton.setOnAction(event -> {
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
            String amountText = amountField.getText();
            if (amountText == null || amountText.trim().isEmpty()) {
                status.setText("Please enter the amount.");
                return;
            }
            double amount;
            try {
                amount = Double.parseDouble(amountText.trim());
            } catch (NumberFormatException e) {
                status.setText("Amount must be a number.");
                return;
            }
            if (amount <= 0) {
                status.setText("Please enter a valid amount.");
                return;
            }
            payButton.setDisable(true);
            payButton.setText("Opening secure payment...");
            status.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
            status.setText("Creating your secure payment link...");

            Thread paymentThread = new Thread(() -> {
                try {
                    String paymentUrl = createPaymentLink(amount);
                    javafx.application.Platform.runLater(() -> {
                        boolean opened = openInBrowser(paymentUrl);
                        payButton.setDisable(false);
                        payButton.setText("Proceed to Secure Payment");
                        if (opened) {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #3fb950;");
                            status.setText("\u2713 Secure payment page opened in your browser. Finish the payment there, then click \"View Booking Confirmation\".");
                        } else {
                            status.setStyle("-fx-font-size: 12px; -fx-text-fill: #d29922;");
                            status.setText("Could not open your browser automatically. Open this link to pay: " + paymentUrl);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    javafx.application.Platform.runLater(() -> {
                        payButton.setDisable(false);
                        payButton.setText("Proceed to Secure Payment");
                        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #f85149;");
                        status.setText("Unable to start the secure payment. Check your internet connection and try again.");
                    });
                }
            }, "sportsync-payment-link");
            paymentThread.setDaemon(true);
            paymentThread.start();
        });

        // ---------- card ----------
        VBox card = new VBox(16, badge, titleLabel, subtitle, summary, amountLabel, amountField, payButton, status, backButton, hint);
        card.setPadding(new Insets(32));
        card.setMaxWidth(560);
        card.setStyle("-fx-background-color: #0f141b; -fx-border-color: " + BORDER + ";"
                + " -fx-background-radius: 18px; -fx-border-radius: 18px;");

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #0d1117;");
        return root;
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

    /** Opens the hosted payment page; falls back to JavaFX host services when AWT Desktop is unavailable. */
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


    /*
     * ============================================================
     * CREATE RAZORPAY PAYMENT LINK
     * ============================================================
     */

    private String createPaymentLink(
            double amount
    ) throws Exception {


        /*
         * Convert rupees to paise.
         *
         * Example:
         *
         * ₹1125
         *
         * becomes
         *
         * 112500 paise
         */

        long amountInPaise =
                Math.round(
                        amount * 100
                );


        /*
         * ========================================================
         * REQUEST BODY
         * ========================================================
         */

        JSONObject requestBody =
                new JSONObject();


        requestBody.put(
                "amount",
                amountInPaise
        );


        requestBody.put(
                "currency",
                "INR"
        );


        requestBody.put(
                "description",
                "SportSync Booking - "
                        + venueName
        );


        /*
         * ========================================================
         * BASIC AUTHENTICATION
         * ========================================================
         */

        String credentials =
                KEY_ID
                        + ":"
                        + KEY_SECRET;


        String encodedCredentials =
                Base64
                        .getEncoder()
                        .encodeToString(
                                credentials.getBytes(
                                        StandardCharsets.UTF_8
                                )
                        );


        /*
         * ========================================================
         * HTTP REQUEST
         * ========================================================
         */

        HttpRequest request =
                HttpRequest
                        .newBuilder()
                        .uri(
                                URI.create(
                                        "https://api.razorpay.com/v1/payment_links"
                                )
                        )
                        .header(
                                "Authorization",
                                "Basic "
                                        + encodedCredentials
                        )
                        .header(
                                "Content-Type",
                                "application/json"
                        )
                        .POST(
                                HttpRequest
                                        .BodyPublishers
                                        .ofString(
                                                requestBody
                                                        .toString()
                                        )
                        )
                        .build();


        /*
         * ========================================================
         * HTTP CLIENT
         * ========================================================
         */

        HttpClient client =
                HttpClient
                        .newHttpClient();


        /*
         * ========================================================
         * SEND REQUEST
         * ========================================================
         */

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse
                                .BodyHandlers
                                .ofString()
                );


        /*
         * Console output for debugging.
         */

        System.out.println(
                "Razorpay Response:"
        );

        System.out.println(
                response.body()
        );


        /*
         * ========================================================
         * CHECK RESPONSE
         * ========================================================
         */

        if (
                response.statusCode() < 200
                        ||
                response.statusCode() >= 300
        ) {

            throw new RuntimeException(
                    "Razorpay Error: "
                            + response.body()
            );
        }


        /*
         * ========================================================
         * PARSE RESPONSE
         * ========================================================
         */

        JSONObject responseJson =
                new JSONObject(
                        response.body()
                );


        /*
         * Razorpay Payment Link URL
         */

        return responseJson.getString(
                "short_url"
        );
    }
}
