package com.sport.dao.WeatherDao;

import com.sport.model.WeatherModel.WeatherModel;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

public class WeatherApiClient {

    private static final String ENV_KEY = "SPORTSYNC_WEATHER_KEY";
    private static final HashMap<String, WeatherModel> CACHE = new HashMap<>();
    private static final HashMap<String, Long> CACHE_TIME = new HashMap<>();
    private static final long TTL_MS = 10 * 60 * 1000;

    public static boolean isConfigured() {
        String key = System.getenv(ENV_KEY);
        return key != null && !key.trim().isEmpty();
    }

    public static synchronized WeatherModel fetch(String area) {
        String clean = area == null || area.trim().isEmpty() ? "Pune" : area.trim();
        WeatherModel byName = fetchImpl(clean, null);
        return byName;
    }

    /** Fetch weather for exact coordinates (from the venue\u2019s KYC Google Maps link). */
    public static synchronized WeatherModel fetch(double lat, double lon) {
        String key = String.format(java.util.Locale.ROOT, "%.5f,%.5f", lat, lon);
        return fetchImpl(key, new double[]{lat, lon});
    }

    private static synchronized WeatherModel fetchImpl(String clean, double[] coords) {

        WeatherModel cached = CACHE.get(clean);
        Long stamped = CACHE_TIME.get(clean);
        if (cached != null && stamped != null && System.currentTimeMillis() - stamped < TTL_MS) {
            return cached;
        }

        if (!isConfigured()) {
            return WeatherModel.unavailable();
        }

        WeatherModel result;
        if (coords != null) {
            result = httpGetCoords(coords[0], coords[1]);
        } else {
            result = httpGet(clean + ",IN");
        }
        if (!result.isAvailable()) {
            result = httpGet("Pune,IN");
        }

        if (result.isAvailable()) {
            CACHE.put(clean, result);
            CACHE_TIME.put(clean, System.currentTimeMillis());
        }
        return result;
    }

    private static WeatherModel httpGetCoords(double lat, double lon) {
        try {
            String key = System.getenv(ENV_KEY).trim();
            String url = "https://api.openweathermap.org/data/2.5/weather?lat="
                    + lat + "&lon=" + lon + "&units=metric&appid=" + key;
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            if (conn.getResponseCode() != 200) {
                return WeatherModel.unavailable();
            }
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }
            return parse(body.toString());
        } catch (Exception e) {
            System.out.println("Weather fetch failed for coords: " + e.getMessage());
            return WeatherModel.unavailable();
        }
    }

    private static WeatherModel httpGet(String query) {
        try {
            String key = System.getenv(ENV_KEY).trim();
            String url = "https://api.openweathermap.org/data/2.5/weather?q="
                    + java.net.URLEncoder.encode(query, StandardCharsets.UTF_8)
                    + "&units=metric&appid=" + key;

            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);

            int status = conn.getResponseCode();
            if (status != 200) {
                return WeatherModel.unavailable();
            }

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }

            return parse(body.toString());
        } catch (Exception e) {
            System.out.println("Weather fetch failed for " + query + ": " + e.getMessage());
            return WeatherModel.unavailable();
        }
    }

    private static WeatherModel parse(String json) {
        double temp = number(json, "\"temp\":");
        double feels = number(json, "\"feels_like\":");
        double wind = number(json, "\"speed\":") * 3.6;
        int humidity = (int) number(json, "\"humidity\":");
        String condition = text(json, "\"main\":\"");
        String description = text(json, "\"description\":\"");
        String city = text(json, "\"name\":\"");

        if (temp == Double.MIN_VALUE) {
            return WeatherModel.unavailable();
        }

        return new WeatherModel(temp, feels, humidity, wind,
                condition.isEmpty() ? "—" : condition,
                description.isEmpty() ? "—" : description,
                city.isEmpty() ? "Pune" : city,
                true);
    }

    private static double number(String json, String key) {
        int at = json.indexOf(key);
        if (at < 0) {
            return Double.MIN_VALUE;
        }
        int from = at + key.length();
        int to = from;
        while (to < json.length()
                && (Character.isDigit(json.charAt(to)) || "+-.eE".indexOf(json.charAt(to)) >= 0)) {
            to++;
        }
        try {
            return Double.parseDouble(json.substring(from, to));
        } catch (Exception e) {
            return Double.MIN_VALUE;
        }
    }

    private static String text(String json, String key) {
        int at = json.indexOf(key);
        if (at < 0) {
            return "";
        }
        int from = at + key.length();
        int to = json.indexOf('"', from);
        return to < 0 ? "" : json.substring(from, to);
    }
}