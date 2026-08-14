package com.weatherexplorer.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record OpenWeatherResponse(
        List<Weather> weather,
        Main main,
        Wind wind,
        String name,
        Sys sys
) {

    public record Weather(String description, String icon) {
    }

    public record Main(
            double temp,
            @JsonProperty("feels_like") double feelsLike,
            int humidity
    ) {
    }

    public record Wind(double speed) {
    }

    public record Sys(String country) {
    }
}
