package com.sport.dao.EmailDao;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class EmailApiClient {

    private static final String ENDPOINT = "https://api.brevo.com/v3/smtp/email";

    public static boolean isConfigured() {
        String key = System.getenv("SPORTSYNC_EMAIL_KEY");
        String from = System.getenv("SPORTSYNC_EMAIL_FROM");
        return key != null && !key.trim().isEmpty()
                && from != null && from.contains("@");
    }

    public static String senderEmail() {
        return System.getenv("SPORTSYNC_EMAIL_FROM").trim();
    }

    public static synchronized boolean send(String to, String subject, String htmlBody) {
        if (!isConfigured() || to == null || !to.contains("@")) {
            return false;
        }

        try {
            String json = "{"
                    + "\"sender\":{\"name\":\"SportSync\",\"email\":\"" + esc(senderEmail()) + "\"},"
                    + "\"to\":[{\"email\":\"" + esc(to) + "\"}],"
                    + "\"subject\":\"" + esc(subject) + "\","
                    + "\"htmlContent\":\"" + esc(htmlBody) + "\""
                    + "}";

            HttpURLConnection conn = (HttpURLConnection) new URL(ENDPOINT).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("api-key", System.getenv("SPORTSYNC_EMAIL_KEY").trim());
            conn.setRequestProperty("content-type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            try (OutputStream out = conn.getOutputStream()) {
                out.write(json.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            if (status == 200 || status == 201) {
                System.out.println("Email sent to " + to + " (" + subject + ")");
                return true;
            }
            System.out.println("Email send failed, HTTP " + status);
            return false;
        } catch (Exception e) {
            System.out.println("Email send error: " + e.getMessage());
            return false;
        }
    }

    private static String esc(String value) {
        return value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
