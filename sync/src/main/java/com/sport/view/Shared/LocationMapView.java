package com.sport.view.Shared;

import com.sport.dao.GeoDao.GeoApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.ByteArrayInputStream;

public class LocationMapView extends VBox {

    private static final String[] AREAS = {"Baner", "Kothrud", "Hinjawadi", "Viman Nagar", "Kalyani Nagar", "Baner"};
    private static final int MAP_SIZE = 312;

    private final String area;
    private final int venueId;
    private final String locationUrl;
    private final double[] kycCoords;
    private int zoom = 15;

    private double lat;
    private double lon;
    private boolean located = false;

    private final StackPane mapPane = new StackPane();
    private final Label status = PremiumUI.small("Locating venue...");
    private final Button zoomIn = PremiumUI.ghostButton("+");
    private final Button zoomOut = PremiumUI.ghostButton("-");
    private final Label distanceRow = PremiumUI.small("-");

    public LocationMapView(int venueId) {
        com.sport.model.VenueModel.VenueModel v =
                com.sport.controller.VenueController.VenueController.getVenueById(venueId);
        String realArea = (v != null && v.getArea() != null && !v.getArea().trim().isEmpty())
                ? v.getArea().trim() : null;
        String link = (v != null && v.getLocationUrl() != null && !v.getLocationUrl().trim().isEmpty())
                ? v.getLocationUrl().trim() : null;
        int idx = venueId >= 1 && venueId <= 6 ? venueId - 1 : 0;
        this.venueId = venueId;
        this.area = realArea != null ? realArea : AREAS[idx];
        this.locationUrl = link;
        this.kycCoords = parseCoords(link);

        setSpacing(10);
        setPadding(new Insets(18));
        setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;"
        );

        Label title = PremiumUI.title("Location • " + area, 20);

        zoomIn.setDisable(true);
        zoomOut.setDisable(true);
        zoomIn.setOnAction(e -> changeZoom(1));
        zoomOut.setOnAction(e -> changeZoom(-1));

        HBox header = new HBox(10, title, PremiumUI.spacer(), zoomOut, zoomIn);
        header.setAlignment(Pos.CENTER_LEFT);

        mapPane.setPrefSize(MAP_SIZE, MAP_SIZE);
        mapPane.setMaxSize(MAP_SIZE, MAP_SIZE);
        mapPane.setStyle(
                "-fx-background-color: #0d1117;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 12px;"
        );

        Button openMaps = PremiumUI.blueButton("Open in Google Maps");
        openMaps.setMaxWidth(Double.MAX_VALUE);
        openMaps.setOnAction(e -> openInBrowser());

        getChildren().addAll(header, mapPane, status, distanceRow, openMaps);

