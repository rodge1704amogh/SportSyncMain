package com.sport.model.WeatherModel;

public class WeatherModel {
    private final double tempC;
    private final double feelsLikeC;
    private final int humidity;
    private final double windKmh;
    private final String condition;
    private final String description;
    private final String city;
    private final boolean available;

    public WeatherModel(double tempC, double feelsLikeC, int humidity, double windKmh,
                        String condition, String description, String city, boolean available) {
        this.tempC = tempC;
        this.feelsLikeC = feelsLikeC;
        this.humidity = humidity;
        this.windKmh = windKmh;
        this.condition = condition;
        this.description = description;
        this.city = city;
        this.available = available;
    }

    public static WeatherModel unavailable() {
        return new WeatherModel(0, 0, 0, 0, "—", "—", "—", false);
    }

    public double getTempC() { return tempC; }
    public double getFeelsLikeC() { return feelsLikeC; }
    public int getHumidity() { return humidity; }
    public double getWindKmh() { return windKmh; }
    public String getCondition() { return condition; }
    public String getDescription() { return description; }
    public String getCity() { return city; }
    public boolean isAvailable() { return available; }
}
