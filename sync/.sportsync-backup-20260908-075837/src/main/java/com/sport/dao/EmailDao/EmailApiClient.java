package com.sport.dao.EmailDao;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class EmailApiClient {

    private static final String ENDPOINT = "https://api.brevo.com/v3/smtp/email";

    public static final String KEY_VAR = "SPORTSYNC_EMAIL_KEY";
    public static final String FROM_VAR = "SPORTSYNC_EMAIL_FROM";

    /** Last outcome per recipient+subject is not kept; these counters feed the console status line. */
    private static volatile long sentCount = 0;
    private static volatile long failedCount = 0;
    private static volatile String lastError = null;
    private static volatile long lastSentAt = 0L;

    /**
     * Configured when both the Brevo API key and a sender address are available
     * through {@link com.sport.util.AppConfig} (JVM property, environment variable
     * or a {@code sportsync.env} file next to pom.xml). Previously only the process
     * environment was consulted, so launching from VS Code / {@code mvn javafx:run}
     * without exporting the variables silently disabled every e-mail.
     */
    public static boolean isConfigured() {
        String key = com.sport.util.AppConfig.get(KEY_VAR);
        String from = com.sport.util.AppConfig.get(FROM_VAR);
        return key != null && !key.trim().isEmpty()
                && from != null && from.contains("@");
    }

    public static String senderEmail() {
        String from = com.sport.util.AppConfig.get(FROM_VAR);
        return from == null ? "" : from.trim();
    }

    /** Human status for consoles: where the config comes from, or what is missing. */
    public static String status() {
        if (isConfigured()) {
            return "E-mail on \u2022 sender " + senderEmail() + " \u2022 key from "
                    + com.sport.util.AppConfig.sourceOf(KEY_VAR)
                    + (sentCount > 0 ? " \u2022 " + sentCount + " sent" : "")
                    + (failedCount > 0 ? " \u2022 " + failedCount + " failed" + (lastError != null ? " (" + lastError + ")" : "") : "");
        }
        boolean key = com.sport.util.AppConfig.has(KEY_VAR);
        boolean from = com.sport.util.AppConfig.get(FROM_VAR) != null && com.sport.util.AppConfig.get(FROM_VAR).contains("@");
        String missing = !key && !from ? KEY_VAR + " and " + FROM_VAR : !key ? KEY_VAR : FROM_VAR;
        return "E-mail off \u2022 set " + missing + " in "
                + com.sport.util.AppConfig.preferredFile().toAbsolutePath().normalize()
                + " (or export it) - in-app notifications still work";
    }

    public static long sentCount() {
        return sentCount;
    }

    public static long failedCount() {
        return failedCount;
    }

    public static String lastError() {
        return lastError;
    }

    public static long lastSentAt() {
        return lastSentAt;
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
            conn.setRequestProperty("api-key", com.sport.util.AppConfig.get(KEY_VAR).trim());
            conn.setRequestProperty("content-type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            try (OutputStream out = conn.getOutputStream()) {
                out.write(json.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            if (status == 200 || status == 201 || status == 202) {
                System.out.println("Email sent to " + to + " (" + subject + ")");
                sentCount++;
                lastSentAt = System.currentTimeMillis();
                return true;
            }
            String detail = "";
            try (java.io.InputStream err = conn.getErrorStream()) {
                if (err != null) {
                    detail = new String(err.readAllBytes(), StandardCharsets.UTF_8);
                    if (detail.length() > 160) {
                        detail = detail.substring(0, 160) + "\u2026";
                    }
                }
            } catch (Exception ignore) {
            }
            failedCount++;
            lastError = "HTTP " + status;
            System.out.println("Email send failed, HTTP " + status + (detail.isEmpty() ? "" : " - " + detail));
            return false;
        } catch (Exception e) {
            failedCount++;
            lastError = e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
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
