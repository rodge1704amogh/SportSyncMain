package com.sport.dao.PaymentDao;

import java.awt.Desktop;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.JSONObject;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Razorpay payment gateway integration for SportSync.
 *
 * <p>Provides:
 * <ul>
 *   <li>A static service layer: {@link #isConfigured()}, {@link #createPaymentLink(double, String)},
 *       {@link #fetchLinkStatus(String)}, {@link #isPaid(String)}.</li>
 *   <li>A JavaFX checkout page ({@link #getView()}) that opens the Razorpay payment
 *       link in the browser, lets the player verify the payment, and fires the
 *       {@code onSuccess} callback once the payment is confirmed.</li>
 * </ul>
 *
 * <p>Keys are read from the environment variables
 * {@code SPORTSYNC_RAZORPAY_KEY_ID} and {@code SPORTSYNC_RAZORPAY_KEY_SECRET}.
 * If they are not set, the bundled TEST keys are used so the app still runs in
 * development. Never commit live keys.
 */
public class Razorpay {

    // ----------------------------------------------------------------------
    // Credentials
    // ----------------------------------------------------------------------

    private static final String ENV_KEY_ID = "SPORTSYNC_RAZORPAY_KEY_ID";
    private static final String ENV_KEY_SECRET = "SPORTSYNC_RAZORPAY_KEY_SECRET";

    /** Reason the most recent payment-link creation failed (empty = none). Shown so the user knows why no browser opened. */
    private static String lastLinkError = "";

    /** Real id (plink_...) of the most recently created payment link; used to poll its status. */
    private static String lastCreatedLinkId = null;

    /** Human-readable reason the last link creation failed ("" when it succeeded or was not attempted). */
    public static String lastLinkError() {
        return lastLinkError == null ? "" : lastLinkError;
    }

    // Fallback TEST credentials (development only). Override with env vars in production.
    private static final String TEST_KEY_ID = "rzp_test_TVu2yBjXobO3WP";
    private static final String TEST_KEY_SECRET = "HdRYiYNwdiJCamKmta4icCiI";

    private static String keyId() {
        String id = System.getenv(ENV_KEY_ID);
        return (id == null || id.trim().isEmpty()) ? TEST_KEY_ID : id.trim();
    }

    private static String keySecret() {
        String secret = System.getenv(ENV_KEY_SECRET);
        return (secret == null || secret.trim().isEmpty()) ? TEST_KEY_SECRET : secret.trim();
    }

    /** True if the keys are being supplied via environment variables (and not the bundled test keys). */
    private static boolean keysFromEnv() {
        String id = System.getenv(ENV_KEY_ID);
        String secret = System.getenv(ENV_KEY_SECRET);
        return (id != null && !id.trim().isEmpty()) || (secret != null && !secret.trim().isEmpty());
    }

    /** Safe-to-display key id, e.g. rzp_test_…O3WP — never reveals the secret. */
    private static String maskedKeyId() {
        String id = keyId();
        if (id == null || id.isEmpty()) return "(none)";
        if (id.length() <= 9) return id;
        return id.substring(0, 9) + "\u2026" + id.substring(Math.max(9, id.length() - 4));
    }

    /** Pull Razorpay\u2019s own error description out of the JSON body, if present. */
    private static String parseError(String body) {
        try {
            JSONObject j = new JSONObject(body == null ? "{}" : body);
            JSONObject err = j.optJSONObject("error");
            if (err != null) {
                String desc = err.optString("description", "");
                if (desc != null && !desc.isEmpty()) return desc;
            }
        } catch (Exception ignored) { }
        return "";
    }

    /** True when usable Razorpay credentials are available. */
    public static boolean isConfigured() {
        String id = keyId();
        String secret = keySecret();
        return id != null && id.startsWith("rzp_")
                && secret != null && !secret.trim().isEmpty();
    }

    // ----------------------------------------------------------------------
    // Static service layer (blocking HTTP — call from a background thread)
    // ----------------------------------------------------------------------

    /**
     * Creates a Razorpay payment link and returns its short URL.
     * BLOCKING network call — do not invoke on the JavaFX Application Thread.
     *
     * @return the payment URL, or {@code null} if the gateway is unreachable / not configured.
     */
    public static String createPaymentLink(double amount, String description) {
        lastLinkError = "";
        if (!isConfigured()) {
            lastLinkError = "Razorpay keys are not configured (set SPORTSYNC_RAZORPAY_KEY_ID and SPORTSYNC_RAZORPAY_KEY_SECRET).";
            return null;
        }

        try {
            long amountInPaise = Math.round(amount * 100);

            JSONObject requestBody = new JSONObject();
            requestBody.put("amount", amountInPaise);
            requestBody.put("currency", "INR");
            requestBody.put("description",
                    description == null || description.trim().isEmpty()
                            ? "SportSync booking payment"
                            : description);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/payment_links"))
                    .header("Authorization", basicAuth())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Razorpay link response: " + response.body());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.out.println("Razorpay link creation failed (" + response.statusCode() + ") body=" + response.body());
                String source = keysFromEnv() ? "your SPORTSYNC_RAZORPAY_* environment variables" : "the bundled TEST keys";
                String gatewayMsg = parseError(response.body());
                if (response.statusCode() == 401 || response.statusCode() == 403) {
                    lastLinkError = "Razorpay rejected the key (HTTP " + response.statusCode()
                            + "). Using key " + maskedKeyId() + " from " + source + "."
                            + (keysFromEnv()
                                ? " Those env vars hold bad/placeholder values \u2014 unset them (on macOS: unset SPORTSYNC_RAZORPAY_KEY_ID SPORTSYNC_RAZORPAY_KEY_SECRET) to use the built-in working test keys, then restart."
                                : " The bundled test keys were refused; set your own Razorpay TEST keys in SPORTSYNC_RAZORPAY_KEY_ID and SPORTSYNC_RAZORPAY_KEY_SECRET and restart.")
                            + (gatewayMsg.isEmpty() ? "" : " Razorpay says: " + gatewayMsg);
                } else {
                    lastLinkError = "Razorpay returned HTTP " + response.statusCode() + "."
                            + (gatewayMsg.isEmpty() ? " Check your network and Razorpay dashboard." : " Razorpay says: " + gatewayMsg);
                }
                return null;
            }

            JSONObject created = new JSONObject(response.body());
            lastCreatedLinkId = created.optString("id", null);
            String shortUrl = created.optString("short_url", null);
            System.out.println("Razorpay link id=" + lastCreatedLinkId + " url=" + shortUrl);
            return shortUrl;

        } catch (Exception e) {
            System.out.println("Razorpay link creation error: " + e.getMessage());
            lastLinkError = "Network/API error while contacting Razorpay: "
                    + e.getClass().getSimpleName() + " (" + e.getMessage() + "). Check your internet connection.";
            return null;
        }
    }

    /**
     * Fetches the status of a payment link.
     * BLOCKING network call — do not invoke on the JavaFX Application Thread.
     *
     * @return status string (e.g. "created", "paid", "cancelled") or {@code null} on failure.
     */
    public static String fetchLinkStatus(String linkId) {
        if (!isConfigured() || linkId == null || linkId.trim().isEmpty()) {
            return null;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/payment_links/" + linkId.trim()))
                    .header("Authorization", basicAuth())
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return null;
            }

            return new JSONObject(response.body()).optString("status", null);

        } catch (Exception e) {
            System.out.println("Razorpay status fetch error: " + e.getMessage());
            return null;
        }
    }

    /** True when the given payment link is marked PAID. BLOCKING. */
    public static boolean isPaid(String linkId) {
        return "paid".equalsIgnoreCase(fetchLinkStatus(linkId));
    }

    private static String basicAuth() {
        String credentials = keyId() + ":" + keySecret();
        return "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Opens a URL in the system default browser, cross-platform. Safe to call from a BACKGROUND thread.
     * Tries AWT {@link Desktop} first, then OS-specific commands as fallbacks.
     *
     * @return true if a launch was attempted successfully; false if everything failed — caller should show the link.
     */
    public static boolean openBrowser(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        final String u = url.trim();
        final String os = System.getProperty("os.name", "").toLowerCase();

        // 1. AWT Desktop.browse
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(new URI(u));
                    return true;
                }
            }
        } catch (Throwable t) {
            System.out.println("Desktop.browse failed, trying OS command: " + t);
        }

        // 2. OS-native launchers
        try {
            ProcessBuilder pb;
            if (os.contains("win")) {
                pb = new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", u);
            } else if (os.contains("mac")) {
                pb = new ProcessBuilder("/usr/bin/open", u);
            } else {
                pb = new ProcessBuilder("xdg-open", u);
            }
            pb.redirectErrorStream(true);
            pb.start();
            return true;
        } catch (Throwable t) {
            System.out.println("OS browser command failed: " + t);
        }

        // 3. Windows last-resort via cmd
        try {
            if (os.contains("win")) {
                new ProcessBuilder("cmd", "/c", "start", "", u).start();
                return true;
            }
        } catch (Throwable t) {
            System.out.println("cmd start failed: " + t);
        }
        return false;
    }

    // ----------------------------------------------------------------------
    // Booking data passed from PaymentView
    // ----------------------------------------------------------------------

    private final double bookingAmount;
    private final String venueName;
    private final String sport;
    private final String bookingDate;
    private final String timeSlot;
    private final int durationHours;
    private final int playerCount;
    private final String existingBookingId;

    /** Fired on the JavaFX thread after payment is confirmed (real or demo). */
    private Runnable onSuccess;
    /** Fired on the JavaFX thread when the player cancels / goes back. */
    private Runnable onCancel;

    /** Runtime link info for this checkout. */
    private String currentLinkUrl;
    private String currentLinkId;
    /** The real Razorpay payment-link id (plink_...) from the API; needed for status polling. */
    private String createdLinkId;

    public Razorpay() {
        this(0, "SportSync Venue", "Football", "", "", 1, 1, null);
    }

    public Razorpay(double amount, String venueName, String sport, String bookingDate,
                    String timeSlot, int durationHours, int playerCount, String existingBookingId) {
        this.bookingAmount = amount;
        this.venueName = venueName;
        this.sport = sport;
        this.bookingDate = bookingDate;
        this.timeSlot = timeSlot;
        this.durationHours = durationHours;
        this.playerCount = playerCount;
        this.existingBookingId = existingBookingId;
    }

    public Razorpay setOnSuccess(Runnable callback) {
        this.onSuccess = callback;
        return this;
    }

    public Razorpay setOnCancel(Runnable callback) {
        this.onCancel = callback;
        return this;
    }

    // ----------------------------------------------------------------------
    // JavaFX checkout page
    // ----------------------------------------------------------------------

    public Parent getView() {

        Label titleLabel = new Label("Secure Checkout");
        titleLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #c9d1d9;");

        Label venueLabel = new Label("SportSync Booking");
        venueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #58a6ff;");

        Label detailsLabel = new Label(venueName + "  •  " + sport
                + (bookingDate == null || bookingDate.isEmpty() ? "" : "  •  " + bookingDate)
                + (timeSlot == null || timeSlot.isEmpty() ? "" : "  •  " + timeSlot));
        detailsLabel.setWrapText(true);
        detailsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #8b949e;");

        Label amountCaption = new Label("Amount payable");
        amountCaption.setStyle("-fx-font-size: 13px; -fx-text-fill: #8b949e;");

        Label amountLabel = new Label("₹" + (bookingAmount > 0 ? (int) bookingAmount : 0));
        amountLabel.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #3fb950;");

        Label statusLabel = new Label("");
        statusLabel.setWrapText(true);
        statusLabel.setMinHeight(70);
        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #8b949e;");

        Button payButton = new Button("Proceed to Pay  ₹" + (bookingAmount > 0 ? (int) bookingAmount : 0));
        stylePrimary(payButton);
        payButton.setMaxWidth(Double.MAX_VALUE);

        Button verifyButton = new Button("I've Paid — Verify & Confirm Booking");
        styleSuccess(verifyButton);
        verifyButton.setMaxWidth(Double.MAX_VALUE);
        verifyButton.setDisable(true);
        verifyButton.setVisible(false);

        Hyperlink openLink = new Hyperlink("↻  Razorpay did not open? Click here to open the payment page");
        openLink.setWrapText(true);
        openLink.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 13px; -fx-padding: 0;");
        openLink.setVisible(false);
        openLink.setManaged(false);
        openLink.setOnAction(ev -> {
            if (currentLinkUrl != null) {
                final String u = currentLinkUrl;
                Thread bt = new Thread(() -> openBrowser(u));
                bt.setDaemon(true);
                bt.start();
            }
        });

        Button backButton = new Button("← Back");
        styleGhost(backButton);
        backButton.setOnAction(e -> {
            if (onCancel != null) {
                onCancel.run();
            }
        });

        // --- Pay: create link (background) then open browser ---
        payButton.setOnAction(e -> {
            payButton.setDisable(true);
            payButton.setText("Processing...");
            statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #58a6ff;");
            statusLabel.setText("Contacting Razorpay and opening your bank's secure page...");

            Thread t = new Thread(() -> {
                String url = null;
                if (isConfigured()) {
                    url = createPaymentLink(bookingAmount, "SportSync booking - " + venueName);
                } else {
                    lastLinkError = "Razorpay keys are not configured (set SPORTSYNC_RAZORPAY_KEY_ID and SPORTSYNC_RAZORPAY_KEY_SECRET).";
                }
                final String realLinkId = url == null ? null : lastCreatedLinkId;
                lastCreatedLinkId = null;

                // Open the browser ON THIS BACKGROUND THREAD (never block the JavaFX UI thread).
                boolean browserOpened = false;
                if (url != null) {
                    browserOpened = openBrowser(url);
                }

                final String linkUrl = url;
                final String err = lastLinkError();
                final boolean opened = browserOpened;
                createdLinkId = realLinkId;
                Platform.runLater(() -> {
                    payButton.setDisable(false);
                    payButton.setText("Proceed to Pay  ₹" + (bookingAmount > 0 ? (int) bookingAmount : 0));

                    if (linkUrl == null) {
                        // No live link could be created — so there is genuinely no browser page to open. Be explicit.
                        openLink.setVisible(false);
                        openLink.setManaged(false);
                        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #d29922;");
                        statusLabel.setText("Could not open the Razorpay window: no live payment link was created."
                                + (err != null && !err.isEmpty() ? "  " + err : "")
                                + "  Using DEMO checkout — tap the green button below to simulate a successful payment. To use the real Razorpay browser page, set your Razorpay TEST keys in SPORTSYNC_RAZORPAY_KEY_ID and SPORTSYNC_RAZORPAY_KEY_SECRET and restart the app.");
                        verifyButton.setText("Simulate Successful Payment (Demo)");
                        currentLinkUrl = null;
                        currentLinkId = null;
                        verifyButton.setVisible(true);
                        verifyButton.setDisable(false);
                        return;
                    }

                    currentLinkUrl = linkUrl;
                    // Poll by the real Razorpay link id (plink_...); the short-url token 404s on the status API.
                    currentLinkId = (createdLinkId != null && !createdLinkId.trim().isEmpty())
                            ? createdLinkId : extractLinkId(linkUrl);

                    openLink.setVisible(true);
                    openLink.setManaged(true);
                    verifyButton.setText("I've Paid — Verify & Confirm Booking");
                    verifyButton.setVisible(true);
                    verifyButton.setDisable(false);

                    if (opened) {
                        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #3fb950;");
                        statusLabel.setText("Razorpay opened in your browser. Complete the payment there, then come back and tap ‘Verify & Confirm Booking’. If it did not appear, use the link below: " + linkUrl);
                    } else {
                        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #d29922;");
                        statusLabel.setText("We could not auto-open your browser. Click the blue link below to pay, then return and tap ‘Verify & Confirm Booking’: " + linkUrl);
                    }
                });
            });
            t.setDaemon(true);
            t.start();
        });

        // --- Verify: poll status (background), then fire success ---
        verifyButton.setOnAction(e -> {
            verifyButton.setDisable(true);
            verifyButton.setText("Verifying payment...");
            statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #58a6ff;");
            statusLabel.setText("Checking payment status with Razorpay...");

            // Demo mode (no link was created): confirm immediately.
            if (currentLinkId == null) {
                confirmSuccess(statusLabel, verifyButton);
                return;
            }

            Thread t = new Thread(() -> {
                boolean paid = false;
                for (int i = 0; i < 15 && !paid; i++) {
                    paid = isPaid(currentLinkId);
                    if (!paid) {
                        try {
                            Thread.sleep(3000);
                        } catch (InterruptedException ignored) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }

                final boolean ok = paid;
                Platform.runLater(() -> {
                    if (!ok) {
                        verifyButton.setDisable(false);
                        verifyButton.setText("I've Paid — Verify & Confirm Booking");
                        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #d29922;");
                        statusLabel.setText("Payment not detected yet. Finish paying in your browser, then tap Verify again.");
                        return;
                    }
                    confirmSuccess(statusLabel, verifyButton);
                });
            });
            t.setDaemon(true);
            t.start();
        });

        VBox card = new VBox(14,
                venueLabel,
                detailsLabel,
                amountCaption,
                amountLabel,
                payButton,
                openLink,
                verifyButton,
                statusLabel);
        card.setPadding(new Insets(28));
        card.setMaxWidth(560);
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d;"
                + " -fx-background-radius: 14px; -fx-border-radius: 14px;");

        VBox root = new VBox(20, backButton, titleLabel, card);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #0d1117;");

        HBox wrap = new HBox(root);
        wrap.setAlignment(Pos.CENTER);
        wrap.setStyle("-fx-background-color: #0d1117;");
        return wrap;
    }

    /** Runs on the JavaFX thread once payment is confirmed. */
    private void confirmSuccess(Label statusLabel, Button verifyButton) {
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #3fb950;");
        statusLabel.setText("✓ Payment successful! Confirming your booking...");
        verifyButton.setDisable(true);
        verifyButton.setText("Payment Confirmed");

        if (onSuccess != null) {
            onSuccess.run();
        }
    }

    /** Payment link short_url looks like https://rzp.io/i/PlinkXXXX — extract the id segment. */
    private static String extractLinkId(String shortUrl) {
        if (shortUrl == null) {
            return null;
        }
        String trimmed = shortUrl.trim();
        int slash = trimmed.lastIndexOf('/');
        String id = slash >= 0 ? trimmed.substring(slash + 1) : trimmed;
        // Razorpay short URLs map to "plink_..." ids; the short token is accepted
        // by the payment_links status endpoint for links created in this session.
        return id.isEmpty() ? null : id;
    }

    // ----------------------------------------------------------------------
    // Styling helpers
    // ----------------------------------------------------------------------

    private void stylePrimary(Button b) {
        b.setStyle("-fx-background-color: #1f6feb; -fx-text-fill: white; -fx-font-size: 15px;"
                + " -fx-font-weight: bold; -fx-padding: 13 30 13 30; -fx-background-radius: 9px;"
                + " -fx-cursor: hand;");
    }

    private void styleSuccess(Button b) {
        b.setStyle("-fx-background-color: #238636; -fx-text-fill: white; -fx-font-size: 15px;"
                + " -fx-font-weight: bold; -fx-padding: 13 30 13 30; -fx-background-radius: 9px;"
                + " -fx-cursor: hand;");
    }

    private void styleGhost(Button b) {
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #8b949e; -fx-font-size: 13px;"
                + " -fx-padding: 6 10 6 10; -fx-cursor: hand;");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payment Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
