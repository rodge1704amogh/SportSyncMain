package com.sport.dao.AiDao;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class AiApiClient {

    private static final String[] GEMINI_MODELS = {"gemini-3.5-flash", "gemini-2.5-flash", "gemini-2.0-flash"};
    private static final String[] GROQ_MODELS = {"llama-3.3-70b-versatile", "openai/gpt-oss-20b"};

    private static final String QU = String.valueOf((char) 34);

    private static String qs(String s) {
        return QU + s + QU;
    }

    private static String kv(String key, String value) {
        return qs(key) + ":" + value;
    }

    public static boolean isConfigured() {
        String key = com.sport.util.AppConfig.get("SPORTSYNC_AI_KEY");
        return key != null && key.trim().length() > 20;
    }

    public static String ask(String prompt) {
        String key = com.sport.util.AppConfig.get("SPORTSYNC_AI_KEY");
        if (key == null || key.trim().isEmpty()) {
            return null;
        }

        key = key.trim();
        String reply = key.startsWith("gsk_") ? askGroq(key, prompt) : askGemini(key, prompt);

        if (reply == null) {
            return null;
        }

        reply = reply.trim();
        return reply.isEmpty() ? null : reply;
    }

    private static String askGemini(String key, String prompt) {
        String textPair = kv("text", json(prompt));
        String body = "{" + kv("contents", "[{" + kv("parts", "[{" + textPair + "}]") + "}]")
                + "," + kv("generationConfig", "{" + kv("temperature", "0.2") + "," + kv("maxOutputTokens", "400") + "}}");

        for (String model : GEMINI_MODELS) {
            try {
                String response = post(
                        "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent",
                        "x-goog-api-key", key, body);

                if (response == null || retryable(response)) {
                    continue;
                }
                if (response.startsWith("HTTP_")) {
                    System.out.println("Gemini " + model + " rejected: " + response);
                    return null;
                }

                String text = extract(response, QU + "text" + QU + ":" + QU);
                if (text != null && !text.isEmpty()) {
                    return text;
                }
                System.out.println("Gemini " + model + " returned no text");
            } catch (Exception e) {
                System.out.println("Gemini " + model + " request failed: " + e.getMessage());
            }
        }
        return null;
    }

    private static String askGroq(String key, String prompt) {
        for (String model : GROQ_MODELS) {
            String body = "{" + kv("model", qs(model))
                    + "," + kv("messages", "[{" + kv("role", qs("user")) + "," + kv("content", json(prompt)) + "}]")
                    + "," + kv("temperature", "0.2") + "," + kv("max_tokens", "400") + "}";

            try {
                String response = post("https://api.groq.com/openai/v1/chat/completions",
                        "Authorization", "Bearer " + key, body);

                if (response == null || retryable(response)) {
                    continue;
                }
                if (response.startsWith("HTTP_")) {
                    System.out.println("Groq " + model + " rejected: " + response);
                    return null;
                }

                String text = extract(response, QU + "content" + QU + ":" + QU);
                if (text != null && !text.isEmpty()) {
                    return text;
                }
                System.out.println("Groq " + model + " returned no text");
            } catch (Exception e) {
                System.out.println("Groq " + model + " request failed: " + e.getMessage());
            }
        }
        return null;
    }

    private static boolean retryable(String response) {
        return response.startsWith("HTTP_404")
                || response.startsWith("HTTP_429")
                || response.startsWith("HTTP_500")
                || response.startsWith("HTTP_503");
    }

    private static String post(String url, String headerName, String headerValue, String body) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty(headerName, headerValue);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(25000);
            conn.setDoOutput(true);

            try (OutputStream out = conn.getOutputStream()) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            if (stream != null) {
                byte[] chunk = new byte[8192];
                int read;
                while ((read = stream.read(chunk)) > 0) {
                    buffer.write(chunk, 0, read);
                }
            }

            String text = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
            if (code != 200) {
                return "HTTP_" + code + " " + text.substring(0, Math.min(200, text.length()));
            }
            return text;
        } catch (Exception e) {
            System.out.println("AI request failed (" + url + "): " + e.getMessage());
            return null;
        }
    }

    private static String extract(String body, String marker) {
        int at = body.indexOf(marker);
        if (at < 0) {
            return null;
        }

        StringBuilder value = new StringBuilder();
        int i = at + marker.length();
        while (i < body.length()) {
            char c = body.charAt(i);
            if (c == (char) 92 && i + 1 < body.length()) {
                char next = body.charAt(i + 1);
                if (next == 'n') {
                    value.append((char) 10);
                } else if (next == 't') {
                    value.append((char) 9);
                } else {
                    value.append(next);
                }
                i += 2;
            } else if (c == QU.charAt(0)) {
                break;
            } else {
                value.append(c);
                i++;
            }
        }
        return value.toString();
    }

    private static String json(String text) {
        String bs = String.valueOf((char) 92);
        String nl = String.valueOf((char) 10);
        String cr = String.valueOf((char) 13);
        String tab = String.valueOf((char) 9);
        return QU + text.replace(bs, bs + bs).replace(QU, bs + QU).replace(nl, bs + "n")
                .replace(cr, "").replace(tab, bs + "t") + QU;
    }
}
