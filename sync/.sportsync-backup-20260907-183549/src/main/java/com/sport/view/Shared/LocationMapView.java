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

    private static final int MAP_SIZE = 312;

    private final String area;        // label shown in the header (locality / city from the application)
    private final String query;       // what we geocode (address + area from the application)
    private final String mapsLink;    // Google Maps link the partner pasted (preferred for "Open in Google Maps")
    private int zoom = 15;

    private double lat;
    private double lon;
    private boolean located = false;

    private final StackPane mapPane = new StackPane();
    private final Label status = PremiumUI.small("Locating venue...");
    private final Button zoomIn = PremiumUI.ghostButton("+");
    private final Button zoomOut = PremiumUI.ghostButton("-");
    private final Label distanceRow = PremiumUI.small("-");
    private final Button openMaps = PremiumUI.blueButton("Open in Google Maps");

    /** Legacy id-based constructor: resolves the venue's location from its verified application. */
    public LocationMapView(int venueId) {
        this(profileQuery(venueId), profileLabel(venueId), profileLink(venueId));
    }

    /**
     * @param geocodeQuery free-text location to geocode (address / area from the KYC application); may be blank
     * @param areaLabel    short label for the header (locality or city); may be blank
     * @param mapsLink     Google Maps link from the application; may be null
     */
    public LocationMapView(String geocodeQuery, String areaLabel, String mapsLink) {
        this.query = geocodeQuery == null ? "" : geocodeQuery.trim();
        this.area = areaLabel == null || areaLabel.trim().isEmpty()
                ? (this.query.isEmpty() ? "Location not provided" : this.query) : areaLabel.trim();
        this.mapsLink = mapsLink == null || mapsLink.trim().isEmpty() ? null : mapsLink.trim();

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

        openMaps.setMaxWidth(Double.MAX_VALUE);
        openMaps.setOnAction(e -> openInBrowser());

        getChildren().addAll(header, mapPane, status, distanceRow, openMaps);

        if (query.isEmpty() && mapsLink == null) {
            // Nothing to locate: the application carried no address / area / maps link. Say so; don't guess.
            Label none = new Label("📍  No location in the venue's application yet");
            none.setWrapText(true);
            none.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");
            mapPane.getChildren().add(none);
            status.setText("The partner can add an address in My Application (KYC).");
            distanceRow.setText("-");
            openMaps.setDisable(true);
            return;
        }
        new Thread(() -> {
            double[] coords = GeoApiClient.locate(query, mapsLink);
            double[] user = GeoApiClient.userLocation();
            Platform.runLater(() -> {
                if (coords == null) {
                    Label none = new Label("🗺️  Could not place this address on the map");
                    none.setWrapText(true);
                    none.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");
                    mapPane.getChildren().add(none);
                    status.setText(mapsLink != null ? "Use the Google Maps link below." : "Address: " + query);
                    distanceRow.setText("-");
                    openMaps.setDisable(mapsLink == null);
                    return;
                }
                lat = coords[0];
                lon = coords[1];
                located = true;

                double km = GeoApiClient.distanceKm(user[0], user[1], lat, lon);
                distanceRow.setText(String.format("📍 %.1f km from you • %.4f, %.4f", km, lat, lon));
                loadTile();
            });
        }).start();
    }

    private static com.sport.controller.ListingController.ListingProfile.Venue profileOf(int venueId) {
        try {
            return com.sport.controller.ListingController.ListingProfile.venue(venueId);
        } catch (Exception e) {
            return null;
        }
    }

    private static String profileQuery(int venueId) {
        com.sport.controller.ListingController.ListingProfile.Venue v = profileOf(venueId);
        return v == null ? "" : v.geocodeQuery();
    }

    private static String profileLabel(int venueId) {
        com.sport.controller.ListingController.ListingProfile.Venue v = profileOf(venueId);
        return v == null ? "" : v.locationLabel();
    }

    private static String profileLink(int venueId) {
        com.sport.controller.ListingController.ListingProfile.Venue v = profileOf(venueId);
        return v == null ? null : v.locationUrl;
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
        // Prefer the exact link the partner gave in the application; fall back to the geocoded point.
        String url = mapsLink;
        if (url == null) {
            if (!located) {
                return;
            }
            url = "https://www.google.com/maps/search/?api=1&query=" + lat + "," + lon;
        }
        com.sport.view.Homepage.Homepage.openUrl(url);
    }
}
