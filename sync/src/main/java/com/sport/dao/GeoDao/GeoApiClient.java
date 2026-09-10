package com.sport.dao.GeoDao;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

public class GeoApiClient {

    private static final String USER_AGENT = "SportSync-college-project/1.0 (educational demo)";
    private static final HashMap<String, double[]> GEO_CACHE = new HashMap<>();
    private static final HashMap<String, byte[]> TILE_CACHE = new HashMap<>();
    private static double[] userLocation;

    private static final double[][] FALLBACK = {
            {18.5590, 73.7799},
            {18.5074, 73.8077},
            {18.5913, 73.7389},
            {18.5679, 73.9143},
            {18.5362, 73.8939}
    };

    /**
     * Legacy entry point kept for callers that still pass a demo venue id.
     * Prefer {@link #locate(String, String)}, which never falls back to a
     * made-up position.
     */
    public static double[] geocode(String area, int venueId) {
        double[] located = locate(area, null);
        if (located != null) {
            return located;
        }
        return FALLBACK[venueId >= 1 && venueId <= 5 ? venueId - 1 : 0];
    }

    /**
     * Resolves the position of a venue from what its partner actually provided:
     * <ol>
     *   <li>coordinates embedded in the Google Maps link ({@code @18.55,73.77}, {@code q=18.55,73.77},
     *       {@code !3d18.55!4d73.77}) - exact, no network needed;</li>
     *   <li>the free-text address / area, geocoded (India-biased, then as-is);</li>
     * </ol>
     * Returns {@code null} when nothing could be resolved - callers must show
     * "location not available" rather than a guessed point.
     */
    public static double[] locate(String query, String mapsLink) {
        double[] fromLink = coordinatesFromLink(mapsLink);
        if (fromLink != null) {
            return fromLink;
        }
        String key = query == null ? "" : query.trim();
        if (key.isEmpty()) {
            return null;
        }
        synchronized (GEO_CACHE) {
            if (GEO_CACHE.containsKey(key)) {
                return GEO_CACHE.get(key);
            }
        }
        double[] result = httpGeocode(key.toLowerCase(java.util.Locale.ROOT).contains("india") ? key : key + ", India");
        if (result == null) {
            result = httpGeocode(key);
        }
        if (result == null && key.contains(",")) {
            // "Full address, Area" failed - try the coarser part alone.
            result = httpGeocode(key.substring(key.lastIndexOf(',') + 1).trim() + ", India");
        }
        if (result != null) {
            synchronized (GEO_CACHE) {
                GEO_CACHE.put(key, result);
            }
        }
        return result;
    }

    /** Pulls lat/lon out of a Google Maps URL when present; null otherwise (short goo.gl links carry none). */
    public static double[] coordinatesFromLink(String link) {
        if (link == null || link.trim().isEmpty()) {
            return null;
        }
        String s = link.trim();
        java.util.regex.Pattern[] patterns = {
                java.util.regex.Pattern.compile("@(-?\\d{1,2}\\.\\d+),(-?\\d{1,3}\\.\\d+)"),
                java.util.regex.Pattern.compile("[?&](?:q|query|ll|center|destination)=(-?\\d{1,2}\\.\\d+)\\s*,\\s*(-?\\d{1,3}\\.\\d+)"),
                java.util.regex.Pattern.compile("!3d(-?\\d{1,2}\\.\\d+)!4d(-?\\d{1,3}\\.\\d+)")
        };
        for (java.util.regex.Pattern p : patterns) {
            java.util.regex.Matcher m = p.matcher(s);
            if (m.find()) {
                try {
                    double lat = Double.parseDouble(m.group(1));
                    double lon = Double.parseDouble(m.group(2));
                    if (Math.abs(lat) <= 90 && Math.abs(lon) <= 180) {
                        return new double[]{lat, lon};
                    }
                } catch (NumberFormatException ignore) {
                    // try next pattern
                }
            }
        }
        return null;
    }

