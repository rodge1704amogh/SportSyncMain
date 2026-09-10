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
import javafx.scene.control.Alert;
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

    public Parent getView() {

        /* ===== SportSync back button (start) ===== */
        Button backButton = new Button("View Booking Confirmation");
        backButton.setStyle(
                "-fx-background-color: #238636;"
                + " -fx-text-fill: white;"
                + " -fx-font-size: 14px;"
                + " -fx-font-weight: bold;"
                + " -fx-padding: 9 24 9 24;"
                + " -fx-background-radius: 8px;");
        backButton.setOnAction(event -> {
            int amt = (int) bookingAmount;

            BookingModel booking;
            if (existingBookingId != null && !existingBookingId.trim().isEmpty()) {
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

            new PlayerBookingConfirmationView(booking).run();
        });
        /* ===== SportSync back button (end) ===== */

        Label titleLabel =
                new Label(
                        "Razorpay Payment"
                );

        titleLabel.setStyle(
                "-fx-font-size: 28px;"
                        + "-fx-font-weight: bold;"
        );


        Label venueLabel =
                new Label(
                        "SportSync Booking"
                );

        venueLabel.setStyle(
                "-fx-font-size: 18px;"
                        + "-fx-font-weight: bold;"
        );


        Label detailsLabel =
                new Label(
                        venueName
                                + " • "
                                + sport
                );

        detailsLabel.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-text-fill: #6b7280;"
        );


        Label amountLabel =
                new Label(
                        "Enter Amount"
                );


        TextField amountField =
                new TextField();


        /*
         * Automatically put the amount received
         * from PaymentView into the Razorpay page.
         */

        if (bookingAmount > 0) {

            amountField.setText(
                    String.valueOf(
                            (int) bookingAmount
                    )
            );
        }


        amountField.setPromptText(
                "Enter amount"
        );


        amountField.setMaxWidth(
                320
        );


        amountField.setStyle(
                "-fx-padding: 12px;"
                        + "-fx-font-size: 15px;"
        );


        /*
         * ========================================================
         * PAY NOW BUTTON
         * ========================================================
         */

        Button payButton =
                new Button(
                        "Pay Now"
                );


        payButton.setStyle(
                "-fx-background-color: #2563EB;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 16px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 12px 40px;"
                        + "-fx-background-radius: 8px;"
        );


        payButton.setOnAction(
                event -> {

                    try {

                        /*
                         * Read amount
                         */

                        String amountText =
                                amountField
                                        .getText();


                        /*
                         * Validate empty amount
                         */

                        if (
                                amountText == null
                                        ||
                                amountText
                                        .trim()
                                        .isEmpty()
                        ) {

                            showError(
                                    "Please enter amount"
                            );

                            return;
                        }


                        /*
                         * Convert amount
                         */

                        double amount =
                                Double.parseDouble(
                                        amountText
                                );


                        /*
                         * Validate amount
                         */

                        if (amount <= 0) {

                            showError(
                                    "Please enter valid amount"
                            );

                            return;
                        }


                        /*
                         * Disable button while
                         * Razorpay link is created.
                         */

                        payButton.setDisable(
                                true
                        );

                        payButton.setText(
                                "Opening Razorpay..."
                        );


                        /*
                         * Razorpay API call should
                         * NOT block JavaFX UI thread.
                         */

                        Thread paymentThread =
                                new Thread(
                                        () -> {

                                            try {

                                                /*
                                                 * Create Razorpay
                                                 * payment link.
                                                 */

                                                String paymentUrl =
                                                        createPaymentLink(
                                                                amount
                                                        );


                                                /*
                                                 * Open browser on
                                                 * JavaFX thread.
                                                 */

                                                javafx.application
                                                        .Platform
                                                        .runLater(
                                                                () -> {

                                                                    try {

                                                                        Desktop
                                                                                .getDesktop()
                                                                                .browse(
                                                                                        new URI(
                                                                                                paymentUrl
                                                                                        )
                                                                                );


                                                                        payButton
                                                                                .setDisable(
                                                                                        false
                                                                                );


                                                                        payButton
                                                                                .setText(
                                                                                        "Pay Now"
                                                                                );


                                                                    } catch (
                                                                            Exception e
                                                                    ) {

                                                                        e.printStackTrace();

                                                                        showError(
                                                                                "Unable to open Razorpay checkout."
                                                                        );

                                                                        payButton
                                                                                .setDisable(
                                                                                        false
                                                                                );

                                                                        payButton
                                                                                .setText(
                                                                                        "Pay Now"
                                                                                );
                                                                    }
                                                                }
                                                        );


                                            } catch (
                                                    Exception e
                                            ) {

                                                e.printStackTrace();


                                                javafx.application
                                                        .Platform
                                                        .runLater(
                                                                () -> {

                                                                    showError(
                                                                            "Unable to start Razorpay payment."
                                                                    );


                                                                    payButton
                                                                            .setDisable(
                                                                                    false
                                                                            );


                                                                    payButton
                                                                            .setText(
                                                                                    "Pay Now"
                                                                            );
                                                                }
                                                        );
                                            }
                                        }
                                );


                        paymentThread.setDaemon(
                                true
                        );


                        paymentThread.start();


                    } catch (
                            NumberFormatException e
                    ) {

                        showError(
                                "Amount must be a number"
                        );


                    } catch (
                            Exception e
                    ) {

                        e.printStackTrace();

                        showError(
                                "Unable to start payment"
                        );
                    }
                }
        );


        /*
         * ========================================================
         * ROOT
         * ========================================================
         */

        VBox root =
                new VBox(
                        20,
                        backButton,
                        titleLabel,
                        venueLabel,
                        detailsLabel,
                        amountLabel,
                        amountField,
                        payButton
                );


        root.setAlignment(
                Pos.CENTER
        );


        root.setPadding(
                new Insets(40)
        );


        root.setStyle(
                "-fx-background-color: #F5F7FB;"
        );


        return root;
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


    /*
     * ============================================================
     * ERROR ALERT
     * ============================================================
     */

    private void showError(
            String message
    ) {

        Alert alert =
                new Alert(
                        Alert.AlertType.ERROR
                );


        alert.setTitle(
                "Payment Error"
        );


        alert.setHeaderText(
                null
        );


        alert.setContentText(
                message
        );


        alert.showAndWait();
    }
}