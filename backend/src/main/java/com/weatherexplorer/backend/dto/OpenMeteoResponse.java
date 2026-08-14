package com.weatherexplorer.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenMeteoResponse(Current current) {

    public record Current(
            @JsonProperty("temperature_2m") double temperature,
            @JsonProperty("apparent_temperature") double feelsLike,
            @JsonProperty("relative_humidity_2m") int humidity,
            @JsonProperty("wind_speed_10m") double windSpeed,
            @JsonProperty("weather_code") int weatherCode,
            @JsonProperty("is_day") int isDay
    ) {
    }
}
