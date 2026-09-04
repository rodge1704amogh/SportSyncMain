package com.sport.view.Shared;

import com.sport.dao.WeatherDao.WeatherApiClient;
import com.sport.model.WeatherModel.WeatherModel;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class WeatherCardView extends VBox {

    private static final String[] AREAS = {"Baner", "Kothrud", "Hinjawadi", "Viman Nagar", "Kalyani Nagar", "Baner"};
    private static final String[] SPORTS = {"Football / Box Cricket", "Badminton", "Cricket", "Tennis", "Swimming", "Gaming"};

    private final String area;
    private final String sport;

    public WeatherCardView(int venueId) {
        com.sport.model.VenueModel.VenueModel v =
                com.sport.controller.VenueController.VenueController.getVenueById(venueId);
        String realArea = (v != null && v.getArea() != null && !v.getArea().trim().isEmpty())
                ? v.getArea().trim() : null;
        String realSport = (v != null && v.getSport() != null && !v.getSport().trim().isEmpty())
                ? v.getSport().trim() : null;
        int idx = venueId >= 1 && venueId <= 6 ? venueId - 1 : 0;
        this.area = realArea != null ? realArea : AREAS[idx];
        this.sport = realSport != null ? realSport : SPORTS[idx];

        setPadding(new Insets(18));
        setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;"
        );

        getChildren().addAll(PremiumUI.title("Live weather • " + area, 20),
                PremiumUI.small("Fetching live conditions..."));

        final double[] coords = LocationMapView.coordsFor(venueId);
        new Thread(() -> {
            WeatherModel weather = coords != null
                    ? WeatherApiClient.fetch(coords[0], coords[1])
                    : WeatherApiClient.fetch(area);
            Platform.runLater(() -> populate(weather));
        }).start();
    }

    private void populate(WeatherModel weather) {
        getChildren().clear();

        if (!weather.isAvailable()) {
            getChildren().addAll(
                    PremiumUI.title("Live weather • " + area, 20),
                    PremiumUI.small(WeatherApiClient.isConfigured()
                            ? "Weather service unreachable right now."
                            : "Set SPORTSYNC_WEATHER_KEY to enable live weather.")
            );
            return;
        }

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);

        Label emoji = new Label(iconFor(weather.getCondition()));
        emoji.setFont(new javafx.scene.text.Font("Segoe UI", 34));

        VBox tempBox = new VBox(2);
        Label temp = PremiumUI.title(String.format("%.0f°C", weather.getTempC()), 32);
        temp.setStyle("-fx-text-fill: #58a6ff;");
        Label cond = PremiumUI.small(capitalize(weather.getDescription()) + " • " + weather.getCity());
        tempBox.getChildren().addAll(temp, cond);

        top.getChildren().addAll(emoji, tempBox);

        getChildren().addAll(
                PremiumUI.title("Live weather • " + area, 20),
                top,
                row("Feels like", String.format("%.0f°C", weather.getFeelsLikeC())),
                row("Humidity", weather.getHumidity() + "%"),
                row("Wind", String.format("%.0f km/h", weather.getWindKmh())),
                PremiumUI.badge(playHint(weather), hintColor(weather))
        );
    }

    private String playHint(WeatherModel weather) {
        String cond = weather.getCondition().toLowerCase();
        boolean wet = cond.contains("rain") || cond.contains("thunder") || cond.contains("drizzle");
        boolean indoor = sport.toLowerCase().contains("badminton")
                || sport.toLowerCase().contains("swimming")
                || sport.toLowerCase().contains("gaming");

        if (wet) {
            return indoor ? "RAIN OUTSIDE — INDOOR PLAY UNAFFECTED" : "RAIN — PICK AN INDOOR SPORT TODAY";
        }
        if (weather.getTempC() >= 33) {
            return "HOT DAY — HYDRATE WELL";
        }
        if (weather.getTempC() >= 18) {
            return "PERFECT CONDITIONS FOR PLAY";
        }
        return "COOL — WARM UP WELL";
    }

    private String hintColor(WeatherModel weather) {
        String cond = weather.getCondition().toLowerCase();
        if (cond.contains("rain") || cond.contains("thunder") || cond.contains("drizzle")) {
            return "#d29922";
        }
        return weather.getTempC() >= 33 ? "#f85149" : "#3fb950";
    }

    private String iconFor(String condition) {
        String c = condition.toLowerCase();
        if (c.contains("clear")) return "☀️";
        if (c.contains("cloud")) return "☁️";
        if (c.contains("thunder")) return "⛈️";
        if (c.contains("drizzle")) return "🌦️";
        if (c.contains("rain")) return "🌧️";
        if (c.contains("mist") || c.contains("fog") || c.contains("haze")) return "🌫️";
        return "🌤️";
    }

    private HBox row(String key, String value) {
        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);
        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);
        line.getChildren().addAll(k, PremiumUI.spacer(), v);
        return line;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}
