package com.weatherexplorer.backend.dto;

public record WeatherResponse(
        String city,
        String country,
        double latitude,
        double longitude,
        double temperatureC,
        double feelsLikeC,
        int humidity,
        double windSpeedMs,
        String description,
        String icon
) {
}