    private static double[] httpGeocode(String query) {
        try {
            String url = "https://nominatim.openstreetmap.org/search?q="
                    + java.net.URLEncoder.encode(query, StandardCharsets.UTF_8)
                    + "&format=json&limit=1";
            String body = httpGetText(url);
            if (body == null || body.length() < 10) {
                return null;
            }

            int latAt = body.indexOf("\"lat\":\"");
            int lonAt = body.indexOf("\"lon\":\"");
            if (latAt < 0 || lonAt < 0) {
                return null;
            }

            double lat = Double.parseDouble(textAfter(body, latAt + 7));
            double lon = Double.parseDouble(textAfter(body, lonAt + 7));
            return new double[]{lat, lon};
        } catch (Exception e) {
            System.out.println("Geocode failed for " + query + ": " + e.getMessage());
            return null;
        }
    }

    public static synchronized double[] userLocation() {
        if (userLocation != null) {
            return userLocation;
        }

        try {
            String body = httpGetText("https://ipapi.co/json/");
            if (body != null) {
                int latAt = body.indexOf("\"latitude\":");
                int lonAt = body.indexOf("\"longitude\":");
                if (latAt >= 0 && lonAt >= 0) {
                    double lat = numberAfter(body, latAt + 11);
                    double lon = numberAfter(body, lonAt + 12);
                    if (lat != Double.MIN_VALUE && lon != Double.MIN_VALUE) {
                        userLocation = new double[]{lat, lon};
                        return userLocation;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("IP location failed: " + e.getMessage());
        }

        userLocation = new double[]{18.5204, 73.8567};
        return userLocation;
    }

    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public static byte[] fetchTile(int zoom, int tx, int ty) {
        String key = zoom + "/" + tx + "/" + ty;
        if (TILE_CACHE.containsKey(key)) {
            return TILE_CACHE.get(key);
        }

        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(
                    "https://tile.openstreetmap.org/" + key + ".png").openConnection();
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);

            if (conn.getResponseCode() != 200) {
                System.out.println("Tile fetch failed, HTTP " + conn.getResponseCode());
                return null;
            }

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] chunk = new byte[8192];
                int read;
                while ((read = in.read(chunk)) > 0) {
                    buffer.write(chunk, 0, read);
                }
            }

            byte[] data = buffer.toByteArray();
            TILE_CACHE.put(key, data);
            return data;
        } catch (Exception e) {
            System.out.println("Tile fetch error: " + e.getMessage());
            return null;
        }
    }

    public static int[] tileFor(double lat, double lon, int zoom) {
        double scale = Math.pow(2, zoom);
        int tx = (int) Math.floor((lon + 180) / 360 * scale);
        double latRad = Math.toRadians(lat);
        int ty = (int) Math.floor((1 - Math.log(Math.tan(latRad) + 1 / Math.cos(latRad)) / Math.PI) / 2 * scale);
        tx = Math.max(0, Math.min(tx, (int) scale - 1));
        ty = Math.max(0, Math.min(ty, (int) scale - 1));
        return new int[]{tx, ty};
    }

    public static double[] fractionInTile(double lat, double lon, int zoom) {
        double scale = Math.pow(2, zoom);
        double xf = (lon + 180) / 360 * scale;
        double latRad = Math.toRadians(lat);
        double yf = (1 - Math.log(Math.tan(latRad) + 1 / Math.cos(latRad)) / Math.PI) / 2 * scale;
        return new double[]{xf - Math.floor(xf), yf - Math.floor(yf)};
    }

    private static String httpGetText(String url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);

            if (conn.getResponseCode() != 200) {
                return null;
            }

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] chunk = new byte[8192];
                int read;
                while ((read = in.read(chunk)) > 0) {
                    buffer.write(chunk, 0, read);
                }
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.out.println("HTTP GET failed (" + url + "): " + e.getMessage());
            return null;
        }
    }

    private static String textAfter(String body, int from) {
        int to = body.indexOf('"', from);
        return to < 0 ? "" : body.substring(from, to);
    }

    private static double numberAfter(String body, int from) {
        int to = from;
        while (to < body.length()
                && (Character.isDigit(body.charAt(to)) || "+-.eE".indexOf(body.charAt(to)) >= 0)) {
            to++;
        }
        try {
            return Double.parseDouble(body.substring(from, to));
        } catch (Exception e) {
            return Double.MIN_VALUE;
        }
    }
}
