package com.sport.dao.PaymentDao;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Razorpay {

    private static final String KEY_ID = System.getenv("SPORTSYNC_RAZORPAY_KEY_ID");
    private static final String KEY_SECRET = System.getenv("SPORTSYNC_RAZORPAY_KEY_SECRET");

    private static String lastLinkId;

    public static boolean isConfigured() {
        return KEY_ID != null && KEY_ID.startsWith("rzp_")
                && KEY_SECRET != null && !KEY_SECRET.trim().isEmpty();
    }

    public static boolean hasLink() {
        return lastLinkId != null && !lastLinkId.isEmpty();
    }

    public static String createPaymentLink(double amount) throws Exception {
        return createPaymentLink(amount, "SportSync booking payment");
    }

    public static String createPaymentLink(double amount, String description) throws Exception {
        long amountInPaise = Math.round(amount * 100);

        String QU = String.valueOf((char) 34);
        String safeDescription = description == null
                ? "SportSync booking payment"
                : description.replace(QU, "");

        String requestBody = "{"
                + QU + "amount" + QU + ":" + amountInPaise + ","
                + QU + "currency" + QU + ":" + QU + "INR" + QU + ","
                + QU + "description" + QU + ":" + QU + safeDescription + QU
                + "}";

        String credentials = KEY_ID + ":" + KEY_SECRET;

        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.razorpay.com/v1/payment_links"))
                .header("Authorization", "Basic " + encodedCredentials)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("Razorpay Response : " + response.body());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Razorpay Error : " + response.body());
        }

        lastLinkId = extract(response.body(), "id");
        return extract(response.body(), "short_url");
    }

    public static String fetchLinkStatus() {
        try {
            if (!hasLink()) {
                return null;
            }

            String credentials = KEY_ID + ":" + KEY_SECRET;

            String encodedCredentials = Base64.getEncoder()
                    .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/payment_links/" + lastLinkId))
                    .header("Authorization", "Basic " + encodedCredentials)
                    .GET()
                    .build();

            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return null;
            }

            return extract(response.body(), "status");
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isPaid() {
        return "paid".equalsIgnoreCase(fetchLinkStatus());
    }

    private static String extract(String body, String key) {
        String QU = String.valueOf((char) 34);
        String marker = QU + key + QU + ":" + QU;
        int at = body.indexOf(marker);
        if (at < 0) {
            return null;
        }
        int from = at + marker.length();
        int to = body.indexOf(QU, from);
        return to < 0 ? null : body.substring(from, to);
    }
}