        new Thread(() -> {
            // Prefer the exact spot from the partner's KYC Google Maps link.
            double[] coords = kycCoords != null ? kycCoords : GeoApiClient.geocode(area, venueId);
            double[] user = GeoApiClient.userLocation();
            Platform.runLater(() -> {
                lat = coords[0];
                lon = coords[1];
                located = true;

                double km = GeoApiClient.distanceKm(user[0], user[1], lat, lon);
                distanceRow.setText(String.format("📍 %.1f km from you • %.4f, %.4f", km, lat, lon));
                loadTile();
            });
        }).start();
    }

    private void changeZoom(int delta) {
        if (!located) {
            return;
        }
        int next = Math.max(12, Math.min(17, zoom + delta));
        if (next == zoom) {
            return;
        }
        zoom = next;
        status.setText("Loading zoom " + zoom + "...");
        loadTile();
    }

    private void loadTile() {
        int[] tile = GeoApiClient.tileFor(lat, lon, zoom);
        double[] frac = GeoApiClient.fractionInTile(lat, lon, zoom);
        int z = zoom;

        zoomIn.setDisable(true);
        zoomOut.setDisable(true);

        new Thread(() -> {
            byte[] data = GeoApiClient.fetchTile(z, tile[0], tile[1]);
            Platform.runLater(() -> {
                zoomIn.setDisable(false);
                zoomOut.setDisable(false);
                mapPane.getChildren().clear();

                if (data == null) {
                    Label offline = new Label("🗺️  Map unavailable offline");
                    offline.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");
                    mapPane.getChildren().add(offline);
                    status.setText("Coordinates still work - use Google Maps below");
                    return;
                }

                ImageView map = new ImageView(new Image(new ByteArrayInputStream(data)));
                map.setFitWidth(MAP_SIZE);
                map.setFitHeight(MAP_SIZE);
                map.setPreserveRatio(false);
                map.setSmooth(true);

                Label pin = new Label("📍");
                pin.setStyle("-fx-font-size: 22px;");
                pin.setTranslateX(frac[0] * MAP_SIZE - MAP_SIZE / 2.0);
                pin.setTranslateY(frac[1] * MAP_SIZE - MAP_SIZE / 2.0 - 12);

                Label attribution = new Label("© OpenStreetMap");
                attribution.setStyle(
                        "-fx-text-fill: #8b949e; -fx-font-size: 9px;" +
                        "-fx-background-color: rgba(13,17,23,0.72);" +
                        "-fx-padding: 2 6; -fx-background-radius: 8;"
                );
                StackPane.setAlignment(attribution, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(attribution, new Insets(4));

                mapPane.getChildren().addAll(map, pin, attribution);
                status.setText("Live map • " + area + " • zoom " + z);
            });
        }).start();
    }

    private void openInBrowser() {
        if (!located && (locationUrl == null || locationUrl.trim().isEmpty())) {
            return;
        }
        try {
            // Open the partner's KYC Google Maps link when present; else a pin search.
            String url = (locationUrl != null && !locationUrl.trim().isEmpty())
                    ? locationUrl.trim()
                    : "https://www.google.com/maps/search/?api=1&query=" + lat + "," + lon;
            com.sport.dao.PaymentDao.Razorpay.openBrowser(url);
        } catch (Exception e) {
            status.setText("Could not open browser: " + e.getMessage());
        }
    }

    /** Coordinates parsed from a venue's KYC Google Maps link, or null. */
    public static double[] coordsFor(int venueId) {
        try {
            com.sport.model.VenueModel.VenueModel v =
                    com.sport.controller.VenueController.VenueController.getVenueById(venueId);
            String link = (v != null && v.getLocationUrl() != null && !v.getLocationUrl().trim().isEmpty())
                    ? v.getLocationUrl() : null;
            if (link == null) {
                com.sport.model.BusinessModel.BusinessModel b =
                        com.sport.controller.BusinessController.BusinessController.getBusinessById(venueId);
                link = (b != null && b.getLocationUrl() != null && !b.getLocationUrl().trim().isEmpty())
                        ? b.getLocationUrl() : null;
            }
            return parseCoords(link);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extracts decimal lat,lon from common Google Maps link shapes:
     * "@lat,lng,zoom", "!3dlat!4dlng", "q=lat,lng", "ll=lat,lng".
     * @return [lat, lon] or null if none found.
     */
    private static double[] parseCoords(String url) {
        if (url == null || url.trim().isEmpty()) {
            return null;
        }
        String u = url.trim();
        // Links copied from Google often URL-encode the comma (%2C) / space (%20, +).
        try {
            u = java.net.URLDecoder.decode(u, "UTF-8");
        } catch (Exception ignored) { }
        java.util.regex.Matcher m;
        m = java.util.regex.Pattern.compile("@(-?\\d{1,3}\\.\\d+),(-?\\d{1,3}\\.\\d+)").matcher(u);
        if (m.find()) {
            return new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))};
        }
        m = java.util.regex.Pattern.compile("!3d(-?\\d{1,3}\\.\\d+)!4d(-?\\d{1,3}\\.\\d+)").matcher(u);
        if (m.find()) {
            return new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))};
        }
        m = java.util.regex.Pattern.compile("(?:q|ll|query)=(-?\\d{1,3}\\.\\d+)[,\\s]+(-?\\d{1,3}\\.\\d+)").matcher(u);
        if (m.find()) {
            return new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))};
        }
        m = java.util.regex.Pattern.compile("(-?\\d{1,3}\\.\\d{4,})[,\\s/](-?\\d{1,3}\\.\\d{4,})").matcher(u);
        if (m.find()) {
            double la = Double.parseDouble(m.group(1));
            double lo = Double.parseDouble(m.group(2));
            if (Math.abs(la) <= 90 && Math.abs(lo) <= 180) {
                return new double[]{la, lo};
            }
        }
        return null;
    }
}