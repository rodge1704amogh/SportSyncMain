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

    /** Indoor venue types / sports never get the "outdoor play" weather advice. */
    private static final String[] INDOOR_HINTS = {"indoor", "badminton", "swimming", "gaming", "pool", "lounge", "table tennis", "squash", "gym", "fitness"};

    private final String area;
    private final String sport;

    /** Legacy id-based constructor: resolves area / sport / venue type from the venue's verified application. */
    public WeatherCardView(int venueId) {
        this(areaOf(venueId), sportOf(venueId), typeOf(venueId));
    }

    /**
     * @param area      locality / city from the application (used for the weather lookup); may be blank
     * @param sport     venue sport from the application; may be blank
     * @param venueType "Outdoor Turf", "Indoor Court", ... from the application; may be blank
     */
    public WeatherCardView(String area, String sport, String venueType) {
        this.area = area == null ? "" : area.trim();
        this.sport = ((sport == null ? "" : sport) + " " + (venueType == null ? "" : venueType)).trim();

        setPadding(new Insets(18));
        setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;"
        );

        if (this.area.isEmpty()) {
            getChildren().addAll(PremiumUI.title("Live weather", 20),
                    PremiumUI.small("No location in the venue's application yet - weather shows once the partner adds a city."));
            return;
        }
        getChildren().addAll(PremiumUI.title("Live weather • " + this.area, 20),
                PremiumUI.small("Fetching live conditions..."));

        new Thread(() -> {
            WeatherModel weather = WeatherApiClient.fetch(this.area);
            Platform.runLater(() -> populate(weather));
        }).start();
    }

    private static com.sport.controller.ListingController.ListingProfile.Venue profileOf(int venueId) {
        try {
            return com.sport.controller.ListingController.ListingProfile.venue(venueId);
        } catch (Exception e) {
            return null;
        }
    }

    private static String areaOf(int venueId) {
        com.sport.controller.ListingController.ListingProfile.Venue v = profileOf(venueId);
        return v == null ? "" : v.locationLabel();
    }

    private static String sportOf(int venueId) {
        com.sport.controller.ListingController.ListingProfile.Venue v = profileOf(venueId);
        return v == null ? "" : v.sport;
    }

    private static String typeOf(int venueId) {
        com.sport.controller.ListingController.ListingProfile.Venue v = profileOf(venueId);
        return v == null ? "" : v.venueType;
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
        boolean indoor = false;
        for (String hint : INDOOR_HINTS) {
            if (sport.toLowerCase().contains(hint)) {
                indoor = true;
                break;
            }
        }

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
