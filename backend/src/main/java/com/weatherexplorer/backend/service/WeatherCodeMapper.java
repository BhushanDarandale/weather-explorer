package com.weatherexplorer.backend.service;

/**
 * Translates Open-Meteo's WMO weather codes into a description and icon slug.
 * See https://open-meteo.com/en/docs for the code table.
 */
final class WeatherCodeMapper {

    private WeatherCodeMapper() {
    }

    record Condition(String description, String icon) {
    }

    static Condition describe(int weatherCode, boolean isDay) {
        String daySuffix = isDay ? "day" : "night";
        return switch (weatherCode) {
            case 0 -> new Condition("Clear sky", "clear-" + daySuffix);
            case 1 -> new Condition("Mainly clear", "clear-" + daySuffix);
            case 2 -> new Condition("Partly cloudy", "partly-cloudy-" + daySuffix);
            case 3 -> new Condition("Overcast", "cloudy");
            case 45, 48 -> new Condition("Fog", "fog");
            case 51, 53, 55, 56, 57 -> new Condition("Drizzle", "drizzle");
            case 61, 63, 65, 66, 67, 80, 81, 82 -> new Condition("Rain", "rain");
            case 71, 73, 75, 77, 85, 86 -> new Condition("Snow", "snow");
            case 95, 96, 99 -> new Condition("Thunderstorm", "thunderstorm");
            default -> new Condition("Unknown", "unknown");
        };
    }
}
